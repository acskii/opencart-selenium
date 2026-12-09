package utils;

public class EnvironmentConfig {

    public static final String DEFAULT_LOCAL_URL =
            "http://localhost/opencart-4.1.0.4/upload/";
    public static final String DEFAULT_DEMO_URL =
            "https://demo.opencart.com/";

    private EnvironmentConfig() {}

    public static String getBaseUrl() {
        String baseUrl = System.getProperty("baseUrl");
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            baseUrl = DEFAULT_LOCAL_URL;
        }
        return baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    public static String route(String route) {
        return getBaseUrl() + "index.php?route=" + route;
    }
}
