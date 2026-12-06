
package tests;

import com.codeborne.selenide.Configuration;
import com.mystepup.homework.client.GoodsClient;
import config.TestConfig;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.codeborne.selenide.Selenide.closeWebDriver;

public abstract class BaseTest {

    protected static final TestConfig CONFIG = TestConfig.load();

    protected static final String BASE_URL = CONFIG.baseUrl();
    protected static final String ADMIN_URL = BASE_URL + "/admin";

    protected static final String ADMIN_LOGIN = CONFIG.adminUsername();
    protected static final String ADMIN_PASSWORD = CONFIG.adminPassword();

    private final GoodsClient goodsClient = new GoodsClient();

    private final Set<Long> createdProductIds = new LinkedHashSet<>();

    @BeforeAll
    static void setUp() {
        Configuration.browser = "chrome";
        Configuration.baseUrl = BASE_URL;
        Configuration.timeout = CONFIG.timeout();
        Configuration.browserSize = "1920x1080";
    }

    @BeforeEach
    void printConfiguration() {
        CONFIG.printSafeSettings();
    }

    protected long createProductViaApi(String name, BigDecimal price) {
        Response response = goodsClient.createGoods(name, price);
        response.then().statusCode(200);

        long id = response.jsonPath().getLong("data.id");
        createdProductIds.add(id);

        return id;
    }

    /**
     * Создаёт стартовый товар с параметрами из config.properties.
     */
    protected long createConfiguredProduct() {
        return createProductViaApi(
                CONFIG.productName(),
                CONFIG.productPrice()
        );
    }

    protected void registerProductForCleanup(long id) {
        createdProductIds.add(id);
    }

    protected long findProductIdAndRegisterForCleanup(String productName) {
        Response response = goodsClient.getGoodsList(0, 20)
                .then()
                .statusCode(200)
                .extract()
                .response();

        List<Map<String, Object>> goods =
                response.jsonPath().getList("goods");

        long id = goods.stream()
                .filter(product ->
                        productName.equals(product.get("name")))
                .map(product ->
                        ((Number) product.get("id")).longValue())
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Тестовый товар не найден в API: " + productName
                ));

        registerProductForCleanup(id);

        return id;
    }

    protected GoodsClient goodsClient() {
        return goodsClient;
    }

    @AfterEach
    void tearDown() {
        try {
            for (Long id : createdProductIds) {
                try {
                    Response response = goodsClient.deleteGoods(id);

                    if (response.statusCode() != 200
                            && response.statusCode() != 404) {

                        System.err.printf(
                                "Не удалось удалить тестовый товар id=%d. HTTP %d%n",
                                id,
                                response.statusCode()
                        );
                    }

                } catch (Exception exception) {
                    System.err.printf(
                            "Ошибка при удалении тестового товара id=%d: %s%n",
                            id,
                            exception.getMessage()
                    );
                }
            }

        } finally {
            closeWebDriver();
        }
    }
}
