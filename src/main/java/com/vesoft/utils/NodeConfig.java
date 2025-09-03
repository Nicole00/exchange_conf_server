/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import java.util.ArrayList;
import java.util.List;

public class NodeConfig {
    private String       nodeType;
    private List<String> nodeProps = new ArrayList<>();

    private List<String> sourceProps = new ArrayList<>();

    private int batchSize = 2000;
    private WriteMode mode = WriteMode.INSERTREPLACE;

    public String getNodeType() {
        return nodeType;
    }

    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }

    public List<String> getNodeProps() {
        return nodeProps;
    }

    public void setNodeProps(List<String> nodeProps) {
        this.nodeProps = nodeProps;
    }

    public List<String> getSourceProps() {
        return sourceProps;
    }

    public void setSourceProps(List<String> sourceProps) {
        this.sourceProps = sourceProps;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public WriteMode getMode() {
        return mode;
    }

    public void setMode(WriteMode mode) {
        this.mode = mode;
    }

    // TODO 完善校验
    // 1. node 属性为主键，则必须配置主键的映射
    // 2. node 属性非空且无默认值，则必须配置该属性的映射
    public void check() {
        if (nodeProps.isEmpty() || sourceProps.isEmpty()) {
            throw new RuntimeException("node primary key prop must be mapped.");
        }
        if (nodeProps.size() != sourceProps.size()) {
            throw new RuntimeException("node prop must has the same size with source prop");
        }
    }
}
