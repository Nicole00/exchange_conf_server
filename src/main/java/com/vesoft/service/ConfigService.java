/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.service;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigObject;
import com.typesafe.config.ConfigRenderOptions;
import com.typesafe.config.ConfigValue;
import com.typesafe.config.ConfigValueFactory;
import com.vesoft.dal.NebulaConfigRequest;
import com.vesoft.utils.ConfigRequest;
import com.vesoft.utils.DataSourceType;
import com.vesoft.utils.EdgeConfig;
import com.vesoft.utils.NodeConfig;
import com.vesoft.utils.SourceConfig;
import com.vesoft.utils.WriteMode;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConfigService {
    public static void main(String[] args) {
        NebulaConfigRequest nebulaConfig = new NebulaConfigRequest();
        nebulaConfig.setGraphAddr("127.0.0.1");
        nebulaConfig.setUser("root");
        nebulaConfig.setPasswd("NebulaGraph01");
        nebulaConfig.setGraphName("movie");
        nebulaConfig.setRetryTimes(3);
        nebulaConfig.setEnableDataCheck(true);
        nebulaConfig.setSchema("/default_schema");
        nebulaConfig.setLocalDatetimeFormat("%Y-%M-%DT%H-%m-%s");

        nebulaConfig.setDdl(Arrays.asList("create graph type if not exists type_a as{\n node type a(label a{id int64 primary key})\n}",
                                          "create graph if not exist graphA"));
        ConfigRequest request = new ConfigRequest();
        request.setErrorPath("/tmp/nicole/error");
        request.setMaxErrorRecords(10);
        request.setCheckpointPath("/tmp/nicole/checkpoint");
        request.setResume(true);

        List<SourceConfig> sourceConfigs = new ArrayList<>();
        SourceConfig       hiveSource    = new SourceConfig();
        hiveSource.setSourceType("HIVE");
        hiveSource.getParams().put("uris", "thrift://192.168.8.149:9083");
        hiveSource.getParams().put("defaultFs", "hdfs://192.168.8.149:9000");
        hiveSource.getParams().put("statement", "select * from movie.actor");

        NodeConfig nodeConfig = new NodeConfig();
        nodeConfig.setNodeType("Actor");
        nodeConfig.setSourceProps(Arrays.asList("id", "name", "age"));
        nodeConfig.setNodeProps(Arrays.asList("id", "name", "age"));
        nodeConfig.setMode(WriteMode.INSERTREPLACE);
        hiveSource.setNodeConfigs(Arrays.asList(nodeConfig));

        SourceConfig jdbcSource = new SourceConfig();
        jdbcSource.setSourceType("JDBC");
        jdbcSource.getParams().put("url", "jdbc:mysql://192.168.8.149:3306/movie");
        jdbcSource.getParams().put("driver", "com.mysql.cj.jdbc.Driver");
        jdbcSource.getParams().put("user", "nebula");
        jdbcSource.getParams().put("password", "Nebula@123");
        jdbcSource.getParams().put("statement", "select * from move.follow");

        EdgeConfig edgeConfig = new EdgeConfig();
        edgeConfig.setEdgeType("Follow");
        edgeConfig.setSourceSrcPks(Arrays.asList("actorId"));
        edgeConfig.setSrcNodePks(Arrays.asList("id"));
        edgeConfig.setSourceDstPks(Arrays.asList("MovieId"));
        edgeConfig.setDstNodePks(Arrays.asList("id"));
        edgeConfig.setEdgeProps(Arrays.asList("createDate"));
        edgeConfig.setSourceProps(Arrays.asList("createDate"));
        edgeConfig.setMode(WriteMode.INSERTREPLACE);
        edgeConfig.setIgnoreHangingEdge(true);
        jdbcSource.setEdgeConfigs(Arrays.asList(edgeConfig));

        sourceConfigs.add(hiveSource);
        sourceConfigs.add(jdbcSource);
        request.setSourceConfigs(sourceConfigs);

        ConfigService service      = new ConfigService();
        String        configString = service.generateConfig(nebulaConfig, request);
        System.out.println(configString);

    }

    public String generateConfig(NebulaConfigRequest nebulaConfigRequest, ConfigRequest request) {
        Config configBuilder = ConfigFactory.parseString("")
                .withValue("nebula", buildNebulaConfig(nebulaConfigRequest))
                .withValue("error", buildErrorConfig(request))
                .withValue("checkPoint", buildCheckpointConfig(request))
                .withValue("sources", buildSourcesConfig(request));
        String rendered = configBuilder.root().render(ConfigRenderOptions.defaults()
                                                   .setOriginComments(false)
                                                   .setComments(false)
                                                   .setFormatted(true));

        return rendered;
    }

    private ConfigValue buildNebulaConfig(NebulaConfigRequest request) {
        Map<String, Object> nebulaMap = new LinkedHashMap<>();
        nebulaMap.put("graphAddr", request.getGraphAddr());
        nebulaMap.put("graphName", request.getGraphName());
        nebulaMap.put("user", request.getUser());
        nebulaMap.put("passwd", request.getPasswd());

        // 处理DDL作为preHooks
        if (request.getDdl() != null && !request.getDdl().isEmpty()) {
            nebulaMap.put("preHooks", request.getDdl());
        }
        // 添加时间相关配置
        nebulaMap.put("connectTimeoutMs", request.getConnectTimeoutMs());
        nebulaMap.put("requestTimeoutMs", request.getRequestTimeoutMs());
        nebulaMap.put("retryTimes", request.getRetryTimes());
        nebulaMap.put("retryIntervalMs", request.getRetryIntervalMs());
        if (request.isEnableDataCheck()) {
            nebulaMap.put("enableDataCheck", true);
        }
        // 添加时间格式配置
        addIfNotNull(nebulaMap, "schema", request.getSchema());
        addIfNotNull(nebulaMap, "timezone", request.getTimezone());
        addIfNotNull(nebulaMap, "dateFormat", request.getDateFormat());
        addIfNotNull(nebulaMap, "localDatetimeFormat", request.getLocalDatetimeFormat());
        addIfNotNull(nebulaMap, "zonedDatetimeFormat", request.getZonedDatetimeFormat());
        addIfNotNull(nebulaMap, "localTimeFormat", request.getLocalTimeFormat());
        addIfNotNull(nebulaMap, "zonedTimeFormat", request.getZonedTimeFormat());
        return ConfigValueFactory.fromMap(nebulaMap);
    }

    private ConfigValue buildSourcesConfig(ConfigRequest request) {
        if (request.getSourceConfigs() == null || request.getSourceConfigs().isEmpty()) {
            return ConfigValueFactory.fromAnyRef(Collections.emptyList());
        }
        List<ConfigObject> sourceList = new ArrayList<>();
        for (SourceConfig sourceConfig : request.getSourceConfigs()) {
            Map<String, Object> sourceMap = new LinkedHashMap<>();
            sourceMap.put("type", sourceConfig.getSourceType());
            switch (DataSourceType.valueOf(sourceConfig.getSourceType())) {
                case HDFS:
                case LOCAL:
                    sourceMap.put("path", sourceConfig.getParams().get("path"));
                    addIfNotNull(sourceMap, "format", sourceConfig.getParams().get("format"));
                    addIfNotNull(sourceMap, "header", sourceConfig.getParams().get("header"));
                    addIfNotNull(sourceMap, "separator", sourceConfig.getParams().get("delimiter"));
                    break;
                case HIVE:
                    sourceMap.put("uris", sourceConfig.getParams().get("uris"));
                    sourceMap.put("defaultFs", sourceConfig.getParams().get("defaultFs"));
                    sourceMap.put("statement", sourceConfig.getParams().get("statement"));
                    break;
                case JDBC:
                    sourceMap.put("url", sourceConfig.getParams().get("url"));
                    sourceMap.put("driver", sourceConfig.getParams().get("driver"));
                    sourceMap.put("user", sourceConfig.getParams().get("user"));
                    sourceMap.put("password", sourceConfig.getParams().get("password"));
                    addIfNotNull(sourceMap, "table", sourceConfig.getParams().getOrDefault("table", null));
                    addIfNotNull(sourceMap, "statement", sourceConfig.getParams().getOrDefault("statement", null));
                    addIfNotNull(sourceMap, "partitionColumn", sourceConfig.getParams().getOrDefault("partitionColumn", null));
                    addIfNotNull(sourceMap, "lowerBound", sourceConfig.getParams().getOrDefault("lowerBound", null));
                    addIfNotNull(sourceMap, "upperBound", sourceConfig.getParams().getOrDefault("upperBound", null));
                    addIfNotNull(sourceMap, "fetchSize", sourceConfig.getParams().getOrDefault("fetchSize", null));
                    addIfNotNull(sourceMap, "readParallel", sourceConfig.getParams().getOrDefault("readParallel", 1));
                    break;
                case NEO4J:
                    sourceMap.put("server", sourceConfig.getParams().get("server"));
                    sourceMap.put("user", sourceConfig.getParams().get("user"));
                    sourceMap.put("password", sourceConfig.getParams().get("password"));
                    addIfNotNull(sourceMap, "database", sourceConfig.getParams().getOrDefault("database", null));
                    addIfNotNull(sourceMap, "statement", sourceConfig.getParams().getOrDefault("statement", null));
                    addIfNotNull(sourceMap, "queryCount", sourceConfig.getParams().getOrDefault("queryCount", null));
                    addIfNotNull(sourceMap, "readParallel", sourceConfig.getParams().getOrDefault("readParallel", 1));
                    break;
                case NEBULA3:
                    sourceMap.put("metaAddr", sourceConfig.getParams().get("metaAddr"));
                    sourceMap.put("user", sourceConfig.getParams().get("user"));
                    sourceMap.put("password", sourceConfig.getParams().get("password"));
                    addIfNotNull(sourceMap, "space", sourceConfig.getParams().get("space"));
                    addIfNotNull(sourceMap, "label", sourceConfig.getParams().get("label"));
                    addIfNotNull(sourceMap, "fetchSize", sourceConfig.getParams().getOrDefault("fetchSize", 2000));
                    break;
                case MAXCOMPUTE:
                    sourceMap.put("odpsUrl", sourceConfig.getParams().get("odpsUrl"));
                    sourceMap.put("tunnelUrl", sourceConfig.getParams().get("tunnelUrl"));
                    sourceMap.put("accessKeyId", sourceConfig.getParams().get("accessKeyId"));
                    sourceMap.put("accessKeySecret", sourceConfig.getParams().get("accessKeySecret"));
                    sourceMap.put("project", sourceConfig.getParams().get("project"));
                    sourceMap.put("table", sourceConfig.getParams().get("table"));
                    sourceMap.put("partitionSpec", sourceConfig.getParams().get("partitionSpec"));
                    sourceMap.put("readParallel", sourceConfig.getParams().getOrDefault("readParallel", 1));
                    break;
                default:

            }
            // 构建nodetypes
            if (sourceConfig.getNodeConfigs() != null && !sourceConfig.getNodeConfigs().isEmpty()) {
                List<ConfigObject> nodeTypesList = sourceConfig.getNodeConfigs().stream()
                        .map(this::buildNodeTypeConfig)
                        .collect(Collectors.toList());
                sourceMap.put("nodetypes", nodeTypesList);
            }
            // 构建edgetypes
            if (sourceConfig.getEdgeConfigs() != null && !sourceConfig.getEdgeConfigs().isEmpty()) {
                List<ConfigObject> edgeTypesList = sourceConfig.getEdgeConfigs().stream()
                        .map(this::buildEdgeTypeConfig)
                        .collect(Collectors.toList());
                sourceMap.put("edgetypes", edgeTypesList);
            }
            sourceList.add(ConfigValueFactory.fromMap(sourceMap));
        }
        return ConfigValueFactory.fromIterable(sourceList);
    }

    private ConfigObject buildNodeTypeConfig(NodeConfig nodeConfig) {
        Map<String, Object> nodeMap = new LinkedHashMap<>();
        nodeMap.put("name", nodeConfig.getNodeType());
        nodeMap.put("sourceFields", buildCompactList(nodeConfig.getSourceProps()));
        nodeMap.put("nebulaFields", buildCompactList(nodeConfig.getNodeProps()));
        nodeMap.put("batchSize", nodeConfig.getBatchSize());
        nodeMap.put("writeMode", nodeConfig.getMode().getMode());
        return ConfigValueFactory.fromMap(nodeMap);
    }

    private ConfigObject buildEdgeTypeConfig(EdgeConfig edgeConfig) {
        Map<String, Object> edgeMap = new LinkedHashMap<>();
        edgeMap.put("name", edgeConfig.getEdgeType());
        edgeMap.put("sourceKeys", edgeConfig.getSourceSrcPks());
        edgeMap.put("nebulaSrcKeys", edgeConfig.getSrcNodePks());
        edgeMap.put("targetKeys", edgeConfig.getSourceDstPks());
        edgeMap.put("nebulaDstKeys", edgeConfig.getDstNodePks());

        edgeMap.put("sourceFields", edgeConfig.getSourceProps());
        edgeMap.put("nebulaFields", edgeConfig.getEdgeProps());
        edgeMap.put("batchSize", edgeConfig.getBatchSize());
        edgeMap.put("writeMode", edgeConfig.getMode().getMode());
        edgeMap.put("ignoreHangingEdge", edgeConfig.isIgnoreHangingEdge());
        return ConfigValueFactory.fromMap(edgeMap);
    }


    private ConfigValue buildErrorConfig(ConfigRequest request) {
        Map<String, Object> errorMap = new LinkedHashMap<>();
        errorMap.put("path", request.getErrorPath());
        errorMap.put("maxRecords", request.getMaxErrorRecords());
        return ConfigValueFactory.fromMap(errorMap);
    }

    private ConfigValue buildCheckpointConfig(ConfigRequest request) {
        Map<String, Object> checkpointMap = new LinkedHashMap<>();
        checkpointMap.put("path", request.getCheckpointPath());
        checkpointMap.put("resume", request.isResume());
        return ConfigValueFactory.fromMap(checkpointMap);
    }


    private void addIfNotNull(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }


    private ConfigValue buildCompactList(List<String> list){
        String compactList = "[" + String.join(", ", list) + "]";
        return ConfigFactory.parseString("value: " + compactList).getValue("value");
    }
}
