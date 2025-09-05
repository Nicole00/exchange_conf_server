/* Copyright (c) 2025 vesoft inc. All rights reserved.
 *
 * This source code is licensed under Apache 2.0 License.
 */

package com.vesoft.utils;

import com.fasterxml.jackson.databind.JsonNode;

public class JsonNodeParser {

    public static String getJsonValue(JsonNode jsonNode, String fieldName){
        JsonNode value = jsonNode.findValue(fieldName);
        return value.textValue();
    }
}
