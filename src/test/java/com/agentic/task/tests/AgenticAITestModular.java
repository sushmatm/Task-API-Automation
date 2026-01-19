package com.agentic.task.tests;

import org.testng.annotations.Test;

import io.restassured.response.Response;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.parser.OpenAPIV3Parser;

public class AgenticAITestModular {
    private static final String Base_URL = "http://localhost:8080";
    private Long createdTaskId = null;
    private OpenAPI openAPI;
    private Paths paths;

    @Test
    public void agentAITestgenerator() {
        loadOpenAPI();
        executePostTests();
        executePutTests();
        executeGetTests();
        executeDeleteTests();
    }

    private void loadOpenAPI() {
        openAPI = new OpenAPIV3Parser().read(Base_URL + "/v3/api-docs");
        if (openAPI == null) throw new RuntimeException("Failed to load OpenAPI spec");
        paths = openAPI.getPaths();
    }

    private void executePostTests() {
        // Happy + negative + field validations
    }

    private void executePutTests() {
        // Use createdTaskId, negative + field validations
    }

    private void executeGetTests() {
        // Loop all GET endpoints
    }

    private void executeDeleteTests() {
        // Loop all DELETE endpoints
    }

    // Helper methods: generatePayloadFromSchema(), resolveSchema(), logResult()
    public Schema resolveSchema(Schema schema, OpenAPI openAPI) {
        // Implementation here
        return null;
    }
    public void generatePayloadFromSchema() {
        // Implementation here
    }

    public void logResult(String method, String endpoint, Response response) {
        System.out.println(method + " " + endpoint + " => Status: " + response.getStatusCode());
        if(response.getBody()!=null){
            System.out.println(response.getBody().asPrettyString());
        }
        if(response.getStatusCode() >= 400){
            System.out.println("❌ Error Response");
             System.out.println("Response    : " + response.getBody().asString());
        } else {
            System.out.println("✅ Success Response");
        }
        if(response.getStatusCode() == 201 && response.jsonPath().get("id") != null){
            createdTaskId = response.jsonPath().getLong("id");
            System.out.println("✅ Created Resource ID: " + createdTaskId);
             System.out.println("Response    : " + response.getBody().asString());
        }
        if(response.getStatusCode() == 404){
            System.out.println("⚠️ Resource Not Found");
        }
        if(response.getStatusCode() >=200 && response.getStatusCode() <300){
            System.out.println("successful response received.");
        }else{
            System.out.println("unsuccessful response received.");
             System.out.println("Response    : " + response.getBody().asString());
        }
    }
}

