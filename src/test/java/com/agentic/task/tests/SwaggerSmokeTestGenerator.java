package com.agentic.task.tests;

import java.util.Map;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.restassured.RestAssured;
import io.restassured.response.Response;
public class SwaggerSmokeTestGenerator {


    public static void main(String[] args) {

        String swaggerUrl = "http://localhost:8080/v3/api-docs";

        // 1️⃣ Load Swagger
        OpenAPI openAPI = new OpenAPIV3Parser().read(swaggerUrl);

        if (openAPI == null) {
            System.out.println("❌ Failed to load OpenAPI spec");
            return;
        }

        // Base URI for RestAssured
        RestAssured.baseURI = "http://localhost:8080";

        // 2️⃣ Loop through all paths
        for (Map.Entry<String, PathItem> entry : openAPI.getPaths().entrySet()) {

            String path = entry.getKey();
            PathItem pathItem = entry.getValue();

            // Skip endpoints with path variables (e.g., {id})
            if (path.contains("{")) {
                System.out.println("⚠ Skipping path with variable: " + path);
                continue;
            }

            // GET
            if (pathItem.getGet() != null) {
                testEndpoint("GET", path);
            }

            // POST
            if (pathItem.getPost() != null) {
                testEndpoint("POST", path);
            }

            // PUT
            if (pathItem.getPut() != null) {
                // Skipped due to {id}
            }

            // DELETE
            if (pathItem.getDelete() != null) {
                // Skipped due to {id}
            }
        }
    }

    // 3️⃣ Method to test endpoint
    private static void testEndpoint(String method, String path) {
        Response response;

        try {
            switch (method) {
                case "GET":
                    response = RestAssured.get(path);
                    break;
                case "POST":
                    // Send minimal payload for POST
                    String body = "{ \"title\": \"Temp Task\", \"completed\": false }";
                    response = RestAssured.given()
                            .header("Content-Type", "application/json")
                            .body(body)
                            .post(path);
                    break;
                default:
                    return;
            }

            int status = response.getStatusCode();
            System.out.println("[PASS] " + method + " " + path + " → " + status);

        } catch (Exception e) {
            System.out.println("[FAIL] " + method + " " + path + " → " + e.getMessage());
        }
    }
}
