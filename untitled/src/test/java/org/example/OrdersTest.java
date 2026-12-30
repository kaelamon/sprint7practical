package org.example;

import io.qameta.allure.Description;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class OrdersTest {
    public static List<Integer> orderTracks = new ArrayList<>();

    static Stream<Arguments> orderColors() {
        return Stream.of(
                Arguments.of(List.of("BLACK")),
                Arguments.of(List.of("GREY")),
                Arguments.of(List.of("BLACK", "GREY")),
                Arguments.of((Object) null)
        );
    }

    @BeforeAll
    public static void setUp() {

        RestAssured.baseURI = "https://qa-scooter.education-services.ru/";

    }

    @ParameterizedTest
    @MethodSource("orderColors")
    @Description("Создание заказа")
    public void successCreateOrder(List<String> color) {

        Order order = new Order(
                "Naruto",
                "Uchiha",
                "Konoha, 142 apt.",
                4,
                "+7 800 355 35 35",
                5,
                "2020-06-06",
                "Saske, come back to Konoha",
                color
        );

        Integer track = given()
                .header("Content-Type", "application/json")
                .body(order)
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .extract()
                .path("track");

        orderTracks.add(track);
    }

    @AfterAll
    public static void deleteOrder() {

        for (Integer track : orderTracks) {
            given()
                    .queryParam("track", track)
                    .put("/api/v1/orders/cancel")
                    .then()
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }
}
