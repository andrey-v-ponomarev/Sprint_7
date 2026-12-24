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

@DisplayName("Создание курьера")
public class CourierCreateTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        String login = "courier_" + new Random().nextInt(1_000_000);
        String password = "pass_" + new Random().nextInt(1_000_000);
        courier = new Courier(login, password, "Иван");
    }

    @AfterEach
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Курьера можно создать")
    public void courierCanBeCreated() {
        Response response = courierClient.create(courier);
        assertThat("Код ответа", response.statusCode(), is(SC_CREATED));
        assertThat("Тело ответа", response.path("ok"), is(true));
        courierId = loginAndGetId();
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateDuplicateCourier() {
        courierClient.create(courier);
        courierId = loginAndGetId();

        Response duplicateResponse = courierClient.create(courier);
        assertThat("Код ответа", duplicateResponse.statusCode(), is(SC_CONFLICT));
        assertThat("Текст ошибки", duplicateResponse.path("message"),
                is("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Ошибка при создании без логина")
    public void createWithoutLoginReturnsError() {
        Response response = courierClient.create(new Courier(null, courier.getPassword(), courier.getFirstName()));
        assertThat("Код ответа", response.statusCode(), is(SC_BAD_REQUEST));
        assertThat("Текст ошибки", response.path("message"),
                is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Ошибка при создании без пароля")
    public void createWithoutPasswordReturnsError() {
        Response response = courierClient.create(new Courier(courier.getLogin(), null, courier.getFirstName()));
        assertThat("Код ответа", response.statusCode(), is(SC_BAD_REQUEST));
        assertThat("Текст ошибки", response.path("message"),
                is("Недостаточно данных для создания учетной записи"));
    }

    private int loginAndGetId() {
        Response loginResponse = courierClient.login(new Courier(courier.getLogin(), courier.getPassword(), null));
        courierId = loginResponse.as(CourierId.class).getId();
        return courierId;
    }
}
