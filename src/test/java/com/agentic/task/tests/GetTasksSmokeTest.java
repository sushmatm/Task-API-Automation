package com.agentic.task.tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class GetTasksSmokeTest {

	@BeforeClass
	public void setup() {
		RestAssured.baseURI = "http://localhost:8080";
	}

	@Test
	public void getTasks_shouldReturn200_andNonEmptyBody() {
		Response resp = RestAssured
				.given()
				.when()
				.get("/tasks")
				.then()
				.statusCode(200)
				.extract()
				.response();

		String body = resp.getBody().asString();
		Assert.assertFalse(body == null || body.trim().isEmpty(), "Response body should not be empty");
	}

}
