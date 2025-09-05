/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

public enum WriteMode {
    INSERT("INSERT"),
    INSERTIGNORE("INSERT IGNORE"),
    INSERTREPLACE("INSERT REPLACE"),
    INSERTUPDATE("INSERT UPDATE"),
    DELETE("DELETE"),
    UPDATE("UPDATE");

    private String mode;

    WriteMode(String mode) {
        this.mode = mode;
    }

    public String getMode() {
        return mode;
    }

    public static WriteMode withMode(String mode) {
        for (WriteMode writeMode : WriteMode.values()) {
            if (mode.equals(writeMode.mode)) {
                return writeMode;
            }
        }
        throw new IllegalArgumentException("do not support mode:" + mode);
    }
}
