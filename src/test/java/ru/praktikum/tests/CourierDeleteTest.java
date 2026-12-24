package ru.praktikum.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.praktikum.client.CourierClient;
import ru.praktikum.model.Courier;
import ru.praktikum.model.CourierId;

import java.util.Random;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

@DisplayName("Удаление курьера")
public class CourierDeleteTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        String login = "del_" + new Random().nextInt(1_000_000);
        String password = "pass_" + new Random().nextInt(1_000_000);
        courier = new Courier(login, password, "Сергей");
        courierClient.create(courier);
        courierId = courierClient.login(courier).as(CourierId.class).getId();
    }

    @AfterEach
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешное удаление возвращает ok: true")
    public void deleteCourierReturnsOk() {
        Response response = courierClient.delete(courierId);
        assertThat("Код ответа", response.statusCode(), is(SC_OK));
        assertThat("Тело ответа", response.path("ok"), is(true));
        courierId = 0; // уже удалён — в tearDown повторно не удаляем
    }

    @Test
    @DisplayName("Удаление без id возвращает ошибку")
    public void deleteWithoutIdReturnsError() {
        Response response = courierClient.deleteWithoutId();
        assertThat("Сервер не должен удалять курьера без id", response.statusCode(), is(SC_NOT_FOUND));
    }

    @Test
    @DisplayName("Удаление с несуществующим id возвращает ошибку")
    public void deleteWithNonExistentIdReturnsError() {
        Response response = courierClient.delete(999_999_999);
        assertThat("Код ответа", response.statusCode(), is(SC_NOT_FOUND));
        assertThat("Текст ошибки", response.path("message"), is("Курьера с таким id нет."));
    }
}
