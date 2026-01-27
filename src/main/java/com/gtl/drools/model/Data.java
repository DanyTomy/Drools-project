package com.gtl.drools.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import java.util.Map;
import java.util.HashMap;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class Data {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private String agendaGroup;
    private Map<String, Object> data;
    
    public String get(String xpath) {
        try {
            if (data == null || xpath == null) {
                return null;
            }
            JsonNode jsonNode = objectMapper.valueToTree(data);
            JsonNode result = jsonNode.at(xpath);
            return result.asText();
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
        setValue(xpath, value);
    }

    public void setInt(String xpath, int value) {
        setValue(xpath, value);
    }

    public void setLong(String xpath, long value) {
        setValue(xpath, value);
    }

    public void setDouble(String xpath, double value) {
        setValue(xpath, value);
    }

    public void setBoolean(String xpath, boolean value) {
        setValue(xpath, value);
    }

    
    public void remove(String xpath) {
        log.debug("remove called for xpath " + xpath);
        if (xpath != null && xpath.startsWith("/")) {
            String key = xpath.substring(1);
            if (data != null) {
                data.remove(key);
            }
        }
    }

    public void setValue(String xpath, Object value) {
        if (data == null) {
            data = new HashMap<>();
        }
        
        if (xpath == null || !xpath.startsWith("/")) {
            throw new IllegalArgumentException("Invalid xpath");
        }

        String[] keys = xpath.substring(1).split("/");
        Map<String, Object> current = data;

        for (int i = 0; i < keys.length - 1; i++) {
            String key = keys[i];
            Object next = current.get(key);
            
            if (!(next instanceof Map)) {
                next = new HashMap<String, Object>();
                current.put(key, next);
            }
            
            current = (Map<String, Object>) next;
        }

        current.put(keys[keys.length - 1], value);
    }
    }
