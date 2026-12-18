
package com.parabank.tests.ui;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.config.ConfigReader;
import com.parabank.models.CustomerData;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.RegistrationPage;
import com.parabank.utils.TestDataGenerator;

public class RegistrationTest extends BaseTest {

    private RegistrationPage registrationPage;
    private LoginPage loginPage;
    private AccountsOverviewPage accountsOverviewPage;

    private static final String REGISTRATION_HEADING =
            "Signing up is easy!";

    private static final String SUCCESS_MESSAGE =
            "Your account was created successfully. You are now logged in.";

    // Initialize page objects before each test
    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        registrationPage = new RegistrationPage(
                driver,
                ConfigReader.getIntProperty("explicitWait")
        );

        loginPage = new LoginPage(driver);

        accountsOverviewPage =
                new AccountsOverviewPage(driver);

        registrationPage.openRegistrationPage();
    }

    // TC_REG_001 - Successful registration
    @Test(groups = {"registration", "regression", "credential-independent", "positive", "smoke"})
    public void verifySuccessfulRegistration() {

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        registrationPage.register(customer);

        assertSuccessfulRegistration(customer);

        System.out.println(
                "TC_REG_001 - Successful registration : PASSED"
        );

        System.out.println(
                "Registered username: " + customer.getUsername()
        );
    }

    // TC_REG_002 - Duplicate username
    @Test(groups = {"registration", "regression", "credential-independent", "negative"})
    public void verifyDuplicateUsername() {

        // Create the original customer
        CustomerData originalCustomer =
                TestDataGenerator.generateValidCustomer();

        registrationPage.register(originalCustomer);

        assertSuccessfulRegistration(originalCustomer);

        // Log out before attempting another registration
        accountsOverviewPage.logout();

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Login form is not displayed after logout"
        );

        registrationPage.openRegistrationPage();

        // Generate another customer with the same username
        CustomerData duplicateCustomer =
                TestDataGenerator.generateValidCustomer();

        duplicateCustomer.setUsername(
                originalCustomer.getUsername()
        );

        registrationPage.register(duplicateCustomer);

        Assert.assertEquals(
                registrationPage.getFieldError(
                        "customer.username"
                ),
                "This username already exists.",
                "Duplicate username validation is incorrect"
        );

        assertRegistrationRejected();

        System.out.println(
                "TC_REG_002 - Duplicate username : PASSED"
        );
    }

    // TC_REG_003 - Submit all fields empty
    @Test(groups = {"registration", "regression", "credential-independent", "negative"})
    public void verifyEmptyRegistrationForm() {

        CustomerData customer =
                TestDataGenerator.generateEmptyCustomer();

        registrationPage.register(customer);

        String[][] expectedErrors = {

            {
                "customer.firstName",
                "First name is required."
            },

            {
                "customer.lastName",
                "Last name is required."
            },

            {
                "customer.address.street",
                "Address is required."
            },

            {
                "customer.address.city",
                "City is required."
            },

            {
                "customer.address.state",
                "State is required."
            },

            {
                "customer.address.zipCode",
                "Zip Code is required."
            },

            {
                "customer.ssn",
                "Social Security Number is required."
            },

            {
                "customer.username",
                "Username is required."
            },

            {
                "customer.password",
                "Password is required."
            },

            {
                "repeatedPassword",
                "Password confirmation is required."
            }
        };

        for (String[] error : expectedErrors) {

            Assert.assertEquals(
                    registrationPage.getFieldError(error[0]),
                    error[1],
                    "Incorrect validation for: " + error[0]
            );
        }

        Assert.assertFalse(
                registrationPage.isFieldErrorDisplayed(
                        "customer.phoneNumber"
                ),
                "Phone number should not be mandatory"
        );

        assertRegistrationRejected();

        System.out.println(
                "TC_REG_003 - Empty registration form : PASSED"
        );

        System.out.println(
                "All ten required field errors verified"
        );
    }

    // TC_REG_004 - Password mismatch
    @Test(groups = {"registration", "regression", "credential-independent", "negative"})
    public void verifyPasswordMismatch() {

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        customer.setConfirmPassword(
                customer.getPassword() + "Mismatch"
        );

        registrationPage.register(customer);

        Assert.assertEquals(
                registrationPage.getFieldError(
                        "repeatedPassword"
                ),
                "Passwords did not match.",
                "Password mismatch validation is incorrect"
        );

        assertRegistrationRejected();

        System.out.println(
                "TC_REG_004 - Password mismatch : PASSED"
        );
    }

    // TC_REG_005, TC_REG_006, TC_REG_007
    // Data-driven mandatory field validation
    @Test(dataProvider = "mandatoryFieldData", groups = {"registration", "regression", "credential-independent", "negative"})
    public void verifyMandatoryField(
            String testId,
            String scenario,
            String fieldId,
            String expectedError) {

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        switch (fieldId) {

            case "customer.firstName":
                customer.setFirstName("");
                break;

            case "customer.username":
                customer.setUsername("");
                break;

            case "customer.password":
                customer.setPassword("");
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported field: " + fieldId
                );
        }

        registrationPage.register(customer);

        Assert.assertEquals(
                registrationPage.getFieldError(fieldId),
                expectedError,
                "Incorrect validation for: " + scenario
        );

        assertRegistrationRejected();

        System.out.println(
                testId + " - " + scenario + " : PASSED"
        );
    }

    // Mandatory field test data
    @DataProvider(name = "mandatoryFieldData", parallel = false)
    public Object[][] mandatoryFieldData() {

        return new Object[][] {

            {
                "TC_REG_005",
                "Empty first name",
                "customer.firstName",
                "First name is required."
            },

            {
                "TC_REG_006",
                "Empty username",
                "customer.username",
                "Username is required."
            },

            {
                "TC_REG_007",
                "Empty password",
                "customer.password",
                "Password is required."
            }
        };
    }

    // TC_REG_008 - Login using newly registered credentials
    @Test(groups = {"registration", "regression", "credential-independent", "positive", "smoke"})
    public void verifyLoginWithRegisteredCustomer() {

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        registrationPage.register(customer);

        assertSuccessfulRegistration(customer);

        accountsOverviewPage.logout();

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Login form is not displayed after logout"
        );

        loginPage.login(
                customer.getUsername(),
                customer.getPassword()
        );

        Assert.assertEquals(
                accountsOverviewPage.getPageHeading(),
                "Accounts Overview",
                "Newly registered customer could not log in"
        );

        Assert.assertTrue(
                accountsOverviewPage.isAccountTableDisplayed(),
                "Account table is not displayed"
        );

        String accountNumber =
                accountsOverviewPage.getFirstAccountNumber();

        Assert.assertFalse(
                accountNumber.isBlank(),
                "Account number is empty"
        );

        System.out.println(
                "TC_REG_008 - Login with registered customer : PASSED"
        );

        System.out.println(
                "Account Number: " + accountNumber
        );
    }

    // TC_REG_009 - Registration without phone number
    @Test(groups = {"registration", "regression", "credential-independent", "positive"})
    public void verifyRegistrationWithoutPhoneNumber() {

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        customer.setPhoneNumber("");

        registrationPage.register(customer);

        assertSuccessfulRegistration(customer);

        System.out.println(
                "TC_REG_009 - Registration without phone number : PASSED"
        );
    }

    // Reusable positive registration assertions
    private void assertSuccessfulRegistration(
            CustomerData customer) {

        Assert.assertEquals(
                registrationPage.getSuccessMessage(),
                SUCCESS_MESSAGE,
                "Registration confirmation is incorrect"
        );

        Assert.assertEquals(
                registrationPage.getPageHeading(),
                "Welcome " + customer.getUsername(),
                "Welcome heading is incorrect"
        );

        Assert.assertTrue(
                registrationPage.isAccountServicesDisplayed(),
                "Customer is not automatically logged in"
        );

        Assert.assertFalse(
                registrationPage.isRegistrationFormDisplayed(),
                "Registration form is still displayed"
        );
    }

    // Reusable negative registration assertions
    private void assertRegistrationRejected() {

        Assert.assertEquals(
                registrationPage.getPageHeading(),
                REGISTRATION_HEADING,
                "Unexpected registration page heading"
        );

        Assert.assertTrue(
                registrationPage.isRegistrationFormDisplayed(),
                "Registration form is no longer displayed"
        );

        Assert.assertFalse(
                registrationPage.isAccountServicesDisplayed(),
                "Invalid registration resulted in authentication"
        );
    }
}
