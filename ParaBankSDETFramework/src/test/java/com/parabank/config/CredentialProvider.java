
package com.parabank.config;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

public final class CredentialProvider {

    private static final Set<String> SUPPORTED_ENVIRONMENTS =
            Set.of("local", "public");

    private final String environment;

    private final Function<String, String> environmentReader;

    // Constructor for actual framework execution
    public CredentialProvider() {

        this(
                ConfigReader.getEnvironment(),
                System::getenv
        );
    }

    // Constructor for independent credential unit testing
    public CredentialProvider(
            String environment,
            Function<String, String> environmentReader) {

        if (environment == null || environment.isBlank()) {

            throw new IllegalArgumentException(
                    "Credential environment must not be empty"
            );
        }

        String normalizedEnvironment = environment
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!SUPPORTED_ENVIRONMENTS.contains(
                normalizedEnvironment)) {

            throw new IllegalArgumentException(
                    "Unsupported credential environment: "
                            + normalizedEnvironment
            );
        }

        this.environment = normalizedEnvironment;

        this.environmentReader = Objects.requireNonNull(
                environmentReader,
                "Environment reader must not be null"
        );
    }

    public String getEnvironment() {

        return environment;
    }

    public String getUsernameVariableName() {

        return "PARABANK_"
                + environment.toUpperCase(Locale.ROOT)
                + "_USERNAME";
    }

    public String getPasswordVariableName() {

        return "PARABANK_"
                + environment.toUpperCase(Locale.ROOT)
                + "_PASSWORD";
    }

    public boolean isUsernameConfigured() {

        return isConfigured(getUsernameVariableName());
    }

    public boolean isPasswordConfigured() {

        return isConfigured(getPasswordVariableName());
    }

    public boolean areCredentialsConfigured() {

        return isUsernameConfigured()
                && isPasswordConfigured();
    }

    public String getUsername() {

        return getRequiredValue(
                getUsernameVariableName()
        );
    }

    public String getPassword() {

        return getRequiredValue(
                getPasswordVariableName()
        );
    }

    public void validateCredentials() {

        getUsername();

        getPassword();
    }

    private boolean isConfigured(String variableName) {

        String value = environmentReader.apply(variableName);

        return value != null && !value.isBlank();
    }

    private String getRequiredValue(String variableName) {

        String value = environmentReader.apply(variableName);

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    "Required credential environment variable "
                            + "is missing or blank: "
                            + variableName
                            + " (environment: "
                            + environment
                            + ")"
            );
        }

        return value;
    }
}
