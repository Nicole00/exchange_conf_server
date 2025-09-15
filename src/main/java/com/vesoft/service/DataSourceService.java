/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.service;

import ch.qos.logback.core.db.DataSourceConnectionSource;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vesoft.nebula.client.meta.MetaClient;
import com.vesoft.nebula.meta.ColumnDef;
import com.vesoft.nebula.meta.EdgeItem;
import com.vesoft.nebula.meta.Schema;
import com.vesoft.nebula.meta.TagItem;
import com.vesoft.schema.ColumnInfo;
import com.vesoft.utils.DataSourceConnection;
import com.vesoft.utils.DataSourceType;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.vesoft.utils.JsonNodeParser.getJsonValue;

@Service
public class DataSourceService {

    public boolean testConnect(DataSourceConnection connection) throws Exception {
        switch (connection.getType()) {
            case HDFS:
            case LOCAL:
                testHdfsConnection(connection);
                break;
            case HIVE:
            case NEO4J:
            case NEBULA3:
                testNebula3Connection(connection);
                break;
            case MAXCOMPUTE:
            case JDBC:
            case KAFKA:
            default:
                throw new IllegalArgumentException("do not support " + connection.getType());
        }
        return true;
    }

    private void testHdfsConnection(DataSourceConnection connection) {
        String path = connection.getConfigPath();
        try {
            Configuration hadoopConf = new Configuration();
            FileSystem    fs         = FileSystem.get(URI.create(path), hadoopConf);
            if (!fs.exists(new Path(path))) {
                throw new RuntimeException("file " + path + " does not exist.");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void testHiveConnection(DataSourceConnection connection) {

    }

    private void testNebula3Connection(DataSourceConnection connection) throws Exception {
        String     metaAddr   = connection.getConnectionParam().get("metaAddr");
        String     firstAddr  = metaAddr.split(",")[0];
        String     host       = firstAddr.split(":")[0];
        int        port       = Integer.parseInt(firstAddr.split(":")[1]);
        MetaClient metaClient = new MetaClient(host, port);
        metaClient.connect();
    }

    public List<List<String>> getColumns(DataSourceConnection connection) throws Exception {
        switch (connection.getType()) {
            case HDFS:
            case LOCAL:
                return getFileColumns(connection);
            case HIVE:
                return getHiveColumns(connection);
            case JDBC:
                return getJdbcColumns(connection);
            case NEBULA3:
                return getNebula3Columns(connection);
            case NEO4J:
                return getNeo4JColumns(connection);
            case MAXCOMPUTE:
                return getMaxComputeColumns(connection);
            case S3:
                return getS3Columns(connection);
            case KAFKA:
                return getKafkaColumns(connection);
            case OSS:
                return getOssColumns(connection);
            default:
                throw new IllegalArgumentException("do not support " + connection.getType());
        }
    }


    private List<List<String>> getFileColumns(DataSourceConnection connection) throws Exception {
        String  path      = connection.getConnectionParam().get("path");
        String  format    = connection.getConnectionParam().getOrDefault("format", "CSV");
        String  delimiter = connection.getConnectionParam().getOrDefault("delimiter", ",");
        Boolean header    = Boolean.parseBoolean(connection.getConnectionParam().getOrDefault("header", "false"));

        Configuration     hadoopConf  = new Configuration();
        FileSystem        fs          = FileSystem.get(URI.create(path), hadoopConf);
        FSDataInputStream inputStream = fs.open(new Path(path));
        BufferedReader    reader      = new BufferedReader(new InputStreamReader(inputStream));

        List<List<String>> headerAndData = new ArrayList<>();
        List<String>       columns       = new ArrayList<>();
        List<String>       row           = new ArrayList<>();
        String             headerLine    = reader.readLine();
        if (format.equalsIgnoreCase("CSV")) {
            String[] headers = headerLine.split(delimiter);
            if (header) {
                columns.addAll(Arrays.asList(headers));
                row.addAll(Arrays.asList(reader.readLine().split(delimiter)));
            } else {
                for (int i = 0; i < headers.length; i++) {
                    columns.add("_c" + i);
                }
                row.addAll(Arrays.asList(headers));
            }
            headerAndData.add(columns);
            headerAndData.add(row);
            return headerAndData;
        } else if (format.equalsIgnoreCase("JSON")) {
            ObjectMapper     objectMapper = new ObjectMapper();
            JsonNode         jsonNode     = objectMapper.readTree(headerLine);
            Iterator<String> fieldNames   = jsonNode.fieldNames();
            while (fieldNames.hasNext()) {
                columns.add(fieldNames.next());
            }
            for (String col : columns) {
                row.add(getJsonValue(jsonNode, col));
            }
            headerAndData.add(columns);
            headerAndData.add(row);
            return headerAndData;
        }
        return headerAndData;
    }


    private List<List<String>> getJdbcColumns(DataSourceConnection connection) throws Exception {
        String url   = connection.getConnectionParam().get("url");
        String table = connection.getConnectionParam().getOrDefault("table", null);
        if (table != null && table.isEmpty()) {
            table = null;
        }

        String username = connection.getConnectionParam().get("username");
        String password = connection.getConnectionParam().get("password");
        String query    = connection.getConnectionParam().getOrDefault("query", null);
        if (query != null && query.isEmpty()) {
            query = null;
        }
        String driver = connection.getConnectionParam().get("driver");

        if (table == null && query == null) {
            throw new IllegalArgumentException("Either table or query should be config.");
        }
        if (table != null && query != null) {
            throw new IllegalArgumentException("table or query cannot be config both.");
        }
        Connection conn = null;
        Statement  stmt = null;
        ResultSet  rs   = null;

        List<List<String>> headerAndData = new ArrayList<>();
        List<String>       columns       = new ArrayList<>();
        List<String>       row           = new ArrayList<>();

        try {
            Class.forName(driver);
            conn = DriverManager.getConnection(url, username, password);
            stmt = conn.createStatement();
            if (table != null) {
                rs = stmt.executeQuery("SELECT * FROM " + table + " LIMIT 1");
            } else {
                if (query.toUpperCase().contains(" LIMIT ")) {
                    rs = stmt.executeQuery(query.replaceAll("(?i)(limit\\s*)\\d+", "$11")
                                                   .replaceAll("(?i)(LIMIT\\s*)\\d+", "$11"));
                } else {
                    rs = stmt.executeQuery(query + " LIMIT 1");
                }
            }

            ResultSetMetaData metaData    = rs.getMetaData();
            int               columnCount = metaData.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                columns.add(metaData.getColumnName(i));
            }
            if (rs.next()) {
                for (String col : columns) {
                    Object value = rs.getObject(col);
                    if (value == null) {
                        row.add(null);
                    } else {
                        row.add(value.toString());
                    }
                }
            }
            headerAndData.add(columns);
            headerAndData.add(row);
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
        return headerAndData;
    }

    private List<List<String>> getHiveColumns(DataSourceConnection connection) throws Exception {
        try {
            Class.forName("org.apache.hive.jdbc.HiveDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("hive driver class not found", e);
        }

        String uris      = connection.getConnectionParam().get("uris");
        String defaultFs = connection.getConnectionParam().get("defaultFs");
        String query     = connection.getConnectionParam().get("query");

        String   host     = null;
        int      port;
        String[] uriArray = uris.split(",");
        if (uriArray.length > 0) {
            String   firstUri = uriArray[0];
            String[] parts    = firstUri.replace("thrift://", "").split(":");
            host = parts[0];
            port = Integer.parseInt(parts[1]);
        } else {
            throw new IllegalArgumentException("Invalid URIs format: " + uris);
        }
        String     jdbcUrl    = String.format("jdbc:hive2://%s:%d/default", host, port);
        Properties properties = new Properties();
        properties.setProperty("user", "hadoop");

        Connection conn     = DriverManager.getConnection(jdbcUrl, properties);
        String     database = null;
        Pattern    pattern  = Pattern.compile("from\\s+([a-zA-Z0-9_]+(?:\\.[a-zA-Z0-9_]+)?)");
        Matcher    matcher  = pattern.matcher(query.toLowerCase());
        if (matcher.find()) {
            int    start = matcher.start();
            int    end   = matcher.end(1);
            String table = query.substring(start, end);
            if (table.contains(".")) {
                database = table.split(".")[0];
            }
        }
        if (database != null && !database.trim().isEmpty()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("USE " + database);
            }
        }

        List<List<String>> headerAndData = new ArrayList<>();
        List<String>       columns       = new ArrayList<>();
        List<String>       row           = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM (" + query + ") tmp LIMIT 1")) {
            ResultSetMetaData metaData = rs.getMetaData();
            int               count    = metaData.getColumnCount();
            for (int i = 1; i <= count; i++) {
                columns.add(metaData.getColumnName(i));
            }
            if (rs.next()) {
                for (String col : columns) {
                    Object value = rs.getObject(col);
                    if (value == null) {
                        row.add(null);
                    } else {
                        row.add(value.toString());
                    }
                }
            }
            headerAndData.add(columns);
            headerAndData.add(row);
        }
        return headerAndData;
    }


    private List<List<String>> getNebula3Columns(DataSourceConnection connection) throws Exception {
        String     metaAddr   = connection.getConnectionParam().get("metaAddr");
        String     firstAddr  = metaAddr.split(",")[0];
        String     host       = firstAddr.split(":")[0];
        int        port       = Integer.parseInt(firstAddr.split(":")[1]);
        MetaClient metaClient = new MetaClient(host, port);
        metaClient.connect();

        String spaceName = connection.getConnectionParam().get("space");
        String label     = connection.getConnectionParam().get("label");

        boolean       isTag  = false;
        boolean       isEdge = false;
        List<TagItem> tags   = metaClient.getTags(spaceName);
        for (TagItem tag : tags) {
            if (new String(tag.getTag_name(), "UTF-8").equals(label)) {
                isTag = true;
            }
        }
        if (!isTag) {
            List<EdgeItem> edges = metaClient.getEdges(spaceName);
            for (EdgeItem edge : edges) {
                if (new String(edge.getEdge_name(), "UTF-8").equals(label)) {
                    isEdge = true;
                }
            }
        }

        if (!isTag && !isEdge) {
            throw new IllegalArgumentException("label does not exist in " + spaceName);
        }

        List<List<String>> headerAndData = new ArrayList<>();
        List<String>       columns       = new ArrayList<>();
        List<String>       row           = new ArrayList<>();
        if (isTag) {
            Schema tagSchema = metaClient.getTag(spaceName, label);
            columns.add("_id");
            for (ColumnDef col : tagSchema.getColumns()) {
                columns.add(new String(col.name, "UTF-8"));
            }
        } else {
            Schema edgeSchema = metaClient.getEdge(spaceName, label);
            columns.add("_srcId");
            columns.add("_dstId");
            columns.add("_rank");
            for (ColumnDef col : edgeSchema.getColumns()) {
                columns.add(new String(col.name, "UTF-8"));
            }
        }
        return headerAndData;
    }


    private List<List<String>> getNeo4JColumns(DataSourceConnection connection) {
        return new ArrayList<>();
    }

    private List<List<String>> getMaxComputeColumns(DataSourceConnection connection) {
        return new ArrayList<>();
    }

    private List<List<String>> getS3Columns(DataSourceConnection connection) {
        return new ArrayList<>();
    }

    private List<List<String>> getKafkaColumns(DataSourceConnection connection) {
        return new ArrayList<>();
    }

    private List<List<String>> getOssColumns(DataSourceConnection connection) {
        return new ArrayList<>();
    }
}
