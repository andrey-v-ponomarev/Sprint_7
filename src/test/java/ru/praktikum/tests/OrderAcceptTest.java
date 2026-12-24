package ru.praktikum.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.praktikum.client.CourierClient;
import ru.praktikum.client.OrderClient;
import ru.praktikum.model.Courier;
import ru.praktikum.model.CourierId;
import ru.praktikum.model.Order;

import java.util.Collections;
import java.util.Random;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

@DisplayName("Принятие заказа")
public class OrderAcceptTest {
    private CourierClient courierClient;
    private OrderClient orderClient;
    private Courier courier;
    private int courierId;
    private int orderId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        orderClient = new OrderClient();

        String login = "accept_" + new Random().nextInt(1_000_000);
        String password = "pass_" + new Random().nextInt(1_000_000);
        courier = new Courier(login, password, "Алексей");
        courierClient.create(courier);
        courierId = courierClient.login(courier).as(CourierId.class).getId();

        Order order = new Order("Марк", "Томас", "Ордынка, 34", "4",
                "+7 900 000-00-00", 4, "2024-06-06", "Без звонка", Collections.emptyList());
        int track = orderClient.create(order).path("track");
        orderId = orderClient.getOrderByTrack(track).path("order.id");
    }

    @AfterEach
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешное принятие заказа возвращает ok: true")
    public void acceptOrderReturnsOk() {
        Response response = orderClient.acceptOrder(orderId, courierId);
        assertThat("Код ответа", response.statusCode(), is(SC_OK));
        assertThat("Тело ответа", response.path("ok"), is(true));
    }

    @Test
    @DisplayName("Ошибка без id курьера")
    public void acceptWithoutCourierIdReturnsError() {
        Response response = orderClient.acceptOrder(orderId, null);
        assertThat("Код ответа", response.statusCode(), is(SC_BAD_REQUEST));
        assertThat("Текст ошибки", response.path("message"), is("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Ошибка с неверным id курьера")
    public void acceptWithWrongCourierIdReturnsError() {
        Response response = orderClient.acceptOrder(orderId, 999_999_999);
        assertThat("Код ответа", response.statusCode(), is(SC_NOT_FOUND));
        assertThat("Текст ошибки", response.path("message"), is("Курьера с таким id не существует"));
    }

    @Test
    @DisplayName("Ошибка без номера заказа")
    public void acceptWithoutOrderIdReturnsError() {
        Response response = orderClient.acceptOrderWithoutId(courierId);
        assertThat("Сервер не должен принять заказ без номера", response.statusCode(), is(SC_NOT_FOUND));
    }

    @Test
    @DisplayName("Ошибка с неверным номером заказа")
    public void acceptWithWrongOrderIdReturnsError() {
        Response response = orderClient.acceptOrder(999_999_999, courierId);
        assertThat("Код ответа", response.statusCode(), is(SC_NOT_FOUND));
        assertThat("Текст ошибки", response.path("message"), is("Заказа с таким id не существует"));
    }
}
