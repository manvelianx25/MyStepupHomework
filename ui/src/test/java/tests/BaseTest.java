
package tests;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import static com.codeborne.selenide.Selenide.closeWebDriver;

public class BaseTest {

    protected static final String BASE_URL = "http://localhost:8080";
    protected static final String ADMIN_URL = BASE_URL + "/admin";

    @BeforeAll
    static void setUp() {
        Configuration.browser = "chrome";
        Configuration.baseUrl = BASE_URL;
        Configuration.timeout = 10000;
        Configuration.browserSize = "1920x1080";
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }
}
