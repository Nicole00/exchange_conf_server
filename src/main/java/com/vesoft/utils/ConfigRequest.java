/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import java.util.List;

public class ConfigRequest {
    private String       errorPath = "/tmp/errors";
    private int          maxErrorRecords = 10000;
    private String       checkpointPath = "/tmp/checkpoint";
    private boolean      resume          = false;

    private List<SourceConfig> sourceConfigs;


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

    public List<SourceConfig> getSourceConfigs() {
        return sourceConfigs;
    }

    public void setSourceConfigs(List<SourceConfig> sourceConfigs) {
        this.sourceConfigs = sourceConfigs;
    }
}
