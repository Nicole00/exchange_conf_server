/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import java.util.ArrayList;
import java.util.List;

public class EdgeConfig {
    private String       edgeType;
    private String       srcNodeType;
    private String       dstNodeType;
    private List<String> srcNodePks   = new ArrayList<>();
    private List<String> sourceSrcPks = new ArrayList<>();
    private List<String> dstNodePks   = new ArrayList<>();

    private List<String> sourceDstPks = new ArrayList<>();

    private List<String> edgeProps = new ArrayList<>();

    private List<String> sourceProps = new ArrayList<>();

    private int       batchSize         = 2000;
    private WriteMode mode              = WriteMode.INSERTREPLACE;
    private boolean   ignoreHangingEdge = false;

    public String getEdgeType() {
        return edgeType;
    }

    public void setEdgeType(String edgeType) {
        this.edgeType = edgeType;
    }

    public String getSrcNodeType() {
        return srcNodeType;
    }

    public void setSrcNodeType(String srcNodeType) {
        this.srcNodeType = srcNodeType;
    }

    public String getDstNodeType() {
        return dstNodeType;
    }

    public void setDstNodeType(String dstNodeType) {
        this.dstNodeType = dstNodeType;
    }

    public List<String> getSrcNodePks() {
        return srcNodePks;
    }

    public String getSrcNodePksString() {
        return "[" + String.join(", ", srcNodePks) + "]";
    }

    public void setSrcNodePks(List<String> srcNodePks) {
        this.srcNodePks = srcNodePks;
    }

    public List<String> getSourceSrcPks() {
        return sourceSrcPks;
    }

    public String getSourceSrcPksString() {
        return "[" + String.join(", ", sourceSrcPks) + "]";
    }

    public void setSourceSrcPks(List<String> sourceSrcPks) {
        this.sourceSrcPks = sourceSrcPks;
    }


    public List<String> getDstNodePks() {
        return dstNodePks;
    }

    public String getDstNodePksString() {
        return "[" + String.join(", ", dstNodePks) + "]";
    }


    public void setDstNodePks(List<String> dstNodePks) {
        this.dstNodePks = dstNodePks;
    }

    public List<String> getSourceDstPks() {
        return sourceDstPks;
    }

    public String getSourceDstPksString() {
        return "[" + String.join(", ", sourceDstPks) + "]";
    }

    public void setSourceDstPks(List<String> sourceDstPks) {
        this.sourceDstPks = sourceDstPks;
    }

    public List<String> getEdgeProps() {
        return edgeProps;
    }

    public String getEdgePropsString() {
        return "[" + String.join(", ", edgeProps) + "]";
    }

    public void setEdgeProps(List<String> edgeProps) {
        this.edgeProps = edgeProps;
    }


    public List<String> getSourceProps() {
        return sourceProps;
    }

    public String getSourcePropsString() {
        return "[" + String.join(", ", sourceProps) + "]";
    }

    public void setSourceProps(List<String> sourceProps) {
        this.sourceProps = sourceProps;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public WriteMode getMode() {
        return mode;
    }

    public void setMode(WriteMode mode) {
        this.mode = mode;
    }

    public boolean isIgnoreHangingEdge() {
        return ignoreHangingEdge;
    }

    public void setIgnoreHangingEdge(boolean ignoreHangingEdge) {
        this.ignoreHangingEdge = ignoreHangingEdge;
    }

    @Override
    public String toString() {
        return "EdgeConfig{" +
                "edgeType='" + edgeType + '\'' +
                ", srcNodeType='" + srcNodeType + '\'' +
                ", dstNodeType='" + dstNodeType + '\'' +
                ", srcNodePks=" + srcNodePks +
                ", sourceSrcPks=" + sourceSrcPks +
                ", dstNodePks=" + dstNodePks +
                ", sourceDstPks=" + sourceDstPks +
                ", edgeProps=" + edgeProps +
                ", sourceProps=" + sourceProps +
                ", batchSize=" + batchSize +
                ", mode=" + mode +
                ", ignoreHangingEdge=" + ignoreHangingEdge +
                '}';
    }
}
