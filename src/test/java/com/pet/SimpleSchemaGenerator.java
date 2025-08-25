package com.pet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class SimpleSchemaGenerator {
    private static final ObjectMapper M = new ObjectMapper();

    public static ObjectNode generate(JsonNode instance) {
        ObjectNode schema = M.createObjectNode();
        schema.put("$schema", "http://json-schema.org/draft-07/schema#");
        buildSchema(instance, schema);
        return schema;
    }

    private static void buildSchema(JsonNode node, ObjectNode schema) {
        if (node == null || node.isNull()) {
            schema.put("type", "null");
        } else if (node.isObject()) {
            schema.put("type", "object");
            ObjectNode props = schema.putObject("properties");
            ArrayNode required = schema.putArray("required");
            node.fieldNames().forEachRemaining(name -> {
                required.add(name);
                ObjectNode child = props.putObject(name);
                buildSchema(node.get(name), child);
            });
        } else if (node.isArray()) {
            schema.put("type", "array");
            ArrayNode arr = (ArrayNode) node;
            if (arr.size() > 0) {
                ObjectNode items = schema.putObject("items");
                buildSchema(arr.get(0), items);
            } else {
                schema.putObject("items");
            }
        } else if (node.isNumber()) {
            if (node.isIntegralNumber()) schema.put("type", "integer");
            else schema.put("type", "number");
        } else if (node.isBoolean()) {
            schema.put("type", "boolean");
        } else {
            schema.put("type", "string");
        }
    }
}
