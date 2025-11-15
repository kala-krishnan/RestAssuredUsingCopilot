package Tests;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class RequestSpecFactory {

    private static RequestSpecification spec;
    private static Properties props;

    private static final String CONFIG_PATH = "/config.properties"; // resource path

    private static void loadProperties() {
        if (props != null) return;
        props = new Properties();
        try (InputStream is = RequestSpecFactory.class.getResourceAsStream(CONFIG_PATH)) {
            if (is != null) {
                props.load(is);
            } else {
                throw new RuntimeException("Could not load config.properties from resources");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config properties", e);
        }
    }

    public static RequestSpecification getRequestSpec() {
        if (spec == null) {
            loadProperties();
            String baseUrl = props.getProperty("base.url");
            String apiHeader = props.getProperty("api.key.header");
            String apiValue = props.getProperty("api.key.value");

            spec = new RequestSpecBuilder()
                    .setBaseUri(baseUrl)
                    .addHeader(apiHeader, apiValue)
                    .setContentType(ContentType.JSON)
                    .build();
        }
        return spec;
    }
}
