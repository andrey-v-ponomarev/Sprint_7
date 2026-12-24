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
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

@DisplayName("Авторизация курьера")
public class CourierLoginTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        String login = "login_" + new Random().nextInt(1_000_000);
        String password = "pass_" + new Random().nextInt(1_000_000);
        courier = new Courier(login, password, "Пётр");
        courierClient.create(courier);
    }

    @AfterEach
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Курьер может авторизоваться")
    public void courierCanLogin() {
        Response response = courierClient.login(courier);
        assertThat("Код ответа", response.statusCode(), is(SC_OK));
        assertThat("В ответе есть id", (Integer) response.path("id"), notNullValue());
        courierId = response.as(CourierId.class).getId();
    }

    @Test
    @DisplayName("Ошибка при логине без логина")
    public void loginWithoutLoginReturnsError() {
        Response response = courierClient.login(new Courier(null, courier.getPassword(), null));
        assertThat("Код ответа", response.statusCode(), is(SC_BAD_REQUEST));
        assertThat("Текст ошибки", response.path("message"), is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при логине без пароля")
    public void loginWithoutPasswordReturnsError() {
        Response response = courierClient.login(new Courier(courier.getLogin(), null, null));
        assertThat("Код ответа", response.statusCode(), is(SC_BAD_REQUEST));
        assertThat("Текст ошибки", response.path("message"), is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при неверном пароле")
    public void loginWithWrongPasswordReturnsError() {
        Response response = courierClient.login(new Courier(courier.getLogin(), courier.getPassword() + "_wrong", null));
        assertThat("Код ответа", response.statusCode(), is(SC_NOT_FOUND));
        assertThat("Текст ошибки", response.path("message"), is("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при несуществующем пользователе")
    public void loginWithNonExistentUserReturnsError() {
        Response response = courierClient.login(new Courier("user_" + new Random().nextInt(1_000_000), "any_pass", null));
        assertThat("Код ответа", response.statusCode(), is(SC_NOT_FOUND));
        assertThat("Текст ошибки", response.path("message"), is("Учетная запись не найдена"));
    }
}
