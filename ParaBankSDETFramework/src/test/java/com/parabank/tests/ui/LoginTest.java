
package com.parabank.tests.ui;

import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.config.CredentialProvider;
import com.parabank.pages.LoginPage;
import com.parabank.pages.AccountsOverviewPage;

public class LoginTest extends BaseTest {

    private static final String INVALID_CREDENTIALS_ERROR =
            "The username and password could not be verified.";

    private static final String EMPTY_CREDENTIALS_ERROR =
            "Please enter a username and password.";

    private static final String CONFIGURED_USERNAME =
            "CONFIGURED_USERNAME";

    // TC_LOGIN_001 - Positive Login Test
    @Test(groups = {
            "login",
            "positive",
            "smoke",
            "regression",
            "credential-dependent"
    })
    public void verifyValidLogin() {

        CredentialProvider credentials =
                new CredentialProvider();

        String validUsername = credentials.getUsername();

        String validPassword = credentials.getPassword();

        LoginPage loginPage = new LoginPage(driver);

        loginPage.login(validUsername, validPassword);

        AccountsOverviewPage overviewPage =
                new AccountsOverviewPage(driver);

        Assert.assertEquals(
                overviewPage.getPageHeading(),
                "Accounts Overview",
                "Login unsuccessful: unexpected page heading"
        );

        Assert.assertTrue(
                overviewPage.isAccountTableDisplayed(),
                "Account table is not displayed"
        );

        String accountNumber =
                overviewPage.getFirstAccountNumber();

        Assert.assertFalse(
                accountNumber.isBlank(),
                "Account number is missing"
        );

        System.out.println(
                "TC_LOGIN_001 - Valid login : PASSED"
        );

        System.out.println(
                "Active environment: "
                        + credentials.getEnvironment()
        );

        System.out.println(
                "Account Number: " + accountNumber
        );
    }

    // Credential-independent negative login data
    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {

        String wrongPassword =
                "Invalid_" + UUID.randomUUID();

        return new Object[][] {

            {
                "TC_LOGIN_002",
                "Invalid username and password",
                "nonexistent_" + UUID.randomUUID(),
                wrongPassword,
                INVALID_CREDENTIALS_ERROR
            },

            {
                "TC_LOGIN_004",
                "Empty username",
                "",
                "testPassword",
                EMPTY_CREDENTIALS_ERROR
            },

            {
                "TC_LOGIN_006",
                "Both fields empty",
                "",
                "",
                EMPTY_CREDENTIALS_ERROR
            }
        };
    }

    // Credential-dependent negative login data
    @DataProvider(name = "configuredUsernameLoginData")
    public Object[][] configuredUsernameLoginData() {

        return new Object[][] {

            {
                "TC_LOGIN_003",
                "Valid username and invalid password",
                CONFIGURED_USERNAME,
                "Invalid_" + UUID.randomUUID(),
                INVALID_CREDENTIALS_ERROR
            },

            {
                "TC_LOGIN_005",
                "Empty password",
                CONFIGURED_USERNAME,
                "",
                EMPTY_CREDENTIALS_ERROR
            }
        };
    }

    // Negative tests without configured credentials
    @Test(
            dataProvider = "invalidLoginData",
            groups = {
                    "login",
                    "negative",
                    "regression",
                    "credential-independent"
            }
    )
    public void verifyInvalidLogin(
            String testCaseId,
            String scenario,
            String username,
            String password,
            String expectedError) {

        executeNegativeLogin(
                testCaseId,
                scenario,
                username,
                password,
                expectedError
        );
    }

    // Negative tests requiring a configured username
    @Test(
            dataProvider = "configuredUsernameLoginData",
            groups = {
                    "login",
                    "negative",
                    "regression",
                    "credential-dependent"
            }
    )
    public void verifyInvalidLoginWithConfiguredUsername(
            String testCaseId,
            String scenario,
            String usernamePlaceholder,
            String password,
            String expectedError) {

        Assert.assertEquals(
                usernamePlaceholder,
                CONFIGURED_USERNAME,
                "Unexpected username placeholder"
        );

        CredentialProvider credentials =
                new CredentialProvider();

        String validUsername = credentials.getUsername();

        executeNegativeLogin(
                testCaseId,
                scenario,
                validUsername,
                password,
                expectedError
        );
    }

    // Reusable negative login validation
    private void executeNegativeLogin(
            String testCaseId,
            String scenario,
            String username,
            String password,
            String expectedError) {

        LoginPage loginPage = new LoginPage(driver);

        loginPage.login(username, password);

        String actualError = loginPage.getErrorMessage();

        Assert.assertEquals(
                actualError,
                expectedError,
                testCaseId + " - " + scenario
        );

        System.out.println(
                testCaseId + " - " + scenario + " : PASSED"
        );
    }
}
