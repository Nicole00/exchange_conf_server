/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
}
