package com.parabank.pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.models.PayeeData;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.EnvironmentValidator;

public class BillPayPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==========================================
    // PAYMENT OUTCOMES
    // ==========================================

    public enum PaymentOutcome {
        SUCCESS,
        VALIDATION_ERROR,
        ERROR
    }

    // ==========================================
    // VALIDATION ERROR TYPES
    // ==========================================

    public enum FieldError {

        PAYEE_NAME_REQUIRED("validationModel-name"),
        ADDRESS_REQUIRED("validationModel-address"),
        CITY_REQUIRED("validationModel-city"),
        STATE_REQUIRED("validationModel-state"),
        ZIP_CODE_REQUIRED("validationModel-zipCode"),
        PHONE_REQUIRED("validationModel-phoneNumber"),

        ACCOUNT_REQUIRED("validationModel-account-empty"),
        ACCOUNT_INVALID("validationModel-account-invalid"),

        VERIFY_ACCOUNT_REQUIRED(
                "validationModel-verifyAccount-empty"),

        VERIFY_ACCOUNT_INVALID(
                "validationModel-verifyAccount-invalid"),

        ACCOUNT_MISMATCH(
                "validationModel-verifyAccount-mismatch"),

        AMOUNT_REQUIRED("validationModel-amount-empty"),
        AMOUNT_INVALID("validationModel-amount-invalid");

        private final By locator;

        FieldError(String elementId) {
            this.locator = By.id(elementId);
        }

        public By getLocator() {
            return locator;
        }
    }

    // ==========================================
    // NAVIGATION AND FORM LOCATORS
    // ==========================================

    private final By billPayLink =
            By.linkText("Bill Pay");

    private final By formContainer =
            By.id("billpayForm");

    private final By pageHeading =
            By.cssSelector("#billpayForm h1.title");

    private final By pageInstructions =
            By.cssSelector("#billpayForm > p");

    private final By payeeName =
            By.name("payee.name");

    private final By address =
            By.name("payee.address.street");

    private final By city =
            By.name("payee.address.city");

    private final By state =
            By.name("payee.address.state");

    private final By zipCode =
            By.name("payee.address.zipCode");

    private final By phoneNumber =
            By.name("payee.phoneNumber");

    private final By accountNumber =
            By.name("payee.accountNumber");

    private final By verifyAccountNumber =
            By.name("verifyAccount");

    private final By amountField =
            By.name("amount");

    private final By fundingAccount =
            By.name("fromAccountId");

    private final By sendPaymentButton =
            By.cssSelector(
                    "#billpayForm input[value='Send Payment']");

    private final By validationErrors =
            By.cssSelector(
                    "#billpayForm [id^='validationModel-']");

    // ==========================================
    // SUCCESS RESULT LOCATORS
    // ==========================================

    private final By successContainer =
            By.id("billpayResult");

    private final By successHeading =
            By.cssSelector("#billpayResult h1.title");

    private final By successMessage =
            By.cssSelector("#billpayResult p:first-of-type");

    private final By confirmedPayeeName =
            By.cssSelector("#billpayResult #payeeName");

    private final By confirmedAmount =
            By.cssSelector("#billpayResult #amount");

    private final By confirmedFundingAccount =
            By.cssSelector("#billpayResult #fromAccountId");

    private final By activityInstruction =
            By.cssSelector("#billpayResult p:last-of-type");

    // ==========================================
    // APPLICATION ERROR LOCATORS
    // ==========================================

    private final By errorContainer =
            By.id("billpayError");

    private final By errorHeading =
            By.cssSelector("#billpayError h1.title");

    private final By errorMessage =
            By.cssSelector("#billpayError p.error");

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public BillPayPage(WebDriver driver) {

        this.driver = Objects.requireNonNull(
                driver,
                "WebDriver must not be null"
        );

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                        ConfigReader.getIntProperty("explicitWait"))
        );
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    public void openBillPayPage() {

        waitFor(ExpectedConditions
                .elementToBeClickable(billPayLink))
                .click();

        waitFor(ExpectedConditions
                .urlContains("/billpay.htm"));

        waitFor(ExpectedConditions
                .visibilityOfElementLocated(formContainer));

        waitFor(ExpectedConditions
                .textToBe(pageHeading, "Bill Payment Service"));

        getFundingAccountOptions();
    }

    public String getPageHeading() {
        return getVisibleText(pageHeading);
    }

    public String getPageInstructions() {
        return getVisibleText(pageInstructions);
    }

    public boolean isBillPayFormDisplayed() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return isVisible(formContainer);
    }

    // ==========================================
    // FORM CONTROL VALIDATION
    // ==========================================

    public boolean areFormControlsDisplayed() {

        return waitFor(d -> {

            List<By> controls = List.of(
                    payeeName,
                    address,
                    city,
                    state,
                    zipCode,
                    phoneNumber,
                    accountNumber,
                    verifyAccountNumber,
                    amountField,
                    fundingAccount,
                    sendPaymentButton
            );

            return isVisible(formContainer)
                    && controls.stream()
                            .allMatch(this::isVisible);
        });
    }

    public boolean isSendPaymentButtonEnabled() {

        return waitFor(ExpectedConditions
                .visibilityOfElementLocated(sendPaymentButton))
                .isEnabled();
    }

    public boolean arePayeeFieldsEmpty() {

        return getEnteredPayeeName().isEmpty()
                && getEnteredAddress().isEmpty()
                && getEnteredCity().isEmpty()
                && getEnteredState().isEmpty()
                && getEnteredZipCode().isEmpty()
                && getEnteredPhoneNumber().isEmpty()
                && getEnteredAccountNumber().isEmpty()
                && getEnteredVerifyAccountNumber().isEmpty();
    }

    // ==========================================
    // PAYEE DATA ENTRY
    // ==========================================

    public void fillPayeeDetails(PayeeData payee) {

        Objects.requireNonNull(
                payee,
                "Payee data must not be null"
        );

        enterText(payeeName, payee.getName());
        enterText(address, payee.getAddress());
        enterText(city, payee.getCity());
        enterText(state, payee.getState());
        enterText(zipCode, payee.getZipCode());
        enterText(phoneNumber, payee.getPhoneNumber());

        enterText(
                accountNumber,
                payee.getAccountNumber()
        );

        enterText(
                verifyAccountNumber,
                payee.getVerifyAccountNumber()
        );
    }

    public void clearPayeeDetails() {

        enterText(payeeName, "");
        enterText(address, "");
        enterText(city, "");
        enterText(state, "");
        enterText(zipCode, "");
        enterText(phoneNumber, "");
        enterText(accountNumber, "");
        enterText(verifyAccountNumber, "");
    }

    // ==========================================
    // ENTERED PAYEE DATA
    // ==========================================

    public String getEnteredPayeeName() {
        return getInputValue(payeeName);
    }

    public String getEnteredAddress() {
        return getInputValue(address);
    }

    public String getEnteredCity() {
        return getInputValue(city);
    }

    public String getEnteredState() {
        return getInputValue(state);
    }

    public String getEnteredZipCode() {
        return getInputValue(zipCode);
    }

    public String getEnteredPhoneNumber() {
        return getInputValue(phoneNumber);
    }

    public String getEnteredAccountNumber() {
        return getInputValue(accountNumber);
    }

    public String getEnteredVerifyAccountNumber() {
        return getInputValue(verifyAccountNumber);
    }

    public PayeeData getEnteredPayeeDetails() {

        return new PayeeData(
                getEnteredPayeeName(),
                getEnteredAddress(),
                getEnteredCity(),
                getEnteredState(),
                getEnteredZipCode(),
                getEnteredPhoneNumber(),
                getEnteredAccountNumber(),
                getEnteredVerifyAccountNumber()
        );
    }

    // ==========================================
    // PAYMENT AMOUNT
    // ==========================================

    public void enterAmount(String amount) {

        enterText(amountField, amount);
    }

    public void enterAmount(BigDecimal amount) {

        Objects.requireNonNull(
                amount,
                "Payment amount must not be null"
        );

        enterAmount(amount.toPlainString());
    }

    public void clearAmount() {
        enterAmount("");
    }

    public String getEnteredAmount() {
        return getInputValue(amountField);
    }

    // ==========================================
    // FUNDING ACCOUNT DROPDOWN
    // ==========================================

    public List<String> getFundingAccountOptions() {

        return waitFor(d -> {

            if (!isVisible(fundingAccount)) {
                return null;
            }

            Select select = new Select(
                    d.findElement(fundingAccount));

            List<String> accounts = select.getOptions()
                    .stream()
                    .map(option -> option.getText().strip())
                    .toList();

            if (accounts.isEmpty()) {
                return null;
            }

            boolean allNumeric = accounts.stream()
                    .allMatch(value ->
                            value.matches("[0-9]+"));

            return allNumeric
                    ? List.copyOf(accounts)
                    : null;
        });
    }

    public String getSelectedFundingAccount() {

        return waitFor(d -> {

            if (!isVisible(fundingAccount)) {
                return null;
            }

            Select select = new Select(
                    d.findElement(fundingAccount));

            String selected = select
                    .getFirstSelectedOption()
                    .getText()
                    .strip();

            return selected.matches("[0-9]+")
                    ? selected
                    : null;
        });
    }

    public void selectFundingAccount(String accountId) {

        if (accountId == null
                || !accountId.matches("[0-9]+")) {

            throw new IllegalArgumentException(
                    "Funding account ID must be numeric"
            );
        }

        List<String> accounts =
                getFundingAccountOptions();

        if (!accounts.contains(accountId)) {

            throw new IllegalArgumentException(
                    "Funding account is not available: "
                            + accountId
            );
        }

        WebElement dropdown = waitFor(
                ExpectedConditions
                        .elementToBeClickable(fundingAccount)
        );

        new Select(dropdown)
                .selectByVisibleText(accountId);

        waitFor(d -> {

            String selected = new Select(
                    d.findElement(fundingAccount))
                    .getFirstSelectedOption()
                    .getText()
                    .strip();

            return accountId.equals(selected);
        });
    }

    // ==========================================
    // FIELD VALIDATION ERRORS
    // ==========================================

    public boolean isFieldErrorDisplayed(FieldError error) {

        Objects.requireNonNull(
                error,
                "Field error must not be null"
        );

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return isVisible(error.getLocator());
    }

    public String getFieldError(FieldError error) {

        Objects.requireNonNull(
                error,
                "Field error must not be null"
        );

        return getVisibleText(error.getLocator());
    }

    public List<String> getVisibleValidationErrors() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return waitFor(d -> d.findElements(validationErrors)
                .stream()
                .filter(WebElement::isDisplayed)
                .map(element -> element.getText().strip())
                .filter(message -> !message.isEmpty())
                .toList());
    }

    public boolean hasValidationErrors() {

        return !getVisibleValidationErrors().isEmpty();
    }

    // ==========================================
    // PAYMENT SUBMISSION
    // ==========================================

    public void clickSendPayment() {

        // Avoid interpreting previous validation errors
        // as the outcome of a new submission.
        if (hasValidationErrors()) {

            throw new IllegalStateException(
                    "Existing validation errors are visible. "
                    + "Reopen the Bill Pay page before submitting."
            );
        }

        WebElement button = waitFor(
                ExpectedConditions
                        .elementToBeClickable(sendPaymentButton)
        );

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        // Financial action: click exactly once.
        button.click();
    }

    public PaymentOutcome waitForPaymentOutcome() {

        return waitFor(d -> {

            boolean formVisible =
                    isVisible(formContainer);

            boolean successVisible =
                    isVisible(successContainer);

            boolean errorVisible =
                    isVisible(errorContainer);

            if (successVisible
                    && !formVisible
                    && !errorVisible) {

                return PaymentOutcome.SUCCESS;
            }

            if (errorVisible
                    && !formVisible
                    && !successVisible) {

                return PaymentOutcome.ERROR;
            }

            if (formVisible
                    && !successVisible
                    && !errorVisible) {

                boolean validationErrorVisible =
                        d.findElements(validationErrors)
                                .stream()
                                .anyMatch(WebElement::isDisplayed);

                if (validationErrorVisible) {

                    return PaymentOutcome.VALIDATION_ERROR;
                }
            }

            return null;
        });
    }

    public PaymentOutcome payBill(
            PayeeData payee,
            String amount,
            String fundingAccountId) {

        fillPayeeDetails(payee);

        enterAmount(amount);

        selectFundingAccount(fundingAccountId);

        clickSendPayment();

        return waitForPaymentOutcome();
    }

    public PaymentOutcome payBill(
            PayeeData payee,
            BigDecimal amount,
            String fundingAccountId) {

        Objects.requireNonNull(
                amount,
                "Payment amount must not be null"
        );

        return payBill(
                payee,
                amount.toPlainString(),
                fundingAccountId
        );
    }

    // ==========================================
    // SUCCESS CONFIRMATION
    // ==========================================

    public boolean isPaymentSuccessful() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return isVisible(successContainer)
                && !isVisible(formContainer)
                && !isVisible(errorContainer);
    }

    public String getSuccessHeading() {
        return getVisibleText(successHeading);
    }

    public String getSuccessMessage() {
        return getVisibleText(successMessage);
    }

    public String getConfirmedPayeeName() {
        return getVisibleText(confirmedPayeeName);
    }

    public String getConfirmedAmountText() {
        return getVisibleText(confirmedAmount);
    }

    public BigDecimal getConfirmedAmount() {

        return CurrencyUtils.parseCurrency(
                getConfirmedAmountText()
        );
    }

    public String getConfirmedFundingAccount() {
        return getVisibleText(confirmedFundingAccount);
    }

    public String getActivityInstruction() {
        return getVisibleText(activityInstruction);
    }

    // ==========================================
    // APPLICATION ERROR
    // ==========================================

    public boolean isErrorDisplayed() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return isVisible(errorContainer);
    }

    public String getErrorHeading() {
        return getVisibleText(errorHeading);
    }

    public String getErrorMessage() {
        return getVisibleText(errorMessage);
    }

    // ==========================================
    // PRIVATE REUSABLE HELPERS
    // ==========================================

    private void enterText(By locator, String value) {

        Objects.requireNonNull(
                value,
                "Input value must not be null"
        );

        WebElement element = waitFor(
                ExpectedConditions
                        .elementToBeClickable(locator)
        );

        element.clear();

        if (!value.isEmpty()) {
            element.sendKeys(value);
        }
    }

    private String getInputValue(By locator) {

        return waitFor(d -> {

            WebElement element = d.findElement(locator);

            if (!element.isDisplayed()) {
                return null;
            }

            return element.getDomProperty("value");
        });
    }

    private String getVisibleText(By locator) {

        return waitFor(d -> {

            WebElement element = d.findElement(locator);

            if (!element.isDisplayed()) {
                return null;
            }

            String text = element.getText().strip();

            return text.isEmpty()
                    ? null
                    : text;
        });
    }

    private boolean isVisible(By locator) {

        try {

            return driver.findElements(locator)
                    .stream()
                    .anyMatch(WebElement::isDisplayed);

        } catch (StaleElementReferenceException e) {

            return false;
        }
    }

    private <T> T waitFor(
            ExpectedCondition<T> condition) {

        return wait.until(d -> {

            EnvironmentValidator
                    .validateApplicationAvailability(d);

            try {

                return condition.apply(d);

            } catch (StaleElementReferenceException e) {

                return null;
            }
        });
    }
}
