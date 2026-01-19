package com.agentic.task.tests;

import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import io.restassured.RestAssured;
import static io.restassured.RestAssured.*;

public class CreateTaskTest {

    @BeforeTest
    public void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    @Test
    public void createTask_shouldReturn201() {
        String requestBody = "{ \"title\": \"New Task\", \"completed\": true }";

        given()
            .header("Content-Type", "application/json")
            .body(requestBody)
        .when()
            .post("/tasks")
        .then()
            .statusCode(201);
          //  .body("title", equalTo("New Task"));
    }

    
    @Test
    public void createTask_shouldReturn400() {
        String requestBody = "{ \"completed\": true }";

        given()
            .header("Content-Type", "application/json")
            .body(requestBody)
        .when()
            .post("/tasks")
        .then()
            .statusCode(400);
           // .body("title", equalTo("New Task"));
    }
}

//mvn spring-boot:run