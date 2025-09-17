/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.dal;

import java.util.ArrayList;
import java.util.List;

public class Nebula3SpacesResponse {
    private int    code = -1;
    private String msg;

    private String metaServer;
    private List<String> spaces = new ArrayList<>();
    private List<String> tags   = new ArrayList<>();
    private List<String> edges  = new ArrayList<>();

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

    public String getMetaServer() {
        return metaServer;
    }

    public void setMetaServer(String metaServer) {
        this.metaServer = metaServer;
    }

    public List<String> getSpaces() {
        return spaces;
    }

    public void setSpaces(List<String> spaces) {
        this.spaces = spaces;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<String> getEdges() {
        return edges;
    }

    public void setEdges(List<String> edges) {
        this.edges = edges;
    }
}
