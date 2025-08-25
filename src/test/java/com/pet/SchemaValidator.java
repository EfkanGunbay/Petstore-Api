package com.pet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

public class SchemaValidator {
    private static final ObjectMapper M = new ObjectMapper();
    private static final JsonSchemaFactory F = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);

    public static void validate(String schemaJson, String body) {
        try {
            JsonSchema schema = F.getSchema(schemaJson);
            JsonNode node = M.readTree(body);
            Set<ValidationMessage> errors = schema.validate(node);
            if (!errors.isEmpty()) {
                StringBuilder sb = new StringBuilder("Schema validation errors:\n");
                for (ValidationMessage e : errors) {
                    sb.append(" - ").append(e.getMessage()).append("\n");
                }
                throw new AssertionError(sb.toString());
            }
        } catch (AssertionError ae) {
            throw ae;
        } catch (Exception e) {
            throw new RuntimeException("Schema validation failed: " + e.getMessage(), e);
        }
    }
}
