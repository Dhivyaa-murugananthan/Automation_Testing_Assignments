package com.parabank.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.models.CustomerData;
import com.parabank.utils.EnvironmentValidator;

public class UpdateContactInfoPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By updateContactLink =
            By.linkText("Update Contact Info");

    private final By profileForm =
            By.id("updateProfileForm");

    private final By pageHeading =
            By.cssSelector("#updateProfileForm h1.title");

    private final By firstName =
            By.id("customer.firstName");

    private final By lastName =
            By.id("customer.lastName");

    private final By address =
            By.id("customer.address.street");

    private final By city =
            By.id("customer.address.city");

    private final By state =
            By.id("customer.address.state");

    private final By zipCode =
            By.id("customer.address.zipCode");

    private final By phoneNumber =
            By.id("customer.phoneNumber");

    private final By updateButton =
            By.cssSelector(
                "#updateProfileForm input[value='Update Profile']");

    private final By resultContainer =
            By.id("updateProfileResult");

    private final By successHeading =
            By.cssSelector("#updateProfileResult h1.title");

    private final By successMessage =
            By.cssSelector("#updateProfileResult p");

    private final By errorContainer =
            By.id("updateProfileError");

    private final By validationErrors =
            By.cssSelector("#updateProfileForm span.error");

    public enum UpdateOutcome {
        SUCCESS,
        VALIDATION_ERROR,
        ERROR
    }

    public UpdateContactInfoPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                    ConfigReader.getIntProperty("explicitWait")));
    }

    public void openUpdateContactInfoPage() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        wait.until(ExpectedConditions.elementToBeClickable(
                updateContactLink)).click();

        // Wait for asynchronous customer data loading.

        wait.until(d -> {

            EnvironmentValidator
                    .validateApplicationAvailability(d);

            if (isDisplayed(errorContainer)) {

                throw new IllegalStateException(
                        "Unable to load customer profile: "
                        + d.findElement(errorContainer).getText());
            }

            if (!isDisplayed(profileForm)) {
                return false;
            }

            return List.of(
                    firstName,
                    lastName,
                    address,
                    city,
                    state,
                    zipCode
                ).stream().allMatch(locator ->
                    !d.findElement(locator)
                      .getDomProperty("value").isBlank());
        });
    }

    public String getPageHeading() {

        return getText(pageHeading);
    }

    public boolean areProfileControlsDisplayed() {

        return isDisplayed(profileForm)
                && isDisplayed(firstName)
                && isDisplayed(lastName)
                && isDisplayed(address)
                && isDisplayed(city)
                && isDisplayed(state)
                && isDisplayed(zipCode)
                && isDisplayed(phoneNumber)
                && isDisplayed(updateButton);
    }

    public boolean isUpdateButtonEnabled() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        updateButton)).isEnabled();
    }

    public String getFirstName() {
        return getValue(firstName);
    }

    public String getLastName() {
        return getValue(lastName);
    }

    public String getAddress() {
        return getValue(address);
    }

    public String getCity() {
        return getValue(city);
    }

    public String getState() {
        return getValue(state);
    }

    public String getZipCode() {
        return getValue(zipCode);
    }

    public String getPhoneNumber() {
        return getValue(phoneNumber);
    }

    public void fillProfileDetails(CustomerData customer) {

        enterValue(firstName, customer.getFirstName());
        enterValue(lastName, customer.getLastName());
        enterValue(address, customer.getAddress());
        enterValue(city, customer.getCity());
        enterValue(state, customer.getState());
        enterValue(zipCode, customer.getZipCode());
        enterValue(phoneNumber, customer.getPhoneNumber());
    }

    public void fillContactDetails(
            String newAddress,
            String newCity,
            String newState,
            String newZipCode,
            String newPhoneNumber) {

        enterValue(address, newAddress);
        enterValue(city, newCity);
        enterValue(state, newState);
        enterValue(zipCode, newZipCode);
        enterValue(phoneNumber, newPhoneNumber);
    }

    public UpdateOutcome clickUpdateProfile() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        wait.until(ExpectedConditions.elementToBeClickable(
                updateButton)).click();

        return wait.until(d -> {

            EnvironmentValidator
                    .validateApplicationAvailability(d);

            if (isDisplayed(errorContainer)) {
                return UpdateOutcome.ERROR;
            }

            if (isDisplayed(resultContainer)
                    && !isDisplayed(profileForm)) {

                return UpdateOutcome.SUCCESS;
            }

            if (isDisplayed(profileForm)
                    && hasValidationErrors()) {

                return UpdateOutcome.VALIDATION_ERROR;
            }

            return null;
        });
    }

    public UpdateOutcome updateContactDetails(
            String newAddress,
            String newCity,
            String newState,
            String newZipCode,
            String newPhoneNumber) {

        fillContactDetails(
                newAddress,
                newCity,
                newState,
                newZipCode,
                newPhoneNumber);

        return clickUpdateProfile();
    }

    public boolean isProfileUpdatedSuccessfully() {

        return isDisplayed(resultContainer)
                && !isDisplayed(profileForm);
    }

    public String getSuccessHeading() {

        return getText(successHeading);
    }

    public String getSuccessMessage() {

        return getText(successMessage);
    }

    public boolean hasValidationErrors() {

        return driver.findElements(validationErrors)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public boolean isErrorDisplayed() {

        return isDisplayed(errorContainer);
    }

    private String getValue(By locator) {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator)).getDomProperty("value");
    }

    private void enterValue(By locator, String value) {

        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator));

        element.clear();
        element.sendKeys(value);
    }

    private String getText(By locator) {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator)).getText().trim();
    }

    private boolean isDisplayed(By locator) {

        return driver.findElements(locator)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }
}