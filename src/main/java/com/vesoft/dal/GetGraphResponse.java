/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.dal;

import java.util.List;

public class GetGraphResponse {
    private int          code = -1;
    private String       msg;
    private List<String> graph;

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

    public List<String> getGraph() {
        return graph;
    }

    public void setGraph(List<String> graph) {
        this.graph = graph;
    }
}
