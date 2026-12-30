package org.example;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;
import io.qameta.allure.Description;

import java.util.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.equalTo;

public class CreateCourierTest {
    private static final List<Integer> courierIds = new ArrayList<>();
    List<Courier> couriers = new ArrayList<>();
    {
        couriers.add(new Courier("test123", "123456", "Ivan"));
        couriers.add(new Courier("anotherTest123", "123456", "Ivan"));
        couriers.add(new Courier(null, "123456", "Ivan"));
        couriers.add(new Courier("test1234", null, "Ivan"));
    }

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru/";
    }

    @Test
    @Description("Создание нового курьера")
    public void createNewCourier() {

        given()
                .header("Content-type", "application/json")
                .body(couriers.get(0))
                .post("/api/v1/courier")
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        int courierId = given()
                .header("Content-Type", "application/json")
                .body(couriers.get(0))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .extract()
                .path("id");

        courierIds.add(courierId);
    }

    @Test
    @Description("Создание дубликата курьера")
    public void createNewCourierDuplicate() {

        given()
                .header("Content-type", "application/json")
                .body(couriers.get(1))
                .post("/api/v1/courier");
        given()
                .header("Content-type", "application/json")
                .body(couriers.get(1))
                .post("/api/v1/courier")
                .then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        int courierId = given()
                .header("Content-Type", "application/json")
                .body(couriers.get(1))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .extract()
                .path("id");

        courierIds.add(courierId);
    }

    @Test
    @Description("Создание нового курьера без параметра Login")
    public void createNewCourierWithoutLogin() {

        given()
                .header("Content-type", "application/json")
                .body(couriers.get(2))
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Создание нового курьера без параметра Password")
    public void createNewCourierWithoutPassword() {

        given()
                .header("Content-type", "application/json")
                .body(couriers.get(3))
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @AfterAll
    public static void deleteCouriers() {
        for (int courierId : courierIds) {

            given()
                    .delete("/api/v1/courier/{courierId}", courierId)
                    .then()
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }
}
