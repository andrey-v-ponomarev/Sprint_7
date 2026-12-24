package ru.praktikum.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.praktikum.client.OrderClient;
import ru.praktikum.model.Order;

import java.util.Collections;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

@DisplayName("Получение заказа по номеру")
public class OrderGetByTrackTest {
    private final OrderClient orderClient = new OrderClient();

    @Test
    @DisplayName("По существующему треку возвращается объект с заказом")
    public void getOrderByTrackReturnsOrder() {
        Order order = new Order("Марк", "Томас", "Ордынка, 34", "4",
                "+7 900 000-00-00", 4, "2024-06-06", "Без звонка", Collections.emptyList());
        int track = orderClient.create(order).path("track");

        Response response = orderClient.getOrderByTrack(track);
        assertThat("Код ответа", response.statusCode(), is(SC_OK));
        assertThat("В ответе есть трек заказа", (Integer) response.path("order.track"), is(track));
    }

    @Test
    @DisplayName("Запрос без номера заказа возвращает ошибку")
    public void getOrderByTrackWithoutTrackReturnsError() {
        Response response = orderClient.getOrderByTrack(null);
        assertThat("Код ответа", response.statusCode(), is(SC_BAD_REQUEST));
        assertThat("Текст ошибки", response.path("message"), is("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Запрос с несуществующим заказом возвращает ошибку")
    public void getNonExistentOrderReturnsError() {
        Response response = orderClient.getOrderByTrack(999_999_999);
        assertThat("Код ответа", response.statusCode(), is(SC_NOT_FOUND));
        assertThat("Текст ошибки", response.path("message"), is("Заказ не найден"));
    }
}
