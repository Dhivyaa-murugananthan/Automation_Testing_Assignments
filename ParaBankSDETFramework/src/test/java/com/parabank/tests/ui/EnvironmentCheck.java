
package com.parabank.tests.ui;

import com.parabank.config.ConfigReader;
import com.parabank.config.CredentialProvider;

public class EnvironmentCheck {

    public static void main(String[] args) {

        CredentialProvider credentials =
                new CredentialProvider();

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "ParaBank Environment Diagnostics"
        );

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "Active environment: "
                        + ConfigReader.getEnvironment()
        );

        System.out.println(
                "Application URL: "
                        + ConfigReader.getBaseUrl()
        );

        System.out.println(
                "API Base URL: "
                        + ConfigReader.getApiBaseUrl()
        );

        System.out.println(
                "Browser: "
                        + ConfigReader.getProperty("browser")
        );

        System.out.println(
                "Username variable: "
                        + credentials.getUsernameVariableName()
        );

        System.out.println(
                "Username configured: "
                        + credentials.isUsernameConfigured()
        );

        System.out.println(
                "Password variable: "
                        + credentials.getPasswordVariableName()
        );

        System.out.println(
                "Password configured: "
                        + credentials.isPasswordConfigured()
        );

        System.out.println(
                "All required credentials configured: "
                        + credentials.areCredentialsConfigured()
        );

        if (credentials.areCredentialsConfigured()) {

            System.out.println(
                    "[STATUS] Required credential values are present"
            );

        } else {

            System.out.println(
                    "[STATUS] Required credentials are missing or blank"
            );
        }

        System.out.println(
                "=========================================="
        );
    }
}
