
package config;

import io.restassured.authentication.PreemptiveBasicAuthScheme;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class ApiConfig {

    private static final String BASE_URI = System.getProperty(
            "apiUrl",
            System.getProperty("baseUri", "http://localhost:8080")
    );

    private static final String LOGIN = System.getProperty(
            "admin.username",
            System.getenv().getOrDefault("ADMIN_LOGIN", "admin")
    );

    private static final String PASSWORD = System.getProperty(
            "admin.password",
            System.getenv().getOrDefault("ADMIN_PASSWORD", "secret123")
    );

    private static final boolean LOGGING_ENABLED = Boolean.parseBoolean(
            System.getProperty("logging.enabled", "true")
    );

    private ApiConfig() {
    }

    public static String baseUri() {
        return BASE_URI;
    }

    public static RequestSpecification basicRq() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(BASE_URI)
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON);

        if (LOGGING_ENABLED) {
            builder.log(LogDetail.ALL);
        }

        return builder.build();
    }

    public static RequestSpecification adminRq() {
        PreemptiveBasicAuthScheme auth =
                new PreemptiveBasicAuthScheme();

        auth.setUserName(LOGIN);
        auth.setPassword(PASSWORD);

        return new RequestSpecBuilder()
                .addRequestSpecification(basicRq())
                .setAuth(auth)
                .build();
    }
}
