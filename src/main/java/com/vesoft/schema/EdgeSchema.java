/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.schema;

import java.util.ArrayList;
import java.util.List;

public class EdgeSchema {
    private String         type;
    private NodeSchema     srcNodeSchema;
    private NodeSchema     dstNodeSchema;
    private List<Property> props = new ArrayList<>();

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public NodeSchema getSrcNodeSchema() {
        return srcNodeSchema;
    }

    public void setSrcNodeSchema(NodeSchema srcNodeSchema) {
        this.srcNodeSchema = srcNodeSchema;
    }

    public NodeSchema getDstNodeSchema() {
        return dstNodeSchema;
    }

    public void setDstNodeSchema(NodeSchema dstNodeSchema) {
        this.dstNodeSchema = dstNodeSchema;
    }

    public List<Property> getProps() {
        return props;
    }

    public void setProps(List<Property> props) {
        this.props = props;
    }
}
