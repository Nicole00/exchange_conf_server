/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

public class BaseConfig {

    private String graphAddr;
    private String username;
    private String password;

    private String graphName;

    private String  errorPath       = "/tmp/errors";
    private int     maxErrorRecords = 1000;
    private String  checkpointPath  = "/tmp/checkpoint";
    private boolean resume          = false;

    public String getGraphAddr() {
        return graphAddr;
    }

    public void setGraphAddr(String graphAddr) {
        this.graphAddr = graphAddr;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getGraphName() {
        return graphName;
    }

    public void setGraphName(String graphName) {
        this.graphName = graphName;
    }

    public String getErrorPath() {
        return errorPath;
    }

    public void setErrorPath(String errorPath) {
        this.errorPath = errorPath;
    }

    public int getMaxErrorRecords() {
        return maxErrorRecords;
    }

    public void setMaxErrorRecords(int maxErrorRecords) {
        this.maxErrorRecords = maxErrorRecords;
    }

    public String getCheckpointPath() {
        return checkpointPath;
    }

    public void setCheckpointPath(String checkpointPath) {
        this.checkpointPath = checkpointPath;
    }

    public boolean isResume() {
        return resume;
    }

    public void setResume(boolean resume) {
        this.resume = resume;
    }
}
