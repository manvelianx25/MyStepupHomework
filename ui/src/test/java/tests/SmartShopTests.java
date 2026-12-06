
package tests;

import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class SmartShopTests extends BaseTest {

    // Локаторы админки
    private static final String USERNAME = "input[name='username']";
    private static final String PASSWORD = "input[name='password']";
    private static final String PRODUCT_NAME = "#n-name";
    private static final String PRODUCT_PRICE = "#n-price";
    private static final String ADD_PRODUCT_BUTTON = "#add-btn";

    // Локаторы витрины и корзины
    private static final String PRODUCT_CARD = ".product-card";
    private static final String ADD_TO_CART_BUTTON =
            "[data-action='add-to-cart']";
    private static final String OPEN_CART_BUTTON = "#open-cart-btn";
    private static final String CART_MODAL = "#cartModal";

    // Вход администратора
    private void loginAsAdmin() {
        open(ADMIN_URL);

        $(USERNAME).shouldBe(visible).setValue(ADMIN_LOGIN);
        $(PASSWORD).shouldBe(visible).setValue(ADMIN_PASSWORD);

        $("button[type='submit']").shouldBe(enabled).click();

        $(PRODUCT_NAME).shouldBe(visible);
    }

    // Создание товара через админку
    private void createProduct(String name, String price) {
        loginAsAdmin();

        $(PRODUCT_NAME).shouldBe(visible).setValue(name);
        $(PRODUCT_PRICE).shouldBe(visible).setValue(price);

        $(ADD_PRODUCT_BUTTON).shouldBe(enabled).click();
        $("#toast-container .toast").shouldHave(text("Товар успешно добавлен!"));
        findProductIdAndRegisterForCleanup(name);
    }

    // Добавление первого товара в корзину
    private String addFirstProductToCart() {
        SelenideElement product = $(PRODUCT_CARD).shouldBe(visible);

        String productName = product.getAttribute("data-name");

        product.$(ADD_TO_CART_BUTTON)
                .shouldBe(visible)
                .click();

        return productName;
    }

    // Открытие корзины
    private void openCart() {
        $(OPEN_CART_BUTTON).shouldBe(visible).click();

        $(CART_MODAL).shouldBe(visible);
    }

    // 2.1. Добавить товар через админку
    // и проверить его отображение на витрине
    @Test
    void shouldDisplayCreatedProductOnStorefront() {
        String productName = "Selenide Product " + System.currentTimeMillis();

        createProduct(productName, "500");

        open(BASE_URL);

        $$(PRODUCT_CARD)
                .findBy(attribute("data-name", productName))
                .shouldBe(visible)
                .shouldHave(text(productName));
    }

    // 2.2. Добавить товар в корзину
    // и проверить его отображение
    @Test
    void shouldAddProductToCart() {
        createProductViaApi(
                "Selenide cart product " + System.nanoTime(),
                new BigDecimal("100")
        );
        open(BASE_URL);

        String productName = addFirstProductToCart();

        openCart();

        $(CART_MODAL).shouldHave(text(productName));
    }

    // 2.3. Попытаться войти в админку
    // с неверным логином и паролем
    @Test
    void shouldNotLoginWithInvalidCredentials() {
        open(ADMIN_URL);

        $(USERNAME).shouldBe(visible).setValue("wrong_user");
        $(PASSWORD).shouldBe(visible).setValue("wrong_password");

        $("button[type='submit']").shouldBe(enabled).click();

        $(USERNAME).shouldBe(visible);
        $(PRODUCT_NAME).shouldNotBe(visible);
    }

    // 2.4. Проверить сохранение товаров
    // в корзине после обновления страницы
    @Test
    void shouldKeepProductsInCartAfterPageRefresh() {
        createProductViaApi(
                "Selenide refresh product " + System.nanoTime(),
                new BigDecimal("100")
        );
        open(BASE_URL);

        String productName = addFirstProductToCart();

        refresh();

        openCart();

        $(CART_MODAL).shouldHave(text(productName));
    }

    // 2.5. Добавить товар стоимостью более 300 рублей
    // и проверить появление JavaScript Alert
    @Test
    void shouldShowAlertWhenCheckoutOrderOver300Rubles() {
        String productName =
                "Selenide Checkout Product " + System.currentTimeMillis();

        // Создаём товар стоимостью 500 рублей
        createProduct(productName, "500");

        // Переходим на витрину
        open(BASE_URL);

        // Находим созданный товар
        SelenideElement product = $$(PRODUCT_CARD)
                .findBy(attribute("data-name", productName))
                .shouldBe(visible);

        // Добавляем его в корзину
        product.$(ADD_TO_CART_BUTTON)
                .shouldBe(visible)
                .click();

        // Открываем корзину
        openCart();

        $(CART_MODAL).shouldHave(text(productName));

        // Нажимаем "Оформить заказ"
        $$("button")
                .findBy(text("Оформить заказ"))
                .shouldBe(visible)
                .click();

        // Ожидаем JavaScript Alert и принимаем его.
        // Если Alert не появился, тест завершится ошибкой.
        confirm();
    }
}
