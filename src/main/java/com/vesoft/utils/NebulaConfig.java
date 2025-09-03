/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import java.util.List;

public class NebulaConfig {
    private String address;
    private String user;
    private String password;
    private String graphName;
    private String schema              = null;
    private String timezone            = null;
    private String dateFormat          = null;
    private String localDatetimeFormat = null;
    private String zonedDateTimeFormat = null;
    private String localTimeFormat     = null;
    private String zonedTimeFormat     = null;
    private int    connectTimeoutMs    = 5000;
    private int    requestTimeoutMs    = 6000;

    private int          retryTimes          = 1;
    private int          retryIntervalTimeMs = 100;
    private List<String> preHooks;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public String getLocalDatetimeFormat() {
        return localDatetimeFormat;
    }

    public void setLocalDatetimeFormat(String localDatetimeFormat) {
        this.localDatetimeFormat = localDatetimeFormat;
    }

    public String getZonedDateTimeFormat() {
        return zonedDateTimeFormat;
    }

    public void setZonedDateTimeFormat(String zonedDateTimeFormat) {
        this.zonedDateTimeFormat = zonedDateTimeFormat;
    }

    public String getLocalTimeFormat() {
        return localTimeFormat;
    }

    public void setLocalTimeFormat(String localTimeFormat) {
        this.localTimeFormat = localTimeFormat;
    }

    public String getZonedTimeFormat() {
        return zonedTimeFormat;
    }

    public void setZonedTimeFormat(String zonedTimeFormat) {
        this.zonedTimeFormat = zonedTimeFormat;
    }

    public String getGraphName() {
        return graphName;
    }

    public void setGraphName(String graphName) {
        this.graphName = graphName;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getRequestTimeoutMs() {
        return requestTimeoutMs;
    }

    public void setRequestTimeoutMs(int requestTimeoutMs) {
        this.requestTimeoutMs = requestTimeoutMs;
    }

    public int getRetryTimes() {
        return retryTimes;
    }

    public void setRetryTimes(int retryTimes) {
        this.retryTimes = retryTimes;
    }

    public int getRetryIntervalTimeMs() {
        return retryIntervalTimeMs;
    }

    public void setRetryIntervalTimeMs(int retryIntervalTimeMs) {
        this.retryIntervalTimeMs = retryIntervalTimeMs;
    }

    public List<String> getPreHooks() {
        return preHooks;
    }

    public void setPreHooks(List<String> preHooks) {
        this.preHooks = preHooks;
    }
}
