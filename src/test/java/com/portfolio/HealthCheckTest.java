package com.portfolio;

import static io.restassured.RestAssured.given;

import org.testng.annotations.Test;

import io.qameta.allure.Description;
import utils.ApiConfig;

public class HealthCheckTest {
    @Test
    @Description("Verify that the health-check endpoint responds with HTTP 201.")
    public void shouldConfirmApplicationIsRunning() {
        given()
                .baseUri(ApiConfig.BASE_URI)
                .when()
                .get("/ping")
                .then()
                .statusCode(201);
    }
}
