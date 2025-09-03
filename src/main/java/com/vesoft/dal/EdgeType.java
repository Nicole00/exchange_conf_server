/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.dal;

import com.vesoft.schema.Property;
import java.util.ArrayList;
import java.util.List;

public class EdgeType {

    private String edgeType;

    private NodeType       srcNode;
    private NodeType       dstNode;
    private List<Property> props = new ArrayList<>();

    public String getEdgeType() {
        return edgeType;
    }

    public void setEdgeType(String edgeType) {
        this.edgeType = edgeType;
    }

    public NodeType getSrcNode() {
        return srcNode;
    }

    public void setSrcNode(NodeType srcNode) {
        this.srcNode = srcNode;
    }

    public NodeType getDstNode() {
        return dstNode;
    }

    public void setDstNode(NodeType dstNode) {
        this.dstNode = dstNode;
    }

    public List<Property> getProps() {
        return props;
    }

    public void setProps(List<Property> props) {
        this.props = props;
    }
}
