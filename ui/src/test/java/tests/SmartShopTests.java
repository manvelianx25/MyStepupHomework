package tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

public class SmartShopTests extends BaseTest {

    // Локаторы авторизации
    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON =
            By.cssSelector("button[type='submit']");

    // Локаторы создания товара
    private static final By PRODUCT_NAME = By.id("n-name");
    private static final By PRODUCT_PRICE = By.id("n-price");
    private static final By ADD_PRODUCT_BUTTON = By.id("add-btn");

    // Локаторы витрины
    private static final By PRODUCT_CARDS =
            By.cssSelector(".product-card");

    // Локаторы корзины
    private static final By OPEN_CART_BUTTON = By.id("open-cart-btn");
    private static final By CART_MODAL = By.id("cartModal");
    private static final By CART_ITEMS = By.id("cart-items");

    private static final String ADMIN_LOGIN = "admin";
    private static final String ADMIN_PASSWORD = "secret123";


    // Вспомогательный метод авторизации администратора
    private void loginAsAdmin() {

        driver.get(ADMIN_URL);

        driver.findElement(USERNAME).sendKeys(ADMIN_LOGIN);
        driver.findElement(PASSWORD).sendKeys(ADMIN_PASSWORD);

        driver.findElement(LOGIN_BUTTON).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        PRODUCT_NAME
                )
        );
    }


    // Вспомогательный метод создания товара
    private void createProduct(String name, String price) {

        driver.findElement(PRODUCT_NAME).sendKeys(name);
        driver.findElement(PRODUCT_PRICE).sendKeys(price);

        driver.findElement(ADD_PRODUCT_BUTTON).click();
    }


    // Вспомогательный метод открытия корзины
    private void openCart() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        OPEN_CART_BUTTON
                )
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        CART_MODAL
                )
        );
    }


    // Вспомогательный метод добавления первого товара в корзину
    private String addFirstProductToCart() {

        WebElement productCard = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        PRODUCT_CARDS
                )
        );

        String productName = productCard.getAttribute("data-name");

        WebElement addToCartButton = productCard.findElement(
                By.cssSelector("[data-action='add-to-cart']")
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        addToCartButton
                )
        ).click();

        return productName;
    }


    // 1.1 Добавление товара через админку
    // Проверка отображения товара на витрине

    @Test
    void shouldAddProductAndDisplayItOnStorefront() {

        String productName =
                "Selenium Product " + System.currentTimeMillis();

        // Авторизация администратора
        loginAsAdmin();

        // Создание товара
        createProduct(productName, "1999");

        // Переход на витрину
        driver.get(BASE_URL);

        // Поиск карточки созданного товара
        By productCard = By.cssSelector(
                ".product-card[data-name='" + productName + "']"
        );

        WebElement createdProduct = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        productCard
                )
        );

        // Проверка названия товара
        assertEquals(
                productName,
                createdProduct.findElement(By.tagName("h4")).getText(),
                "Название созданного товара должно отображаться на витрине"
        );
    }


    // 1.2 Добавление товара в корзину
    // Проверка отображения товара в корзине

    @Test
    void shouldAddProductToCartAndDisplayIt() {

        // Открываем витрину
        driver.get(BASE_URL);

        // Добавляем первый товар в корзину
        String productName = addFirstProductToCart();

        // Открываем корзину
        openCart();

        // Получаем содержимое корзины
        WebElement cartItems = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        CART_ITEMS
                )
        );

        // Проверяем наличие товара
        wait.until(
                ExpectedConditions.textToBePresentInElement(
                        cartItems,
                        productName
                )
        );

        assertTrue(
                cartItems.getText().contains(productName),
                "Добавленный товар должен отображаться в корзине"
        );
    }


    // 1.3 Попытка входа в админку
    // с неправильным логином и паролем

    @Test
    void shouldNotLoginWithInvalidCredentials() {

        // Открываем страницу администратора
        driver.get(ADMIN_URL);

        // Вводим неправильные учетные данные
        driver.findElement(USERNAME).sendKeys("wrongUser");
        driver.findElement(PASSWORD).sendKeys("wrongPassword");

        // Нажимаем кнопку входа
        driver.findElement(LOGIN_BUTTON).click();

        // Проверяем, что форма авторизации осталась доступна
        WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        USERNAME
                )
        );

        assertTrue(
                usernameField.isDisplayed(),
                "Форма авторизации должна оставаться доступной"
        );

        // Проверяем, что форма создания товара недоступна
        assertTrue(
                driver.findElements(PRODUCT_NAME).isEmpty(),
                "Пользователь с неверными учетными данными не должен "
                        + "получить доступ к созданию товаров"
        );
    }


    // 1.4 Проверка сохранения товаров в корзине
    // после обновления страницы

    @Test
    void shouldKeepProductsInCartAfterPageRefresh() {

        // Открываем витрину
        driver.get(BASE_URL);

        // Добавляем товар в корзину
        String productName = addFirstProductToCart();

        // Обновляем страницу
        driver.navigate().refresh();

        // Открываем корзину повторно
        openCart();

        // Получаем содержимое корзины
        WebElement cartItems = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        CART_ITEMS
                )
        );

        // Проверяем, что товар сохранился после обновления
        wait.until(
                ExpectedConditions.textToBePresentInElement(
                        cartItems,
                        productName
                )
        );

        assertTrue(
                cartItems.getText().contains(productName),
                "Товар должен сохраняться в корзине после обновления страницы"
        );
    }
}
