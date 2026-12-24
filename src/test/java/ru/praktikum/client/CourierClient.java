package ru.praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.praktikum.constants.Urls;
import ru.praktikum.model.Courier;

public class CourierClient {

    @Step("Создание курьера")
    public Response create(Courier courier) {
        return BaseClient.spec().body(courier).when().post(Urls.COURIER);
    }

    @Step("Авторизация курьера")
    public Response login(Courier courier) {
        return BaseClient.spec().body(courier).when().post(Urls.COURIER_LOGIN);
    }

    @Step("Удаление курьера с id = {id}")
    public Response delete(int id) {
        return BaseClient.spec().when().delete(Urls.COURIER + "/" + id);
    }

    @Step("Удаление курьера без id")
    public Response deleteWithoutId() {
        return BaseClient.spec().when().delete(Urls.COURIER);
    }
}
