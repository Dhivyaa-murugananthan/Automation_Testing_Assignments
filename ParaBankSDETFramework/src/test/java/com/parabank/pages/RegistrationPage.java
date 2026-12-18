
package com.parabank.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.models.CustomerData;
import com.parabank.utils.EnvironmentValidator;

public class RegistrationPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Registration page locators
    private final By registerLink =
            By.linkText("Register");

    private final By pageHeading =
            By.cssSelector("#rightPanel h1.title");

    // Registration form locators
    private final By firstNameInput =
            By.id("customer.firstName");

    private final By lastNameInput =
            By.id("customer.lastName");

    private final By addressInput =
            By.id("customer.address.street");

    private final By cityInput =
            By.id("customer.address.city");

    private final By stateInput =
            By.id("customer.address.state");

    private final By zipCodeInput =
            By.id("customer.address.zipCode");

    private final By phoneNumberInput =
            By.id("customer.phoneNumber");

    private final By ssnInput =
            By.id("customer.ssn");

    private final By usernameInput =
            By.id("customer.username");

    private final By passwordInput =
            By.id("customer.password");

    private final By confirmPasswordInput =
            By.id("repeatedPassword");

    private final By registerButton =
            By.cssSelector("input[value='Register']");

    // Registration confirmation locators
    private final By successMessage =
            By.cssSelector("#rightPanel h1.title + p");

    private final By accountServicesHeading =
            By.cssSelector("#leftPanel h2");

    private final By logoutLink =
            By.cssSelector("a[href='logout.htm']");

    // Constructor
    public RegistrationPage(
            WebDriver driver,
            int explicitWait) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(explicitWait)
        );
    }

    // Navigate to registration page
    public void openRegistrationPage() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        registerLink
                )
        ).click();

        wait.until(
                ExpectedConditions.textToBe(
                        pageHeading,
                        "Signing up is easy!"
                )
        );
    }

    // Reusable method for entering text
    private void enterText(By locator, String value) {

        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator
                )
        );

        element.clear();

        element.sendKeys(value);
    }

    // Populate registration form
    public void fillRegistrationForm(CustomerData customer) {

        enterText(
                firstNameInput,
                customer.getFirstName()
        );

        enterText(
                lastNameInput,
                customer.getLastName()
        );

        enterText(
                addressInput,
                customer.getAddress()
        );

        enterText(
                cityInput,
                customer.getCity()
        );

        enterText(
                stateInput,
                customer.getState()
        );

        enterText(
                zipCodeInput,
                customer.getZipCode()
        );

        enterText(
                phoneNumberInput,
                customer.getPhoneNumber()
        );

        enterText(
                ssnInput,
                customer.getSsn()
        );

        enterText(
                usernameInput,
                customer.getUsername()
        );

        enterText(
                passwordInput,
                customer.getPassword()
        );

        enterText(
                confirmPasswordInput,
                customer.getConfirmPassword()
        );
    }

    // Submit registration form
    public void clickRegister() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        registerButton
                )
        ).click();
    }

    // Complete registration workflow
    public void register(CustomerData customer) {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        fillRegistrationForm(customer);

        clickRegister();

        EnvironmentValidator
                .validateApplicationAvailability(driver);
    }

    // Retrieve current page heading
    public String getPageHeading() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        pageHeading
                )
        ).getText().trim();
    }

    // Retrieve validation error for a specific field
    public String getFieldError(String fieldId) {

        By errorLocator = By.id(fieldId + ".errors");

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        errorLocator
                )
        ).getText().trim();
    }

    // Check whether a field validation error is displayed
    public boolean isFieldErrorDisplayed(String fieldId) {

        By errorLocator = By.id(fieldId + ".errors");

        return driver.findElements(errorLocator)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    // Retrieve successful registration confirmation
    public String getSuccessMessage() {

        wait.until(
                ExpectedConditions.textToBePresentInElementLocated(
                        pageHeading,
                        "Welcome "
                )
        );

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        successMessage
                )
        ).getText().trim();
    }

    // Retrieve Account Services heading
    public String getAccountServicesHeading() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        accountServicesHeading
                )
        ).getText().trim();
    }

    // Verify authenticated customer interface
    public boolean isAccountServicesDisplayed() {

        boolean headingDisplayed =
                driver.findElements(accountServicesHeading)
                      .stream()
                      .anyMatch(element ->
                              element.isDisplayed()
                              && element.getText()
                                        .trim()
                                        .equals("Account Services")
                      );

        boolean logoutDisplayed =
                driver.findElements(logoutLink)
                      .stream()
                      .anyMatch(WebElement::isDisplayed);

        return headingDisplayed && logoutDisplayed;
    }

    // Verify registration form is displayed
    public boolean isRegistrationFormDisplayed() {

        return driver.findElements(firstNameInput)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }
}
