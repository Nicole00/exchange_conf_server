/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.controller;

import com.vesoft.dal.CommonResponse;
import com.vesoft.dal.ConfigNebulaGraphResponse;
import com.vesoft.dal.ConnectResponse;
import com.vesoft.dal.DataSourceColumnsResponse;
import com.vesoft.dal.EdgeSchemaResponse;
import com.vesoft.dal.EdgeType;
import com.vesoft.dal.GenerateConfigResponse;
import com.vesoft.dal.GetGraphResponse;
import com.vesoft.dal.GetSchemaResponse;
import com.vesoft.dal.GetSourceParamsResponse;
import com.vesoft.dal.GetTypesResponse;
import com.vesoft.dal.ImportResponse;
import com.vesoft.dal.Nebula3SpacesResponse;
import com.vesoft.dal.NebulaConfigRequest;
import com.vesoft.dal.NodeSchemaResponse;
import com.vesoft.dal.NodeType;
import com.vesoft.schema.Property;
import com.vesoft.service.ConfigService;
import com.vesoft.service.DataSourceService;
import com.vesoft.service.NebulaService;
import com.vesoft.utils.BaseConfig;
import com.vesoft.utils.ConfigRequest;
import com.vesoft.utils.DataSourceConnection;
import com.vesoft.utils.DataSourceType;
import com.vesoft.utils.EdgeConfig;
import com.vesoft.utils.NodeConfig;
import com.vesoft.utils.SourceConfig;
import com.vesoft.utils.WriteMode;
import org.checkerframework.checker.units.qual.C;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import scala.Tuple2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/datasource")
public class ExchangeController {

    private static final Logger log = LoggerFactory.getLogger(ExchangeController.class);

    @Autowired
    private NebulaService nebulaService;

    @Autowired
    private DataSourceService dataSourceService;

    @Autowired
    private ConfigService configService;


    private Map<Long, NebulaConfigRequest> nebulaConfig = new HashMap<>();


    private Map<Long, List<SourceConfig>> sourceConfigs = new HashMap<>();

    private Map<Long, BaseConfig> baseConfig = new HashMap<>();

    @GetMapping("/connect")
    public ConnectResponse connect(@RequestParam String server,
                                   @RequestParam String username,
                                   @RequestParam String password) {
        log.info(String.format("enter connect: server{%s},username{%s},password{%s}", server, username, password));
        ConnectResponse response = new ConnectResponse();
        try {
            long sessionId = nebulaService.connect(server, username, password);
            nebulaConfig.put(sessionId, new NebulaConfigRequest(server, username, password));
            sourceConfigs.put(sessionId, new ArrayList<>());
            response.setCode(0);
            response.setSessionId(String.valueOf(sessionId));
            log.info("connect response: sessionId={}", sessionId);
            return response;
        } catch (Exception e) {
            log.error("connect nebula error:", e);
            response.setMessage(e.getMessage());
            return response;
        }
    }

