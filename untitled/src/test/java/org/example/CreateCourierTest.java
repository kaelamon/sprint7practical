package org.example.test;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.equalTo;

public class CreateCourierTest {

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru/";
    }

    @Test
    public void createNewCourier() {
        given()
                .header("Content-type", "application/json")
                .and()
                .body("{\"login\":\"test123\", \"password\":\"123456\", \"firstName\":\"Ivan\"}")
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }
}
