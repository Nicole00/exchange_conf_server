/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SourceConfig {
    private String              sourceType;
    private Map<String, Object> params      = new HashMap<>();
    private List<EdgeConfig>    edgeConfigs = new ArrayList<>();

    private List<NodeConfig> nodeConfigs = new ArrayList<>();

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    public List<EdgeConfig> getEdgeConfigs() {
        return edgeConfigs;
    }

    public void setEdgeConfigs(List<EdgeConfig> edgeConfigs) {
        this.edgeConfigs = edgeConfigs;
    }

    public List<NodeConfig> getNodeConfigs() {
        return nodeConfigs;
    }

    public void setNodeConfigs(List<NodeConfig> nodeConfigs) {
        this.nodeConfigs = nodeConfigs;
    }


    @Override
    public int hashCode() {
        int result = Objects.hashCode(sourceType);

        // 包含 params 的哈希计算
        result = 31 * result + paramsHashCode(params);

        // 包含 edgeConfigs 中所有 edgeType 的哈希计算
        result = 31 * result + edgeConfigsHashCode(edgeConfigs);

        // 包含 nodeConfigs 中所有 nodeType 的哈希计算
        result = 31 * result + nodeConfigsHashCode(nodeConfigs);

        return result;
    }

    // 计算 params 的哈希值
    private int paramsHashCode(Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return 0;
        }

        int hash = 1;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            hash = 31 * hash + Objects.hashCode(entry.getKey());
            hash = 31 * hash + Objects.hashCode(entry.getValue());
        }
        return hash;
    }

    // 计算 edgeConfigs 中所有 edgeType 的哈希值
    private int edgeConfigsHashCode(List<EdgeConfig> edgeConfigs) {
        if (edgeConfigs == null || edgeConfigs.isEmpty()) {
            return 0;
        }

        int hash = 1;
        for (EdgeConfig edgeConfig : edgeConfigs) {
            if (edgeConfig != null) {
                hash = 31 * hash + Objects.hashCode(edgeConfig.getEdgeType());
            }
        }
        return hash;
    }

    private int nodeConfigsHashCode(List<NodeConfig> nodeConfigs) {
        if (nodeConfigs == null || nodeConfigs.isEmpty()) {
            return 0;
        }

        int hash = 1;
        for (NodeConfig nodeConfig : nodeConfigs) {
            if (nodeConfig != null) {
                hash = 31 * hash + Objects.hashCode(nodeConfig.getNodeType());
            }
        }
        return hash;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SourceConfig that = (SourceConfig) o;

        return Objects.equals(sourceType, that.sourceType) &&
                Objects.equals(params, that.params) &&
                edgeConfigsEquals(edgeConfigs, that.edgeConfigs) &&
                nodeConfigsEquals(nodeConfigs, that.nodeConfigs);
    }

    private boolean edgeConfigsEquals(List<EdgeConfig> list1, List<EdgeConfig> list2) {
        if (list1 == list2) return true;
        if (list1 == null || list2 == null || list1.size() != list2.size()) return false;

        for (int i = 0; i < list1.size(); i++) {
            EdgeConfig ec1 = list1.get(i);
            EdgeConfig ec2 = list2.get(i);

            if (ec1 == null && ec2 == null) continue;
            if (ec1 == null || ec2 == null) return false;
            if (!Objects.equals(ec1.getEdgeType(), ec2.getEdgeType())) return false;
        }
        return true;
    }

    private boolean nodeConfigsEquals(List<NodeConfig> list1, List<NodeConfig> list2) {
        if (list1 == list2) return true;
        if (list1 == null || list2 == null || list1.size() != list2.size()) return false;

        for (int i = 0; i < list1.size(); i++) {
            NodeConfig nc1 = list1.get(i);
            NodeConfig nc2 = list2.get(i);

            if (nc1 == null && nc2 == null) continue;
            if (nc1 == null || nc2 == null) return false;
            if (!Objects.equals(nc1.getNodeType(), nc2.getNodeType())) return false;
        }
        return true;
    }

}