    @GetMapping("/logout")
    public CommonResponse logout(@RequestHeader(value = "X-Token", required = true) String sessionId) {
        log.info("enter logout");
        CommonResponse response = new CommonResponse();
        try {
            Long sId = Long.valueOf(sessionId);
            nebulaConfig.remove(sId);
            sourceConfigs.remove(sId);
            nebulaService.logout(sId);
            configService.removeConfig(sId);
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("logout error", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getSchema")
    public GetSchemaResponse getSchema(@RequestHeader(value = "X-Token", required = true) String sessionId) {
        log.info("enter getSchema");
        Long              sId      = Long.valueOf(sessionId);
        GetSchemaResponse response = new GetSchemaResponse();
        try {
            response.setSchema(nebulaService.getSchema(sId));
            response.setCode(0);
            return response;
        } catch (Exception e) {
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getGraph")
    public GetGraphResponse getGraph(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                     @RequestParam String schema) {
        log.info("enter getGraph: sessionId={},schema={}", sessionId, schema);
        GetGraphResponse response = new GetGraphResponse();
        try {
            Long sId = Long.valueOf(sessionId);
            response.setGraph(nebulaService.getGraph(sId, schema));
            response.setCode(0);
            return response;
        } catch (Exception e) {
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @PostMapping("/setNebulaConfig")
    public ConfigNebulaGraphResponse setNebulaConfig(
            @RequestHeader(value = "X-Token", required = true) String sessionId,
            @RequestBody NebulaConfigRequest request) {
        log.info("enter setNebulaConfig:" + request);

        ConfigNebulaGraphResponse response = new ConfigNebulaGraphResponse();
        try {
            Long sId = Long.valueOf(sessionId);
            if (!nebulaConfig.containsKey(sId)) {
                log.info("session does not exist");
                response.setCode(401);
                response.setMsg("Session does not exist");
                return response;
            }
            // 获取服务的所有graphd 地址
            String allGraphdAddress = nebulaService.getAllGraphd(sId);
            request.setGraphAddr(allGraphdAddress);
            request.setUser(nebulaConfig.get(sId).getUser());
            request.setPasswd(nebulaConfig.get(sId).getPasswd());
            if (!baseConfig.containsKey(sId)) {
                baseConfig.put(sId, new BaseConfig());
            }
            baseConfig.get(sId).setGraphName(request.getGraphName());

            if (request.getGraphAddr() == null) {
                log.error("graphAddr must be config");
                response.setMsg("graphAddr must be config");
                return response;
            }

            if (request.getUser() == null) {
                response.setMsg("user must be config");
                return response;
            }

            if (request.getPasswd() == null) {
                response.setMsg("password must be config");
            }

            request.format();
            this.nebulaConfig.put(sId, request);
            nebulaService.configNebula(sId, request);
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("connect nebula failed", e);
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/saveErrors")
    public CommonResponse saveErrors(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                     @RequestParam String path, @RequestParam int maxRecords) {
        log.info("enter saveErrors");
        CommonResponse response = new CommonResponse();
        Long           sId      = Long.valueOf(sessionId);
        if (!baseConfig.containsKey(sId)) {
            baseConfig.put(sId, new BaseConfig());
        }
        if (path != null && path.isEmpty()) {
            baseConfig.get(sId).setErrorPath(path);
        }
        baseConfig.get(sId).setMaxErrorRecords(maxRecords);
        response.setCode(0);
        return response;
    }

    @GetMapping("/saveCheckpoint")
    public CommonResponse saveCheckpoint(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                         @RequestParam String path,
                                         @RequestParam boolean resume) {
        log.info("enter saveCheckpoint");
        CommonResponse response = new CommonResponse();
        Long           sId      = Long.valueOf(sessionId);
        if (!baseConfig.containsKey(sId)) {
            baseConfig.put(sId, new BaseConfig());
        }

        if (path != null && path.isEmpty()) {
            baseConfig.get(sId).setCheckpointPath(path);
        }
        baseConfig.get(sId).setResume(resume);
        response.setCode(0);
        return response;
    }

    @GetMapping("/getNodeTypes")
    public GetTypesResponse getNodeTypes(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                         @RequestParam String graphName) {
        GetTypesResponse response = new GetTypesResponse();
        try {
            Long         sId       = Long.valueOf(sessionId);
            List<String> nodeTypes = nebulaService.getNodeTypes(sId, graphName);
            response.setCode(0);
            response.setTypes(nodeTypes);
            return response;
        } catch (Exception e) {
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getEdgeTypes")
    public GetTypesResponse getEdgeTypes(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                         @RequestParam String graphName) {
        GetTypesResponse response = new GetTypesResponse();
        try {
            Long         sId       = Long.valueOf(sessionId);
            List<String> edgeTypes = nebulaService.getEdgeTypes(sId, graphName);
            response.setCode(0);
            response.setTypes(edgeTypes);
            return response;
        } catch (Exception e) {
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/types")
    public ResponseEntity<List<DataSourceType>> getDataSourceTypes() {
        return ResponseEntity.ok(Arrays.asList(DataSourceType.values()));
    }

    @GetMapping("/getSourceParams")
    public GetSourceParamsResponse getSourceParams(@RequestParam String type) {
        GetSourceParamsResponse response = new GetSourceParamsResponse();
        List<String>            params   = new ArrayList<>();
        switch (DataSourceType.valueOf(type)) {
            case HDFS:
            case LOCAL:
                params.add("path");
                break;
            case HIVE:
                params.add("uris");
                params.add("defaultFs");
                break;
            case JDBC:
                params.add("url");
                params.add("driver");
                params.add("table");
                params.add("username");
                params.add("password");
                params.add("query");
                params.add("partitionColumn");
                params.add("lowerBound");
                params.add("upperBound");
                params.add("fetchSize");
                params.add("readParallel");
                break;
            case NEO4J:
                params.add("server");
                params.add("user");
                params.add("password");
                params.add("database");
                params.add("statement");
                params.add("queryCount");
                params.add("readParallel");
                break;
            case NEBULA3:
                params.add("metaAddr");
                params.add("user");
                params.add("password");
                params.add("space");
                params.add("label");
                params.add("fetchSize");
                break;
            case MAXCOMPUTE:
                params.add("table");
                params.add("project");
                params.add("odpsUrl");
                params.add("tunnelUrl");
                params.add("accessKeyId");
                params.add("accessKeySecret");
                params.add("partitionSpec");
                params.add("readParallel");
                break;
            default:
                response.setMsg("do not support " + type);
        }
        response.setCode(0);
        response.setParams(params);
        return response;
    }

    @PostMapping("/columns")
    public DataSourceColumnsResponse getColumns(@RequestBody DataSourceConnection connection) {
        log.info("enter getColumns, connection={}", connection);
        DataSourceColumnsResponse response = new DataSourceColumnsResponse();
        try {
            List<List<String>> columns = dataSourceService.getColumns(connection);
            response.setCode(0);
            response.setColumns(columns);
            log.info("getColumns success. columns:{}", columns);
            return response;
        } catch (Exception e) {
            log.error("get columns failed", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getNodeSchema")
    public NodeSchemaResponse getNodeSchema(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                            @RequestParam String nodeType) {
        Long sId = Long.valueOf(sessionId);
        log.info("enter getNodeSchema, graphName={}, nodeType={}", baseConfig.get(sId).getGraphName(), nodeType);
        NodeSchemaResponse response = new NodeSchemaResponse();
        try {
            NodeType nodeTypeSchema = nebulaService.getNodeTypeSchema(sId, baseConfig.get(sId).getGraphName(), nodeType);
            response.setTypeName(nodeType);
            response.setProperties(nodeTypeSchema.getProps());
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("getNodeSchema error", e);
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
            return response;
        }
    }


    @GetMapping("/getEdgeSchema")
    public EdgeSchemaResponse getEdgeSchema(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                            @RequestParam String edgeType) {
        Long sId = Long.valueOf(sessionId);
        log.info("enter getEdgeSchema, graphName={}, edgeType={}", baseConfig.get(sId).getGraphName(), edgeType);
        EdgeSchemaResponse response = new EdgeSchemaResponse();
        try {
            EdgeType edgeTypeSchema = nebulaService.getEdgeTypeSchema(sId, baseConfig.get(sId).getGraphName(), edgeType);
            response.setTypeName(edgeType);
            response.setProperties(edgeTypeSchema.getProps());
            response.setSrcNodeType(edgeTypeSchema.getSrcNode().getNodeType());
            response.setDstNodeType(edgeTypeSchema.getDstNode().getNodeType());
            List<Property> srcNodeProps = edgeTypeSchema.getSrcNode().getProps();
            List<Property> srcNodePks   = new ArrayList<>();
            for (Property p : srcNodeProps) {
                if (p.isPk()) {
                    srcNodePks.add(p);
                }
            }
            response.setSrcPks(srcNodePks);

            List<Property> dstNodeProps = edgeTypeSchema.getDstNode().getProps();
            List<Property> dstNodePks   = new ArrayList<>();
            for (Property p : dstNodeProps) {
                if (p.isPk()) {
                    dstNodePks.add(p);
                }
            }
            response.setDstPks(dstNodePks);
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("getNodeSchema error", e);
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
            return response;
        }
    }


    @GetMapping("getSpaces")
    public Nebula3SpacesResponse getSpaces(@RequestParam String server,
                                           @RequestParam String user,
                                           @RequestParam String password) {

        log.info("enter getSpaces for nebula3");
        Nebula3SpacesResponse response = new Nebula3SpacesResponse();
        try {

            List<String> spaces = dataSourceService.getSpaces(server, user, password);

            response.setSpaces(spaces);
            response.setMetaServer(dataSourceService.getMetaServer(server, user, password));
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("getSpaces for nebula3 error", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("getTagAndEdges")
    public Nebula3SpacesResponse getTagAndEdges(@RequestParam String server,
                                                @RequestParam String user,
                                                @RequestParam String password,
                                                @RequestParam String space) {

        log.info("enter getTagAndEdges for nebula3");
        Nebula3SpacesResponse response = new Nebula3SpacesResponse();
        try {

            Tuple2<List<String>, List<String>> tagsAndEdges = dataSourceService.getTagAndEdges(server, user, password, space);
            response.setTags(tagsAndEdges._1);
            response.setEdges(tagsAndEdges._2);
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("getTagAndEdges for nebula3 error", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @PostMapping("save-sourceConfig")
    public CommonResponse saveSourceConfig(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                           @RequestBody ConfigRequest sourceConfigRequest) {
        log.info("enter save SourceConfig, sourceConfigRequest={}", sourceConfigRequest);
        CommonResponse response = new CommonResponse();
        try {
            Long sId = Long.valueOf(sessionId);
            if (!sourceConfigs.containsKey(sId)) {
                sourceConfigs.put(sId, new ArrayList<>());
            }
            this.sourceConfigs.get(sId).addAll(sourceConfigRequest.getSourceConfigs());
            response.setCode(0);
        } catch (Exception e) {
            log.error("add source configs error,", e);
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg("add source configs error:" + e.getMessage());
        }
        return response;
    }

    @GetMapping("generate-config")
    public GenerateConfigResponse generateConfig(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                                 @RequestParam String writeMode,
                                                 @RequestParam int batchSize,
                                                 @RequestParam boolean ignoreHangingEdge) {
        GenerateConfigResponse response = new GenerateConfigResponse();
        try {
            Long       sId            = Long.valueOf(sessionId);
            BaseConfig baseConfigInfo = baseConfig.get(sId);
            if (baseConfigInfo == null) {
                response.setMsg("nebula 信息未配置");
                return response;
            }

            if (!nebulaConfig.containsKey(sId)) {
                response.setMsg("nebula 信息未配置");
                return response;
            }
            if (!sourceConfigs.containsKey(sId)) {
                response.setMsg("数据源映射未配置");
                return response;
            }

            ConfigRequest configRequest = new ConfigRequest();
            configRequest.setSourceConfigs(sourceConfigs.get(sId));
            configRequest.setErrorPath(baseConfigInfo.getErrorPath());
            configRequest.setMaxErrorRecords(baseConfigInfo.getMaxErrorRecords());
            configRequest.setCheckpointPath(baseConfigInfo.getCheckpointPath());
            configRequest.setResume(baseConfigInfo.isResume());
            WriteMode mode = WriteMode.INSERTREPLACE;
            if (writeMode != null && !writeMode.isEmpty()) {
                mode = WriteMode.withMode(writeMode);
            }

            for (SourceConfig source : configRequest.getSourceConfigs()) {
                for (NodeConfig nodeConfig : source.getNodeConfigs()) {
                    nodeConfig.setMode(mode);
                    nodeConfig.setBatchSize(batchSize);
                }
                for (EdgeConfig edgeConfig : source.getEdgeConfigs()) {
                    edgeConfig.setMode(mode);
                    edgeConfig.setBatchSize(batchSize);
                    edgeConfig.setIgnoreHangingEdge(ignoreHangingEdge);
                }
            }
            String configContent = configService.generateConfig(sId, nebulaConfig.get(sId), configRequest);
            response.setCode(0);
            response.setConfig(configContent);
        } catch (Exception e) {
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("session not found")) {
                response.setCode(401);
            }
            response.setMsg(e.getMessage());
        }
        return response;
    }

    @GetMapping("cancel-config")
    public CommonResponse cancelConfig(@RequestHeader(value = "X-Token", required = true) String sessionId) {
        CommonResponse response = new CommonResponse();
        log.info("enter cancelConfig");
        Long sId = Long.valueOf(sessionId);
        nebulaConfig.remove(sId);
        sourceConfigs.remove(sId);
        baseConfig.remove(sId);
        response.setCode(0);
        return response;
    }


    @GetMapping("import")
    public ImportResponse importData(@RequestHeader(value = "X-Token", required = true) String sessionId,
                                     @RequestParam int executorNum,
                                     @RequestParam int executorCore) {
        ImportResponse response = new ImportResponse();
        log.info("enter import");
        try {
            Long   sId = Long.valueOf(sessionId);
            String res = configService.importData(sId, executorNum, executorCore);
            response.setCode(0);
            response.setRes(res);
            return response;
        } catch (Exception e) {
            log.error("import failed", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }
}
