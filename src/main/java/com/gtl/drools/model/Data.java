package com.gtl.drools.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class Data {
    private String agendaGroup;
    private JsonNode data;
    
    public String get(String xpath) {
        try {
            if (data == null || xpath == null) {
                return null;
            }
            JsonNode jsonNode = data.at(xpath);
            return jsonNode.asText();
        } catch (Exception e) {
            log.error("Can not get xpath " + xpath, e);
        }
        return null;
    }
    
    public Integer getInt(String xpath) {
        return Integer.valueOf(get(xpath));
    }
    
    public Long getLong(String xpath) {
        return Long.valueOf(get(xpath));
    }
    
    public Double getDouble(String xpath) {
        return Double.valueOf(get(xpath));
    }
    
    public Boolean getBoolean(String xpath) {
        return Boolean.valueOf(get(xpath));
    }
    
    public void setString(String xpath, String value) {
        setValue(xpath, TextNode.valueOf(value));
    }

    public void setInt(String xpath, int value) {
        setValue(xpath, IntNode.valueOf(value));
    }

    public void setLong(String xpath, long value) {
        setValue(xpath, LongNode.valueOf(value));
    }

    public void setDouble(String xpath, double value) {
        setValue(xpath, DoubleNode.valueOf(value));
    }

    public void setBoolean(String xpath, boolean value) {
        setValue(xpath, BooleanNode.valueOf(value));
    }

    
    public void remove(String xpath) {
        log.debug("remove called for xpath " + xpath);
        ((ObjectNode) data).remove(xpath);
    }

    public void setValue(String xpath, JsonNode value) {
    if (data == null || xpath == null || !xpath.startsWith("/")) {
        throw new IllegalArgumentException("Invalid xpath");
    }

    String[] keys = xpath.substring(1).split("/");
    ObjectNode current = (ObjectNode) data;

    for (int i = 0; i < keys.length - 1; i++) {
        String key = keys[i];

        JsonNode next = current.get(key);
        if (next == null || !next.isObject()) {
            next = current.putObject(key);
        }

        current = (ObjectNode) next;
    }

    current.set(keys[keys.length - 1], value);
    }
}