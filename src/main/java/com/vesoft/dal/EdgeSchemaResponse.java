/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.dal;

import com.vesoft.schema.Property;
import java.util.List;

public class EdgeSchemaResponse {
    private int            code = -1;
    private    String         msg;
    private    String         typeName;

    private String srcNodeType;
    private List<Property> srcPks;
    private String         dstNodeType;
    private List<Property> dstPks;

    private    List<Property> properties;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getSrcNodeType() {
        return srcNodeType;
    }

    public void setSrcNodeType(String srcNodeType) {
        this.srcNodeType = srcNodeType;
    }

    public List<Property> getSrcPks() {
        return srcPks;
    }

    public void setSrcPks(List<Property> srcPks) {
        this.srcPks = srcPks;
    }

    public String getDstNodeType() {
        return dstNodeType;
    }

    public void setDstNodeType(String dstNodeType) {
        this.dstNodeType = dstNodeType;
    }

    public List<Property> getDstPks() {
        return dstPks;
    }

    public void setDstPks(List<Property> dstPks) {
        this.dstPks = dstPks;
    }

    public List<Property> getProperties() {
        return properties;
    }

    public void setProperties(List<Property> properties) {
        this.properties = properties;
    }
}
