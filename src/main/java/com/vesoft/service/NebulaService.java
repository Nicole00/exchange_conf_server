/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.service;

import com.vesoft.dal.EdgeType;
import com.vesoft.dal.NebulaConfigRequest;
import com.vesoft.dal.NodeType;
import com.vesoft.nebula.driver.graph.data.ResultSet;
import com.vesoft.nebula.driver.graph.net.NebulaClient;
import com.vesoft.schema.Property;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NebulaService {

    private static final Logger log = LoggerFactory.getLogger(NebulaService.class);

    Map<Long, NebulaClient> clients = new HashMap<>();

    public long connect(String server, String user, String passwd) throws Exception {
        NebulaClient client = NebulaClient.builder(server, user, passwd).build();
        clients.put(client.getSessionId(), client);
        log.info("connect success. clients={}", clients);
        return client.getSessionId();
    }

    public void logout(Long sessionId) {
        if (clients.containsKey(sessionId)) {
            NebulaClient client = clients.get(sessionId);
            if (client != null) {
                client.close();
            }
            clients.remove(sessionId);
        }
    }

    public String getAllGraphd(Long sessionId) throws Exception {
        ResultSet     res = checkAndGetClient(sessionId).execute("SHOW SERVICES GRAPH");
        StringBuilder sb  = new StringBuilder();
        while (res.hasNext()) {
            ResultSet.Record row = res.next();
            sb.append(row.get("host").asString())
                    .append(":")
                    .append(row.get("port").toString())
                    .append(",");
        }
        if (sb.length() > 0) {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

    public List<String> getSchema(Long sessionId) throws Exception {
        List<String> schemas = new ArrayList<>();
        ResultSet    res     = checkAndGetClient(sessionId).execute("SHOW SCHEMAS");
        if (!res.isSucceeded()) {
            throw new RuntimeException("show schemas failed:" + res.getErrorMessage());
        }
        while (res.hasNext()) {
            schemas.add(res.next().get(0).asString());
        }
        return schemas;
    }

    public List<String> getGraph(Long sessionId, String schema) throws Exception {
        List<String> graphs = new ArrayList<>();
        ResultSet    res;
        if (schema != null && !schema.isEmpty()) {
            res = checkAndGetClient(sessionId).execute(String.format("SESSION SET SCHEMA `%s`", schema));
            if (!res.isSucceeded()) {
                throw new RuntimeException("session set schema failed:" + res.getErrorMessage());
            }
        }
        res = checkAndGetClient(sessionId).execute("SHOW GRAPHS");
        if (!res.isSucceeded()) {
            throw new RuntimeException("show graphs failed:" + res.getErrorMessage());
        }
        while (res.hasNext()) {
            graphs.add(res.next().get("name").asString());
        }
        return graphs;
    }

    public void configNebula(Long sessionId, NebulaConfigRequest request) throws Exception {
        ResultSet res;
        if (request.getSchema() != null && !request.getSchema().isEmpty()) {
            res = checkAndGetClient(sessionId).execute("SESSION SET SCHEMA `" + request.getSchema() + "`");
            if (!res.isSucceeded()) {
                throw new RuntimeException("session set failed:" + res.getErrorMessage());
            }
        }
        if (request.getDdl() != null && !request.getDdl().isEmpty()) {
            for (String ddl : request.getDdl()) {
                if (ddl == null || ddl.isEmpty()) {
                    continue;
                }
                res = checkAndGetClient(sessionId).execute(ddl);
                if (!res.isSucceeded()) {
                    throw new RuntimeException(ddl + " failed:" + res.getErrorMessage());
                }
            }
        }
        res = checkAndGetClient(sessionId).execute("DESC GRAPH `" + request.getGraphName() + "`");
        if (!res.isSucceeded()) {
            throw new RuntimeException("desc graph " + request.getGraphName() + " failed:" + res.getErrorMessage());
        }
    }

    public List<String> getNodeTypes(Long sessionId, String graph) throws Exception {
        NebulaClient client    = checkAndGetClient(sessionId);
        String       graphType = getGraphType(client, graph);
        ResultSet    res       = client.execute(String.format("call describe_graph_type('%s') filter entity_type='Node' return type_name", graphType));
        List<String> nodeTypes = new ArrayList<>();
        while (res.hasNext()) {
            nodeTypes.add(res.next().get("type_name").asString());
        }
        return nodeTypes;
    }

    public List<String> getEdgeTypes(Long sessionId, String graph) throws Exception {
        NebulaClient client    = checkAndGetClient(sessionId);
        String       graphType = getGraphType(client, graph);
        ResultSet    res       = client.execute(String.format("call describe_graph_type('%s') filter entity_type='Edge' return type_name", graphType));
        List<String> edgeTypes = new ArrayList<>();
        while (res.hasNext()) {
            edgeTypes.add(res.next().get("type_name").asString());
        }
        return edgeTypes;
    }


    public NodeType getNodeTypeSchema(Long sessionId, String graph, String nodeType) throws Exception {
        NebulaClient client    = checkAndGetClient(sessionId);
        String       graphType = getGraphType(client, graph);
        ResultSet    res       = client.execute(String.format("DESC NODE TYPE `%s` OF `%s`", nodeType, graphType));
        if (!res.isSucceeded()) {
            throw new RuntimeException("desc node type for " + nodeType + " failed:" + res.getErrorMessage());
        }
        NodeType nodeSchema = new NodeType();
        nodeSchema.setNodeType(nodeType);
        List<Property> props = new ArrayList<>();
        while (res.hasNext()) {
            ResultSet.Record row  = res.next();
            Property         prop = new Property();
            prop.setName(row.get("property_name").asString());
            prop.setDataType(row.get("data_type").asString());
            prop.setNullable(row.get("nullable").asBoolean());
            if (!row.get("primary_key").isNull()
                    && row.get("primary_key").asString().equals("Y")) {
                prop.setPk(true);
            }
            if (row.get("default").asString().isEmpty()) {
                prop.setHasDefault(false);
            } else {
                prop.setHasDefault(true);
            }
            props.add(prop);
        }
        nodeSchema.setProps(props);
        return nodeSchema;
    }

    public EdgeType getEdgeTypeSchema(Long sessionId, String graph, String edgeType) throws Exception {
        NebulaClient client    = checkAndGetClient(sessionId);
        String       graphType = getGraphType(client, graph);
        ResultSet    res       = client.execute(String.format("DESC EDGE TYPE `%s` OF `%s`", edgeType, graphType));
        if (!res.isSucceeded()) {
            throw new RuntimeException("desc edge type for " + edgeType + " failed:" + res.getErrorMessage());
        }
        EdgeType edgeSchema = new EdgeType();
        edgeSchema.setEdgeType(edgeType);
        List<Property> props = new ArrayList<>();
        while (res.hasNext()) {
            ResultSet.Record row  = res.next();
            Property         prop = new Property();
            prop.setName(row.get("property_name").asString());
            prop.setNullable(row.get("nullable").asBoolean());
            if (row.get("default").asString().isEmpty()) {
                prop.setHasDefault(false);
            } else {
                prop.setHasDefault(true);
            }
            props.add(prop);
        }
        edgeSchema.setProps(props);

        // get src node type and dst node type
        res = client.execute(String.format("CALL describe_graph_type('%s') filter entity_type='Edge' return type_pattern", graphType));
        if (!res.isSucceeded()) {
            throw new RuntimeException("desc graph type failed: " + res.getErrorMessage());
        }
        String typePattern = res.next().get(0).asString();

        String  srcNodeType              = null;
        String  dstNodeType              = null;
        String  edgeDirectionPattern     = "\\((.*?)\\)-\\[.*?\\]->\\((.*?)\\)";
        Pattern patternWithEdgeDirection = Pattern.compile(edgeDirectionPattern);
        Matcher matcherWithEdgeDirection = patternWithEdgeDirection.matcher(typePattern);
        if (matcherWithEdgeDirection.matches()) {
            srcNodeType = matcherWithEdgeDirection.group(1);
            dstNodeType = matcherWithEdgeDirection.group(2);
        } else {
            throw new RuntimeException("Cannot parse the edge type pattern:" + typePattern);
        }
        edgeSchema.setSrcNode(getNodeTypeSchema(sessionId, graph, srcNodeType));
        edgeSchema.setDstNode(getNodeTypeSchema(sessionId, graph, dstNodeType));
        return edgeSchema;
    }


    private String getGraphType(NebulaClient client, String graph) throws Exception {
        ResultSet res = client.execute("DESC GRAPH `" + graph + "`");
        if (!res.isSucceeded()) {
            throw new RuntimeException("desc graph " + graph + " failed:" + res.getErrorMessage());
        }
        String graphType = res.next().get("graph_type_name").asString();
        return graphType;
    }

    private NebulaClient checkAndGetClient(Long sessionId) {
        if (!clients.containsKey(sessionId)) {
            log.error("clients does not contain sessionId:{}", sessionId);
            throw new RuntimeException("session not found");
        }
        return clients.get(sessionId);
    }
}
