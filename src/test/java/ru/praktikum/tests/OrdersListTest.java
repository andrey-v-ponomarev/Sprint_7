package ru.praktikum.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.praktikum.client.OrderClient;

import java.util.List;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

@DisplayName("Список заказов")
public class OrdersListTest {

    @Test
    @DisplayName("В тело ответа возвращается список заказов")
    public void ordersListIsReturned() {
        OrderClient orderClient = new OrderClient();
        Response response = orderClient.getOrdersList();
        assertThat("Код ответа", response.statusCode(), is(SC_OK));
        List<Object> orders = response.path("orders");
        assertThat("Поле orders присутствует и является списком", orders, notNullValue());
    }
}
