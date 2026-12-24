package ru.praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import ru.praktikum.constants.Urls;
import ru.praktikum.model.Order;

public class OrderClient {

    @Step("Создание заказа")
    public Response create(Order order) {
        return BaseClient.spec().body(order).when().post(Urls.ORDERS);
    }

    @Step("Получение списка заказов")
    public Response getOrdersList() {
        return BaseClient.spec().when().get(Urls.ORDERS);
    }

    @Step("Принятие заказа {orderId} курьером {courierId}")
    public Response acceptOrder(Integer orderId, Integer courierId) {
        RequestSpecification spec = BaseClient.spec();
        if (courierId != null) {
            spec.queryParam("courierId", courierId);
        }
        return spec.when().put(Urls.ORDER_ACCEPT + "/" + orderId);
    }

    @Step("Принятие заказа без номера заказа")
    public Response acceptOrderWithoutId(Integer courierId) {
        RequestSpecification spec = BaseClient.spec();
        if (courierId != null) {
            spec.queryParam("courierId", courierId);
        }
        return spec.when().put(Urls.ORDER_ACCEPT);
    }

    @Step("Получение заказа по трек-номеру {track}")
    public Response getOrderByTrack(Integer track) {
        RequestSpecification spec = BaseClient.spec();
        if (track != null) {
            spec.queryParam("t", track);
        }
        return spec.when().get(Urls.ORDER_TRACK);
    }
}
