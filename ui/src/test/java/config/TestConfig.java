
package config;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Properties;

public final class TestConfig {

    private static final String CONFIG_FILE = "config.properties";

    private final Properties properties;

    private TestConfig(Properties properties) {
        this.properties = properties;

        // Передаём настройки API-клиенту из модуля api.
        System.setProperty("apiUrl", get("api.url"));
        System.setProperty("admin.username", get("admin.username"));
        System.setProperty("admin.password", get("admin.password"));
        System.setProperty("logging.enabled", get("logging.enabled"));
    }

    public static TestConfig load() {
        Properties properties = new Properties();

        try (InputStream input = TestConfig.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Не найден конфигурационный файл: " + CONFIG_FILE
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Ошибка загрузки конфигурации", e
            );
        }

        return new TestConfig(properties);
    }

    private String get(String key) {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Не задан параметр конфигурации: " + key
            );
        }

        return value.trim();
    }

    private String get(String property, String environmentVariable) {
        String envValue = System.getenv(environmentVariable);

        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        return get(property);
    }

    public String baseUrl() {
        return get("base.url");
    }

    public String apiUrl() {
        return get("api.url");
    }

    public long timeout() {
        return Long.parseLong(get("selenide.timeout"));
    }

    public boolean loggingEnabled() {
        return Boolean.parseBoolean(get("logging.enabled"));
    }

    public String adminUsername() {
        return get("admin.username", "ADMIN_LOGIN");
    }

    public String adminPassword() {
        return get("admin.password", "ADMIN_PASSWORD");
    }

    public String productName() {
        return get("product.name");
    }

    public BigDecimal productPrice() {
        return new BigDecimal(get("product.price"));
    }

    public void printSafeSettings() {
        System.out.println();
        System.out.println("========== TEST CONFIGURATION ==========");
        System.out.println("Base URL: " + baseUrl());
        System.out.println("API URL: " + apiUrl());
        System.out.println("Selenide timeout: " + timeout());
        System.out.println("Logging enabled: " + loggingEnabled());
        System.out.println("Product name: " + productName());
        System.out.println("Product price: " + productPrice());
        System.out.println("========================================");
        System.out.println();
    }
}
