/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.dal;

import java.io.Serializable;
import java.util.List;

public class NebulaConfigRequest implements Serializable {
    private String       graphAddr;
    private String       user;
    private String       passwd;
    private String       schema;
    private String       graphName;
    private List<String> ddl;
    private long         connectTimeoutMs = 6000;
    private long         requestTimeoutMs = 6000;
    private int          retryTimes       = 1;
    private long         retryIntervalMs  = 0;
    private boolean      enableDataCheck  = false;
    private String       timeZone;
    private String       dateFormat;
    private String       localDatetimeFormat;
    private String       zonedDatetimeFormat;
    private String       localTimeFormat;
    private String       zonedTimeFormat;

    public NebulaConfigRequest() {
    }

    public NebulaConfigRequest(String graphAddr, String user, String passwd) {
        this.graphAddr = graphAddr;
        this.user = user;
        this.passwd = passwd;
    }

    public String getGraphAddr() {
        return graphAddr;
    }

    public void setGraphAddr(String graphAddr) {
        this.graphAddr = graphAddr;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public String getGraphName() {
        return graphName;
    }

    public void setGraphName(String graphName) {
        this.graphName = graphName;
    }

    public List<String> getDdl() {
        return ddl;
    }

    public void setDdl(List<String> ddl) {
        this.ddl = ddl;
    }

    public long getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(long connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public long getRequestTimeoutMs() {
        return requestTimeoutMs;
    }

    public void setRequestTimeoutMs(long requestTimeoutMs) {
        this.requestTimeoutMs = requestTimeoutMs;
    }

    public int getRetryTimes() {
        return retryTimes;
    }

    public void setRetryTimes(int retryTimes) {
        this.retryTimes = retryTimes;
    }

    public long getRetryIntervalMs() {
        return retryIntervalMs;
    }

    public void setRetryIntervalMs(long retryIntervalMs) {
        this.retryIntervalMs = retryIntervalMs;
    }

    public boolean isEnableDataCheck() {
        return enableDataCheck;
    }

    public void setEnableDataCheck(boolean enableDataCheck) {
        this.enableDataCheck = enableDataCheck;
    }

    public String getTimezone() {
        return timeZone;
    }

    public void setTimezone(String timezone) {
        this.timeZone = timezone;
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

    public String getZonedDatetimeFormat() {
        return zonedDatetimeFormat;
    }

    public void setZonedDatetimeFormat(String zonedDatetimeFormat) {
        this.zonedDatetimeFormat = zonedDatetimeFormat;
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


    public void format() {
        if (schema == null || schema.isEmpty() || schema.equalsIgnoreCase("null")) {
            schema = null;
        }
        if (timeZone == null
                || timeZone.isEmpty()
                || timeZone.equalsIgnoreCase("null")) {
            timeZone = null;
        }
        if (dateFormat == null
                || dateFormat.isEmpty()
                || dateFormat.equalsIgnoreCase("null")) {
            dateFormat = null;
        }

        if (localDatetimeFormat == null
                || localDatetimeFormat.isEmpty()
                || localDatetimeFormat.equalsIgnoreCase("null")) {
            localDatetimeFormat = null;
        }

        if (zonedDatetimeFormat == null
                || zonedDatetimeFormat.isEmpty()
                || zonedDatetimeFormat.equalsIgnoreCase("null")) {
            zonedDatetimeFormat = null;
        }

        if (localDatetimeFormat == null
                || localDatetimeFormat.isEmpty()
                || localDatetimeFormat.equalsIgnoreCase("null")) {
            localDatetimeFormat = null;
        }

        if (localTimeFormat == null
                || localTimeFormat.isEmpty()
                || localTimeFormat.equalsIgnoreCase("null")) {
            localTimeFormat = null;
        }
        if (zonedTimeFormat == null
                || zonedTimeFormat.isEmpty()
                || zonedTimeFormat.equalsIgnoreCase("null")) {
            zonedTimeFormat = null;
        }
        if (ddl != null && !ddl.isEmpty()) {
            ddl.removeIf(gql -> gql.trim().isEmpty());
        }
    }

    @Override
    public String toString() {
        return "NebulaConfigRequest{" +
                "graphAddr='" + graphAddr + '\'' +
                ", user='" + user + '\'' +
                ", passwd='" + passwd + '\'' +
                ", schema='" + schema + '\'' +
                ", graphName='" + graphName + '\'' +
                ", ddl=" + ddl +
                ", connectTimeoutMs=" + connectTimeoutMs +
                ", requestTimeoutMs=" + requestTimeoutMs +
                ", retryTimes=" + retryTimes +
                ", retryIntervalMs=" + retryIntervalMs +
                ", enableDataCheck=" + enableDataCheck +
                ", timeZone='" + timeZone + '\'' +
                ", dateFormat='" + dateFormat + '\'' +
                ", localDatetimeFormat='" + localDatetimeFormat + '\'' +
                ", zonedDatetimeFormat='" + zonedDatetimeFormat + '\'' +
                ", localTimeFormat='" + localTimeFormat + '\'' +
                ", zonedTimeFormat='" + zonedTimeFormat + '\'' +
                '}';
    }
}
