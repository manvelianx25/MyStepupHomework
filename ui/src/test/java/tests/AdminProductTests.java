package tests;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

class AdminProductTests extends BaseTest {

    private static final String USERNAME = "input[name='username']";
    private static final String PASSWORD = "input[name='password']";
    private static final String PRODUCT_NAME_INPUT = "#n-name";
    private static final String PRODUCT_PRICE_INPUT = "#n-price";
    private static final String ADD_PRODUCT_BUTTON = "#add-btn";
    private static final String TOAST = "#toast-container .toast";

    @Test
    void shouldAddProductInAdminAndShowNotification() {
        String productName = "Task3 admin add " + System.nanoTime();
        String productPrice = "125";

        loginAsAdmin();

        $(PRODUCT_NAME_INPUT).shouldBe(visible).setValue(productName);
        $(PRODUCT_PRICE_INPUT).shouldBe(visible).setValue(productPrice);
        $(ADD_PRODUCT_BUTTON).shouldBe(enabled).click();

        $(TOAST).shouldHave(text("Товар успешно добавлен!"));

        // Получаем ID созданного через UI товара, чтобы удалить его в @AfterEach.
        findProductIdAndRegisterForCleanup(productName);
    }

    @Test
    void shouldUpdateProductAndSeeChangesInAdminProductsList() {
        String originalName = "Task3 admin edit " + System.nanoTime();
        BigDecimal originalPrice = new BigDecimal("90");
        long productId = createProductViaApi(originalName, originalPrice);

        String updatedName = originalName + " updated";
        String updatedPrice = "145";

        loginAsAdmin();

        $("#nm-" + productId).shouldBe(visible).setValue(updatedName);
        $("#pr-" + productId).shouldBe(visible).setValue(updatedPrice);
        $("[data-action='update'][data-id='" + productId + "']")
                .shouldBe(enabled)
                .click();

        $(TOAST).shouldHave(text("Товар #" + productId + " обновлен"));

        // Повторно открываем список товаров и проверяем сохранённые значения.
        open(ADMIN_URL);
        $("#nm-" + productId).shouldBe(visible).shouldHave(value(updatedName));
        $("#pr-" + productId).shouldBe(visible).shouldHave(value(updatedPrice));
    }

    private void loginAsAdmin() {
        open(ADMIN_URL);

        $(USERNAME).shouldBe(visible).setValue(ADMIN_LOGIN);
        $(PASSWORD).shouldBe(visible).setValue(ADMIN_PASSWORD);
        $("button[type='submit']").shouldBe(enabled).click();

        $(PRODUCT_NAME_INPUT).shouldBe(visible);
    }

}
