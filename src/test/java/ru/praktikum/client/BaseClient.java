package ru.praktikum.client;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import ru.praktikum.constants.Urls;

public class BaseClient {
    public static RequestSpecification spec() {
        return RestAssured.given()
                .header("Content-type", "application/json")
                .baseUri(Urls.BASE_URL);
    }
}
