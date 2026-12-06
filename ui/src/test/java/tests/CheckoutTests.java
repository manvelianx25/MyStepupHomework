package tests;

import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static org.assertj.core.api.Assertions.assertThat;

class CheckoutTests extends BaseTest {

    private static final String PRODUCTS_LIST = "#products-list";
    private static final String CART_BUTTON = "#open-cart-btn";
    private static final String CART_MODAL = "#cartModal";
    private static final String TOTAL_PRICE = "#total-price";
    private static final String ORDER_BUTTON = "#makeOrder";
    private static final String TOAST = "#toast-container .toast";

    @Test
    void shouldCheckoutThreeUnitsAndShowOrderProcessingNotification() {
        // Тестовые данные генерируются через API, UI используется для покупки.
        String productName = "Task3 checkout " + System.nanoTime();
        BigDecimal productPrice = new BigDecimal("50");
        long productId = createProductViaApi(productName, productPrice);

        open(BASE_URL);

        SelenideElement productCard = $("#card-" + productId).shouldBe(visible);
        productCard.$("#q-" + productId).setValue("3");
        productCard.$("[data-action='add-to-cart']").shouldBe(visible).click();

        $(CART_BUTTON).shouldBe(visible).click();
        $(CART_MODAL).shouldBe(visible);

        BigDecimal expectedTotal = productPrice.multiply(BigDecimal.valueOf(3));
        assertThat(expectedTotal).isLessThanOrEqualTo(new BigDecimal("300"));
        $(TOTAL_PRICE).shouldHave(exactText(expectedTotal.toPlainString()));

        $(ORDER_BUTTON).shouldBe(visible).click();

        $("#main-title").shouldHave(text("Заказ успешно оформлен!"));
        $$(TOAST).findBy(text("Заказ принят в обработку!")).shouldBe(visible);
    }

    @Test
    void shouldCalculateTotalPriceForDifferentProductsInCart() {
        // Три разных товара создаются через API и добавляются в корзину через UI.
        List<ProductData> products = List.of(
                new ProductData("Task3 cart A " + System.nanoTime(), new BigDecimal("40")),
                new ProductData("Task3 cart B " + System.nanoTime(), new BigDecimal("55")),
                new ProductData("Task3 cart C " + System.nanoTime(), new BigDecimal("75"))
        );

        for (ProductData product : products) {
            product.id = createProductViaApi(product.name, product.price);
        }

        open(BASE_URL);

        BigDecimal expectedTotal = BigDecimal.ZERO;
        for (ProductData product : products) {
            SelenideElement productCard = $("#card-" + product.id).shouldBe(visible);
            productCard.$("[data-action='add-to-cart']").shouldBe(visible).click();
            expectedTotal = expectedTotal.add(product.price);
        }

        $(CART_BUTTON).shouldBe(visible).click();
        $(CART_MODAL).shouldBe(visible);

        assertThat($$("#cartModal .cart-item")).hasSize(products.size());
        for (ProductData product : products) {
            $("#cartModal").shouldHave(text(product.name));
        }
        $(TOTAL_PRICE).shouldHave(exactText(expectedTotal.toPlainString()));
    }

    private static class ProductData {
        private final String name;
        private final BigDecimal price;
        private long id;

        private ProductData(String name, BigDecimal price) {
            this.name = name;
            this.price = price;
        }
    }
}
