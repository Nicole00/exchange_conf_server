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
import com.vesoft.dal.NebulaConfigRequest;
import com.vesoft.dal.NodeSchemaResponse;
import com.vesoft.dal.NodeType;
import com.vesoft.nebula.proto.common.Common;
import com.vesoft.schema.Property;
import com.vesoft.service.ConfigService;
import com.vesoft.service.DataSourceService;
import com.vesoft.service.NebulaService;
import com.vesoft.utils.ConfigRequest;
import com.vesoft.utils.DataSourceConnection;
import com.vesoft.utils.DataSourceType;
import com.vesoft.utils.EdgeConfig;
import com.vesoft.utils.NodeConfig;
import com.vesoft.utils.SourceConfig;
import com.vesoft.utils.WriteMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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


    private NebulaConfigRequest nebulaConfig;

    private List<SourceConfig> sourceConfigs = new ArrayList<>();

    private String graphAddr;
    private String username;
    private String password;

    private String graphName;

    private String  errorPath       = "/tmp/errors";
    private int     maxErrorRecords = 1000;
    private String  checkpointPath  = "/tmp/checkpoint";
    private boolean resume          = false;

    @GetMapping("/connect")
    public ConnectResponse connect(@RequestParam String server,
                                   @RequestParam String username,
                                   @RequestParam String password) {
        log.info(String.format("enter connect: server{%s},username{%s},password{%s}", server, username, password));
        ConnectResponse response = new ConnectResponse();
        this.graphAddr = server;
        this.username = username;
        this.password = password;
        try {
            long sessionId = nebulaService.connect(server, username, password);
            response.setCode(0);
            response.setSessionId(sessionId);
            return response;
        } catch (Exception e) {
            log.error("connect nebula error:", e);
            response.setMessage(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getSchema")
    public GetSchemaResponse getSchema() {
        log.info("enter getSchema");
        GetSchemaResponse response = new GetSchemaResponse();
        try {
            response.setSchema(nebulaService.getSchema());
            response.setCode(0);
            return response;
        } catch (Exception e) {
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getGraph")
    public GetGraphResponse getGraph(@RequestParam String schema) {
        log.info("enter getGraph");
        GetGraphResponse response = new GetGraphResponse();
        try {
            response.setGraph(nebulaService.getGraph(schema));
            response.setCode(0);
            return response;
        } catch (Exception e) {
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @PostMapping("/setNebulaConfig")
    public ConfigNebulaGraphResponse setNebulaConfig(@RequestBody NebulaConfigRequest request) {
        log.info("enter setNebulaConfig:" + request);
        ConfigNebulaGraphResponse response = new ConfigNebulaGraphResponse();
        request.setGraphAddr(graphAddr);
        request.setUser(username);
        request.setPasswd(password);
        this.graphName = request.getGraphName();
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

        this.nebulaConfig = request;
        nebulaConfig.format();

        try {
            nebulaService.connectNebula(request);
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("connect nebula failed", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/saveErrors")
    public CommonResponse saveErrors(@RequestParam String path, @RequestParam int maxRecords) {
        log.info("enter saveErrors");
        CommonResponse response = new CommonResponse();
        if (path != null && path.isEmpty()) {
            this.errorPath = path;
        }
        this.maxErrorRecords = maxRecords;
        response.setCode(0);
        return response;
    }

    @GetMapping("/saveCheckpoint")
    public CommonResponse saveCheckpoint(@RequestParam String path, @RequestParam boolean resume) {
        log.info("enter saveCheckpoint");
        CommonResponse response = new CommonResponse();
        if (path != null && path.isEmpty()) {
            this.checkpointPath = path;
        }
        this.resume = resume;
        response.setCode(0);
        return response;
    }

    @GetMapping("/getNodeTypes")
    public GetTypesResponse getNodeTypes(@RequestParam String graphName) {
        GetTypesResponse response = new GetTypesResponse();
        try {
            List<String> nodeTypes = nebulaService.getNodeTypes(graphName);
            response.setCode(0);
            response.setTypes(nodeTypes);
            return response;
        } catch (Exception e) {
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getEdgeTypes")
    public GetTypesResponse getEdgeTypes(@RequestParam String graphName) {
        GetTypesResponse response = new GetTypesResponse();
        try {
            List<String> edgeTypes = nebulaService.getEdgeTypes(graphName);
            response.setCode(0);
            response.setTypes(edgeTypes);
            return response;
        } catch (Exception e) {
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
            return response;
        } catch (Exception e) {
            log.error("get columns failed", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @GetMapping("/getNodeSchema")
    public NodeSchemaResponse getNodeSchema(@RequestParam String nodeType) {
        log.info("enter getNodeSchema, graphName={}, nodeType={}", graphName, nodeType);
        NodeSchemaResponse response = new NodeSchemaResponse();
        try {
            NodeType nodeTypeSchema = nebulaService.getNodeTypeSchema(graphName, nodeType);
            response.setTypeName(nodeType);
            response.setProperties(nodeTypeSchema.getProps());
            response.setCode(0);
            return response;
        } catch (Exception e) {
            log.error("getNodeSchema error", e);
            response.setMsg(e.getMessage());
            return response;
        }
    }


    @GetMapping("/getEdgeSchema")
    public EdgeSchemaResponse getEdgeSchema(@RequestParam String edgeType) {
        log.info("enter getEdgeSchema, graphName={}, edgeType={}", graphName, edgeType);
        EdgeSchemaResponse response = new EdgeSchemaResponse();
        try {
            EdgeType edgeTypeSchema = nebulaService.getEdgeTypeSchema(graphName, edgeType);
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
            response.setMsg(e.getMessage());
            return response;
        }
    }

    @PostMapping("save-sourceConfig")
    public CommonResponse saveSourceConfig(@RequestBody ConfigRequest sourceConfigRequest) {
        log.info("enter save SourceConfig, sourceConfigRequest={}", sourceConfigRequest);
        CommonResponse response = new CommonResponse();
        try {
            sourceConfigs.addAll(sourceConfigRequest.getSourceConfigs());
            response.setCode(0);
        } catch (Exception e) {
            log.error("add source configs error,", e);
            response.setMsg("add source configs error:" + e.getMessage());
        }
        return response;
    }

    @GetMapping("generate-config")
    public GenerateConfigResponse generateConfig(@RequestParam String writeMode,
                                                 @RequestParam int batchSize,
                                                 @RequestParam boolean ignoreHangingEdge) {
        GenerateConfigResponse response      = new GenerateConfigResponse();
        ConfigRequest          configRequest = new ConfigRequest();
        configRequest.setSourceConfigs(sourceConfigs);
        configRequest.setErrorPath(errorPath);
        configRequest.setMaxErrorRecords(maxErrorRecords);
        configRequest.setCheckpointPath(checkpointPath);
        configRequest.setResume(resume);

        for (SourceConfig source : configRequest.getSourceConfigs()) {
            for (NodeConfig nodeConfig : source.getNodeConfigs()) {
                nodeConfig.setMode(WriteMode.withMode(writeMode));
                nodeConfig.setBatchSize(batchSize);
            }
            for (EdgeConfig edgeConfig : source.getEdgeConfigs()) {
                edgeConfig.setMode(WriteMode.withMode(writeMode));
                edgeConfig.setBatchSize(batchSize);
                edgeConfig.setIgnoreHangingEdge(ignoreHangingEdge);
            }
        }
        try {
            String configContent = configService.generateConfig(nebulaConfig, configRequest);
            response.setCode(0);
            response.setConfig(configContent);
        } catch (Exception e) {
            response.setMsg(e.getMessage());
        }
        return response;
    }

}
