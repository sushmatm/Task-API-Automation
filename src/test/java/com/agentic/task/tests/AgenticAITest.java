package com.agentic.task.tests;

import java.util.Map;

import org.checkerframework.checker.units.qual.t;
import org.junit.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.parser.OpenAPIV3Parser;

public class AgenticAITest {
    private static final String Base_URL = "http://localhost:8080";

    @Test
    public void agentAITestgenerator() {
        System.out.println("Agentic AI started executing tests on " + Base_URL);

        OpenAPI openAPI = new OpenAPIV3Parser().read(Base_URL + "/v3/api-docs");
        if (openAPI == null) {
            System.out.println("❌ Failed to load OpenAPI spec");
            return;
        }

        Long createdTaskId = null;
        Paths paths = openAPI.getPaths();

        // Phase 1: Execute POST requests to create resources
        System.out.println("\n📝 PHASE 1: POST (Create Resources)");
        for (Map.Entry<String, PathItem> entry : paths.entrySet()) {
            String key = entry.getKey();
            PathItem pathItem = entry.getValue();

            if (pathItem.getPost() != null) {
                try {
                    Schema schema = pathItem.getPost().getRequestBody().getContent().get("application/json")
                            .getSchema();
                    Schema resolvedSchema = resolveSchema(schema, openAPI);

                    if (resolvedSchema != null && resolvedSchema.getProperties() != null) {
                        String payLoad = generatePayloadFromSchema(resolvedSchema.getProperties());
                        Response response = RestAssured.given().contentType("application/json").body(payLoad)
                                .post(Base_URL + key);
                        logResult("POST", key, response);
                        System.out.println(response.getBody().asPrettyString());

                        if (response.getStatusCode() == 201) {
                            createdTaskId = response.jsonPath().getLong("id");
                            System.out.println("✅ Created Task ID: " + createdTaskId);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("⚠️ Could not process POST request for " + key + ": " + e.getMessage());
                }
            }
        }

        // Phase 2: Execute PUT requests using created resource ID
        if (createdTaskId != null) {
            System.out.println("\n✏️ PHASE 2: PUT (Update Resources)");
            for (Map.Entry<String, PathItem> entry : paths.entrySet()) {
                String key = entry.getKey();
                PathItem pathItem = entry.getValue();

                if (pathItem.getPut() != null) {
                    try {
                        Schema schema = pathItem.getPut().getRequestBody().getContent().get("application/json")
                                .getSchema();
                        Schema resolvedSchema = resolveSchema(schema, openAPI);

                        if (resolvedSchema != null && resolvedSchema.getProperties() != null) {
                            String payLoad = generatePayloadFromSchema(resolvedSchema.getProperties());
                            Response response = RestAssured.given().contentType("application/json").body(payLoad)
                                    .put(Base_URL + "/tasks/" + createdTaskId);

                            logResult("PUT", "/tasks/" + createdTaskId, response);
                            System.out.println(response.getBody().asPrettyString());
                        }
                    } catch (Exception e) {
                        System.out.println(
                                "⚠️ Could not process PUT request for /tasks/" + createdTaskId + ": " + e.getMessage());
                    }
                }
            }
        } else {
            System.out.println("\n⚠️ PHASE 2: Skipping PUT - no resource ID created");
        }

        // Phase 3: Execute GET requests
        System.out.println("\n📖 PHASE 3: GET (Read Resources)");
        for (Map.Entry<String, PathItem> entry : paths.entrySet()) {
            String key = entry.getKey();
            PathItem pathItem = entry.getValue();

            if (pathItem.getGet() != null) {
                Response response = RestAssured.get(Base_URL + key);
                logResult("GET", key, response);
            }
        }
        // Phase 4: Execute Delete requests
        if (createdTaskId != null) {
            System.out.println("\n🗑️ PHASE 4: DELETE (Remove Resources)");
            for (Map.Entry<String, PathItem> entry : paths.entrySet()) {
                String key = entry.getKey();
                PathItem pathItem = entry.getValue();

                if (pathItem.getDelete() != null) {
                    try {
                        Response response = RestAssured.delete(Base_URL + "/tasks/" + createdTaskId);
                        logResult("DELETE", "/tasks/" + createdTaskId, response);
                        System.out.println(response.getBody().asPrettyString());
                    } catch (Exception e) {
                        System.out.println("⚠️ Could not process DELETE request for /tasks/" + createdTaskId + ": "
                                + e.getMessage());
                    }
                }
            }
        } else {
            System.out.println("\n⚠️ PHASE 4: Skipping DELETE - no resource ID created");
        }
    }

    // 3️⃣ Dynamic payload generator (core intelligence)
    private String generatePayloadFromSchema(
            Map<String, Schema> properties) {

        if (properties == null || properties.isEmpty()) {
            return "{}";
        }
        StringBuilder json = new StringBuilder("{");

        for (Map.Entry<String, Schema> entry : properties.entrySet()) {

            String field = entry.getKey();
            String type = entry.getValue().getType();

            json.append("\"").append(field).append("\":");

            if ("string".equals(type)) {
                json.append("\"AI_").append(field)
                        .append("_").append(System.currentTimeMillis()).append("\"");
            } else if ("boolean".equals(type)) {
                json.append(false);
            } else if ("integer".equals(type)) {
                json.append(1);
            }

            json.append(",");
        }

        json.deleteCharAt(json.length() - 1);
        json.append("}");

        return json.toString();
    }

    private static Schema resolveSchema(Schema schema, OpenAPI openAPI) {

        // Case 1: Inline schema
        if (schema.getProperties() != null) {
            return schema;
        }

        // Case 2: $ref schema
        if (schema.get$ref() != null) {

            String ref = schema.get$ref(); // #/components/schemas/TaskRequest
            String schemaName = ref.substring(ref.lastIndexOf("/") + 1);

            return openAPI
                    .getComponents()
                    .getSchemas()
                    .get(schemaName);
        }

        return null;
    }

    // 4️⃣ Unified validation & logging
    private void logResult(String method, String path, Response response) {

        System.out.println("--------------------------------");
        System.out.println("[AGENT] " + method + " " + path);
        System.out.println("Status Code : " + response.getStatusCode());

        if (response.getStatusCode() >= 200 &&
                response.getStatusCode() < 300) {
            System.out.println("Result      : ✅ SUCCESS");
        } else {
            System.out.println("Result      : ❌ FAILURE");
            System.out.println("Response    : " + response.getBody().asString());
        }
    }
}
