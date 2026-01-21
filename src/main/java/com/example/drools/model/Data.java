package com.example.drools.model;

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
    
    
    // public void set(String xpath,  Integer value) {
    //     try {
    //         log.debug("set called for xpath " + xpath + " with value " + value);
    //         ((ObjectNode) data).put(xpath, value);
    //     } catch (Exception e) {
    //         log.error("Can not set xpath " + xpath + " with value " + value + " as parent is null", e);
    //     }
    // }

        // public void set(String xpath, int value) {
        //     try {
        //         ((ObjectNode) data).put(xpath, value);
        //     } catch (Exception e) {
        //         log.error("Cannot set int value for xpath " + xpath, e);
        //     }
        // }

    public void setInt(String xpath, int value) {
        String field = xpath.startsWith("/") ? xpath.substring(1) : xpath;
        ((ObjectNode) data).put(field, value);
    }
    public void setString(String xpath, String value) {
        String field = xpath.startsWith("/") ? xpath.substring(1) : xpath;
        ((ObjectNode) data).put(field, value);
    }

    public void setDouble(String xpath, Double value) {
        String field = xpath.startsWith("/") ? xpath.substring(1) : xpath;
        ((ObjectNode) data).put(field, value);
    }

    public void setLong(String xpath, long value) {
        String field = xpath.startsWith("/") ? xpath.substring(1) : xpath;
        ((ObjectNode) data).put(field, value);
    }

    


     

        public void set(String xpath, long value) {
            try {
                ((ObjectNode) data).put(xpath, value);
            } catch (Exception e) {
                log.error("Cannot set long value for xpath " + xpath, e);
            }
        }

    
    public void remove(String xpath) {
        log.debug("remove called for xpath " + xpath);
        ((ObjectNode) data).remove(xpath);
    }
}