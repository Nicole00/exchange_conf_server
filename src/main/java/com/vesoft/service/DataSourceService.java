/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.service;

import ch.qos.logback.core.db.DataSourceConnectionSource;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vesoft.nebula.client.graph.NebulaPoolConfig;
import com.vesoft.nebula.client.graph.data.HostAddress;
import com.vesoft.nebula.client.graph.data.Node;
import com.vesoft.nebula.client.graph.data.Relationship;
import com.vesoft.nebula.client.graph.data.ValueWrapper;
import com.vesoft.nebula.client.graph.net.NebulaPool;
import com.vesoft.nebula.client.graph.net.Session;
import com.vesoft.nebula.client.meta.MetaClient;
import com.vesoft.nebula.meta.ColumnDef;
import com.vesoft.nebula.meta.Schema;
import com.vesoft.utils.DataSourceConnection;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.spark.SparkConf;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.stereotype.Service;
import scala.Tuple2;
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
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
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

    public String getMetaServer(String server, String user, String password) throws Exception {
        NebulaPool                                    pool    = getPool(server);
        Session                                       session = pool.getSession(user, password, true);
        com.vesoft.nebula.client.graph.data.ResultSet res     = session.execute("show meta leader");
        if (res.isSucceeded() && !res.isEmpty()) {
            String metaServer = res.colValues("Meta Leader").get(0).asString();
            return metaServer;
        } else {
            throw new RuntimeException("get meta leader failed: " + res.getErrorMessage());
        }
    }

    public List<String> getSpaces(String server, String user, String password) throws Exception {
        List<String> spaces  = new ArrayList<>();
        NebulaPool   pool    = getPool(server);
        Session      session = pool.getSession(user, password, true);
        try {
            com.vesoft.nebula.client.graph.data.ResultSet res = session.execute("SHOW SPACES");
            if (!res.isSucceeded()) {
                throw new RuntimeException("show spaces failed:" + res.getErrorMessage());
            }


            for (ValueWrapper value : res.colValues("Name")) {
                spaces.add(value.asString());
            }
        } finally {
            if (session != null) {
                session.release();
            }
            pool.close();
        }
        return spaces;
    }

    public Tuple2<List<String>, List<String>> getTagAndEdges(String server, String user, String password, String space) throws Exception {
        List<String> tags    = new ArrayList<>();
        List<String> edges   = new ArrayList<>();
        NebulaPool   pool    = getPool(server);
        Session      session = pool.getSession(user, password, true);
        try {
            com.vesoft.nebula.client.graph.data.ResultSet res = session.execute("USE `" + space + "`");
            if (!res.isSucceeded()) {
                throw new RuntimeException("use spaces failed:" + res.getErrorMessage());
            }


            res = session.execute("SHOW TAGS");
            if (!res.isSucceeded()) {
                throw new RuntimeException("show tags failed:" + res.getErrorMessage());
            }
            for (ValueWrapper value : res.colValues("Name")) {
                tags.add(value.asString());
            }
            res = session.execute("SHOW EDGES");
            if (!res.isSucceeded()) {
                throw new RuntimeException("show edges failed:" + res.getErrorMessage());
            }
            for (ValueWrapper value : res.colValues("Name")) {
                edges.add(value.asString());
            }
        } finally {
            if (session != null) {
                session.release();
            }
            pool.close();
        }

        return Tuple2.apply(tags, edges);
    }

    private NebulaPool getPool(String server) throws Exception {
        List<HostAddress> addr = new ArrayList<>();
        for (String address : server.split(",")) {
            String[] hostPort = address.split(":");
            addr.add(new HostAddress(hostPort[0], Integer.parseInt(hostPort[1])));
        }
        NebulaPool       pool   = new NebulaPool();
        NebulaPoolConfig config = new NebulaPoolConfig().setMaxConnSize(1).setMinConnSize(1);
        pool.init(addr, config);
        return pool;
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

    public DataSourceService() {
    }

    private List<List<String>> getHiveColumns(DataSourceConnection connection) throws Exception {
        String       uris      = connection.getConnectionParam().get("uris");
        String       defaultFs = connection.getConnectionParam().get("defaultFs");
        String       query     = connection.getConnectionParam().get("query");
        SparkSession spark     = null;
        try {
            SparkConf conf = new SparkConf()
                    .setAppName("hive-query-app")
                    .setMaster("local")
                    .set("hive.metastore.uris", uris)
                    .set("fs.defaultFS", defaultFs);
            spark = SparkSession.builder()
                    .config(conf)
                    .enableHiveSupport()
                    .getOrCreate();
            String       tmpQuery = "SELECT * FROM (" + query + ") tmp LIMIT 1";
            Dataset<Row> df       = spark.sql(tmpQuery);
            df.show(20, false);

            List<List<String>> headerAndData = new ArrayList<>();
            List<String>       columns       = Arrays.asList(df.schema().fieldNames());
            List<String>       row           = new ArrayList<>();
            Row                rowField      = df.first();

            for (int index = 0; index < columns.size(); index++) {
                if (rowField.isNullAt(index)) {
                    row.add(null);
                } else {
                    row.add(rowField.get(index).toString());
                }
            }
            headerAndData.add(columns);
            headerAndData.add(row);
            return headerAndData;
        } finally {
            if (spark != null) {
                spark.close();
            }
        }

    }


    private List<List<String>> getNebula3Columns(DataSourceConnection connection) throws Exception {

        String     server    = connection.getConnectionParam().get("server");
        String     spaceName = connection.getConnectionParam().get("space");
        String     label     = connection.getConnectionParam().get("label");
        String     user      = connection.getConnectionParam().get("user");
        String     password  = connection.getConnectionParam().get("password");
        boolean    isTag     = Boolean.parseBoolean(connection.getConnectionParam().get("isTag"));
        NebulaPool pool      = getPool(server);
        Session    session   = pool.getSession(user, password, true);

        List<List<String>>                            headerAndData = new ArrayList<>();
        List<String>                                  columns       = new ArrayList<>();
        List<String>                                  row           = new ArrayList<>();
        com.vesoft.nebula.client.graph.data.ResultSet res;
        if (isTag) {
            res = session.execute(String.format("USE `%s`;MATCH(v:`%s`) return v limit 1", spaceName, label));
            if (res.isSucceeded()) {
                if (res.isEmpty()) {
                    throw new RuntimeException(String.format("tag %s has no data.", label));
                }
                Node node = res.colValues("v").get(0).asNode();
                columns.add("_id");
                row.add(node.getId().toString());
                Map<String, ValueWrapper> props = node.properties(label);
                for (String p : props.keySet()) {
                    columns.add(p);
                    row.add(props.get(p).toString());
                }
            } else {
                throw new RuntimeException("get tag data failed:" + res.getErrorMessage());
            }
        } else {
            res = session.execute(String.format("USE `%s`;MATCH()-[e:`%s`]->() limit 1", spaceName, label));
            if (res.isSucceeded()) {
                if (res.isEmpty()) {
                    throw new RuntimeException(String.format("edge %s has no data.", label));
                }
                Relationship edge = res.colValues("e").get(0).asRelationship();
                columns.add("_srcId");
                row.add(edge.srcId().toString());
                columns.add("_dstId");
                row.add(edge.dstId().toString());
                columns.add("_rank");
                row.add(Long.toString(edge.ranking()));
                Map<String, ValueWrapper> props = edge.properties();
                for (String p : props.keySet()) {
                    columns.add(p);
                    row.add(props.get(p).toString());
                }
            } else {
                throw new RuntimeException("get edge data failed:" + res.getErrorMessage());
            }
        }
        headerAndData.add(columns);
        headerAndData.add(row);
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
