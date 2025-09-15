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
import com.vesoft.controller.ExchangeController;
import com.vesoft.dal.NebulaConfigRequest;
import com.vesoft.utils.ConfigRequest;
import com.vesoft.utils.DataSourceType;
import com.vesoft.utils.EdgeConfig;
import com.vesoft.utils.NodeConfig;
import com.vesoft.utils.SourceConfig;
import com.vesoft.utils.WriteMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ConfigService {

    private static final Logger log = LoggerFactory.getLogger(ConfigService.class);

    @Value("${cli.name:cli-5.1.0.jar}")
    private String cliName = "cli-5.1.0.jar";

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
        String        configString = service.generateConfig(0L, nebulaConfig, request);
        System.out.println(configString);

    }

    Map<Long, String> configContent = new HashMap<>();

    public void removeConfig(Long sessionId) {
        configContent.remove(sessionId);
    }

    public String generateConfig(Long sessionId, NebulaConfigRequest nebulaConfigRequest, ConfigRequest request) {
        Config configBuilder = ConfigFactory.parseString("")
                .withValue("nebula", buildNebulaConfig(nebulaConfigRequest))
                .withValue("error", buildErrorConfig(request))
                .withValue("checkPoint", buildCheckpointConfig(request))
                .withValue("sources", buildSourcesConfig(request));
        String rendered = configBuilder.root().render(ConfigRenderOptions.defaults()
                                                              .setOriginComments(false)
                                                              .setComments(false)
                                                              .setFormatted(true));

        configContent.put(sessionId, rendered);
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
                    sourceMap.put("user", sourceConfig.getParams().get("username"));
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


    private ConfigValue buildCompactList(List<String> list) {
        String compactList = "[" + String.join(", ", list) + "]";
        return ConfigFactory.parseString("value: " + compactList).getValue("value");
    }


    public String importData(Long sessionId, int executorNum, int executorCore) {
        if (!configContent.containsKey(sessionId)) {
            throw new RuntimeException("配置未生成，请先生成配置");
        }
        String config   = configContent.get(sessionId);
        String fileName = sessionId + ".conf";

        // 获取当前工作目录（服务所在目录）
        String currentWorkingDir = System.getProperty("user.dir");
        File   configFile        = new File(currentWorkingDir, fileName);

        // 1. 将配置内容写入文件
        try (FileWriter writer = new FileWriter(configFile)) {
            writer.write(config);
            writer.flush();
            log.info("配置文件已写入: " + configFile.getAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("写入配置文件失败: " + e.getMessage(), e);
        }

        // 2. 构建执行命令
        // 假设 cli-5.1.0.jar 也在当前工作目录下
        String jarPath = Paths.get(currentWorkingDir, cliName).toString();
        log.info("cli jar path: {}", jarPath);

        int eNum  = executorNum == 0 ? 10 : executorNum;
        int eCore = executorCore == 0 ? 10 : executorCore;
        ProcessBuilder processBuilder = new ProcessBuilder(
                "java", "-jar", jarPath,
                "-f", configFile.getAbsolutePath(),
                "-n", String.valueOf(eNum),
                "-p", String.valueOf(eCore)
        );

        // 设置工作目录为当前目录
        processBuilder.directory(new File(currentWorkingDir));

        // 重定向错误流到输出流，以便一起捕获
        processBuilder.redirectErrorStream(true);

        Process process  = null;
        String  output   = null;
        int     exitCode = -1;

        try {
            // 3. 启动进程并执行命令
            process = processBuilder.start();

            // 4. 捕获命令输出
            output = readProcessOutput(process.getInputStream());

            // 5. 等待进程执行完成，并获取退出码
            boolean finished = process.waitFor(1, TimeUnit.HOURS); // 设置1小时超时
            if (finished) {
                exitCode = process.exitValue();
            } else {
                throw new RuntimeException("前端等待超时，请去后台查看");
            }

            log.info("CLI命令执行完成，退出码: {} ", exitCode);
            log.info("输出内容: {}", output);

            // 6. 根据退出码判断执行结果
            if (exitCode != 0) {
                throw new RuntimeException("数据导入失败（退出码: " + exitCode + "）: " + output);
            }

            // 7. 返回输出内容给前端
            return output;
        } catch (IOException e) {
            throw new RuntimeException("执行CLI命令时发生IO异常: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断状态
            throw new RuntimeException("命令执行被中断", e);
        }
    }


    /**
     * 读取进程输出流的内容
     */
    private String readProcessOutput(InputStream inputStream) throws IOException {
        StringBuilder outputBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                outputBuilder.append(line).append(System.lineSeparator());
            }
        }
        return outputBuilder.toString().trim();
    }
}
