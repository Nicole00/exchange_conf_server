/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import java.util.Map;

public class DataSourceConnection {
    private DataSourceType      type;
    private Map<String, String> connectionParam;

    private String configPath;

    public DataSourceType getType() {
        return type;
    }

    public void setType(DataSourceType type) {
        this.type = type;
    }

    public Map<String, String> getConnectionParam() {
        return connectionParam;
    }

    public void setConnectionParam(Map<String, String> connectionParam) {
        this.connectionParam = connectionParam;
    }

    public String getConfigPath() {
        return configPath;
    }

    public void setConfigPath(String configPath) {
        this.configPath = configPath;
    }

    @Override
    public String toString() {
        return "DataSourceConnection{" +
                "type=" + type +
                ", connectionParam=" + connectionParam +
                ", configPath='" + configPath + '\'' +
                '}';
    }
}
