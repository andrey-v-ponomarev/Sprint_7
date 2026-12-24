package ru.praktikum.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ru.praktikum.client.OrderClient;
import ru.praktikum.model.Order;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

@DisplayName("Создание заказа")
public class OrderCreateTest {
    private OrderClient orderClient;

    @BeforeEach
    public void setUp() {
        orderClient = new OrderClient();
    }

    static Stream<List<String>> colorVariants() {
        return Stream.of(
                Collections.singletonList("BLACK"),
                Collections.singletonList("GREY"),
                Arrays.asList("BLACK", "GREY"),
                Collections.emptyList()
        );
    }

    @ParameterizedTest(name = "Цвета: {0}")
    @MethodSource("colorVariants")
    @DisplayName("Заказ можно создать с любым набором цветов")
    public void orderCanBeCreatedWithDifferentColors(List<String> colors) {
        Order order = new Order("Марк", "Томас", "Ордынка, 34", "4",
                "+7 900 000-00-00", 4, "2024-06-06", "Без звонка", colors);

        Response response = orderClient.create(order);
        assertThat("Код ответа", response.statusCode(), is(SC_CREATED));
        assertThat("Тело ответа содержит track", (Integer) response.path("track"), notNullValue());
    }
}
