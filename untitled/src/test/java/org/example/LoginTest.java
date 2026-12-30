package org.example;

import io.qameta.allure.Description;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class LoginTest {
    public static int courierId;

    static List<Courier> couriers = new ArrayList<>();
    static {
        couriers.add(new Courier("LoginTest", "123456", "Ivan"));
        couriers.add(new Courier("LoginTest", "WrongPassword"));
        couriers.add(new Courier(null, "123456"));
        couriers.add(new Courier("LoginTest", null));
        couriers.add(new Courier("NotCreatedUser", "123456"));
    }

    @BeforeAll
    public static void createCourier() {

        RestAssured.baseURI = "https://qa-scooter.education-services.ru/";

        given()
                .header("Content-type", "application/json")
                .body(couriers.get(0))
                .post("/api/v1/courier")
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        courierId = given()
                .header("Content-Type", "application/json")
                .body(couriers.get(0))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .extract()
                .path("id");
    }

    @Test
    @Description("Успешная авторизация курьера")
    public void successLogin() {

        given()
                .header("Content-Type", "application/json")
                .body(couriers.get(0))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @Description("Ошибка при авторизации с неправильным паролем")
    public void loginWithWrongPassword() {

        given()
                .header("Content-Type", "application/json")
                .body(couriers.get(1))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Ошибка при авторизации без логина")
    public void loginWithoutLogin() {

        given()
                .header("Content-Type", "application/json")
                .body(couriers.get(2))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Ошибка при авторизации без пароля")
    public void loginWithoutPassword() {

        given()
                .header("Content-Type", "application/json")
                .body(couriers.get(3))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Ошибка при авторизации под несуществующим пользователем")
    public void loginWithNonExistentUser() {

        given()
                .header("Content-Type", "application/json")
                .body(couriers.get(4))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @AfterAll
    public static void deleteCourier() {
        given()
                .delete("/api/v1/courier/{courierId}", courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }
}
