package com.parabank.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

public final class ConfigReader {

    private static final Properties properties =
            new Properties();

    private static final Set<String> SUPPORTED_ENVIRONMENTS =
            Set.of("local", "public");

    private static final String environment;

    private ConfigReader() {
        // Prevent utility class instantiation
    }

    static {

        loadConfiguration();

        environment = resolveEnvironment();

        validateConfiguration();

        System.out.println(
                "[CONFIG] Active environment: " + environment
        );

        System.out.println(
                "[CONFIG] UI Base URL: " + getBaseUrl()
        );

        System.out.println(
                "[CONFIG] API Base URL: " + getApiBaseUrl()
        );

        System.out.println(
                "[CONFIG] Browser: " + getProperty("browser")
        );
    }

    private static void loadConfiguration() {

        try (InputStream inputStream =
                     ConfigReader.class
                             .getClassLoader()
                             .getResourceAsStream(
                                     "config.properties"
                             )) {

            if (inputStream == null) {

                throw new IllegalStateException(
                        "config.properties not found on classpath"
                );
            }

            properties.load(inputStream);

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to load config.properties", e
            );
        }
    }

    private static String resolveEnvironment() {

        String selectedEnvironment =
                System.getProperty("env");

        if (selectedEnvironment == null) {

            selectedEnvironment =
                    properties.getProperty("environment");
        }

        if (selectedEnvironment == null
                || selectedEnvironment.isBlank()) {

            throw new IllegalStateException(
                    "Environment configuration is missing"
            );
        }

        selectedEnvironment = selectedEnvironment
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!SUPPORTED_ENVIRONMENTS.contains(
                selectedEnvironment)) {

            throw new IllegalArgumentException(
                    "Unsupported environment: "
                            + selectedEnvironment
                            + ". Supported environments: "
                            + SUPPORTED_ENVIRONMENTS
            );
        }

        return selectedEnvironment;
    }

    public static String getProperty(String key) {

        if (key == null || key.isBlank()) {

            throw new IllegalArgumentException(
                    "Configuration key must not be empty"
            );
        }

        String resolvedKey = key;

        if ("environment".equals(key)) {

            return environment;
        }

        if ("baseUrl".equals(key)
                || "apiBaseUrl".equals(key)) {

            resolvedKey = environment + "." + key;
        }

        String value = "browser".equals(key)
                ? System.getProperty("browser", properties.getProperty(resolvedKey))
                : properties.getProperty(resolvedKey);

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    "Missing configuration property: "
                            + resolvedKey
            );
        }

        return value.trim();
    }

    public static int getIntProperty(String key) {

        String value = getProperty(key);

        try {

            return Integer.parseInt(value);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Configuration property must be an integer: "
                            + key + " = " + value,
                    e
            );
        }
    }

    public static String getEnvironment() {

        return environment;
    }

    public static String getBaseUrl() {

        return getProperty("baseUrl");
    }

    public static String getApiBaseUrl() {

        return getProperty("apiBaseUrl");
    }

    public static boolean isLocalEnvironment() {

        return "local".equals(environment);
    }

    public static boolean isPublicEnvironment() {

        return "public".equals(environment);
    }

    private static void validateConfiguration() {

        getBaseUrl();

        getApiBaseUrl();

        String browser = getProperty("browser")
                .toLowerCase(Locale.ROOT);

        if (!Set.of("chrome", "firefox", "edge")
                .contains(browser)) {

            throw new IllegalArgumentException(
                    "Unsupported browser: " + browser
            );
        }

        int implicitWait =
                getIntProperty("implicitWait");

        int explicitWait =
                getIntProperty("explicitWait");

        if (implicitWait < 0) {

            throw new IllegalArgumentException(
                    "implicitWait must not be negative"
            );
        }

        if (explicitWait <= 0) {

            throw new IllegalArgumentException(
                    "explicitWait must be greater than zero"
            );
        }
    }
}
