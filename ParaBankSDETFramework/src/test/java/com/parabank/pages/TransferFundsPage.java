
package com.parabank.pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.EnvironmentValidator;

public class TransferFundsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Navigation and form locators

    private final By transferFundsLink =
            By.linkText("Transfer Funds");

    private final By formContainer =
            By.id("showForm");

    private final By transferHeading =
            By.cssSelector("#showForm h1.title");

    private final By transferForm =
            By.id("transferForm");

    private final By amountField =
            By.id("amount");

    private final By fromAccountDropdown =
            By.id("fromAccountId");

    private final By toAccountDropdown =
            By.id("toAccountId");

    private final By transferButton =
            By.cssSelector(
                    "#transferForm input[value='Transfer'], "
                    + "#transferForm button[type='submit']");

    // Success response locators

    private final By successContainer =
            By.id("showResult");

    private final By successHeading =
            By.cssSelector("#showResult h1.title");

    private final By successMessage =
            By.cssSelector("#showResult p:first-of-type");

    private final By transferredAmount =
            By.id("amountResult");

    private final By resultFromAccount =
            By.id("fromAccountIdResult");

    private final By resultToAccount =
            By.id("toAccountIdResult");

    // Error response locators

    private final By errorContainer =
            By.id("showError");

    private final By errorHeading =
            By.cssSelector("#showError h1.title");

    private final By errorMessage =
            By.cssSelector("#showError p.error, #showError p");

    // Transfer response classification

    public enum TransferOutcome {
        SUCCESS,
        ERROR
    }

    // Constructor

    public TransferFundsPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                        ConfigReader.getIntProperty("explicitWait")));
    }

    // ==================================================
    // PAGE NAVIGATION
    // ==================================================

    public void openTransferFundsPage() {

        waitFor(ExpectedConditions.elementToBeClickable(
                transferFundsLink)).click();

        waitFor(ExpectedConditions.visibilityOfElementLocated(
                formContainer));

        waitFor(ExpectedConditions.textToBe(
                transferHeading, "Transfer Funds"));

        waitForAccountOptions(fromAccountDropdown);
        waitForAccountOptions(toAccountDropdown);
    }

    public String getPageHeading() {

        return getVisibleText(transferHeading);
    }

    // ==================================================
    // FORM VALIDATION
    // ==================================================

    public boolean isTransferFormDisplayed() {

        return isVisible(formContainer)
                && isVisible(transferForm);
    }

    public boolean isAmountFieldDisplayed() {

        return isVisible(amountField);
    }

    public boolean isFromAccountDropdownDisplayed() {

        return isVisible(fromAccountDropdown);
    }

    public boolean isToAccountDropdownDisplayed() {

        return isVisible(toAccountDropdown);
    }

    public boolean isTransferButtonDisplayed() {

        return isVisible(transferButton);
    }

    public boolean isTransferButtonEnabled() {

        return waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        transferButton)).isEnabled();
    }

    public boolean areTransferFormControlsDisplayed() {

        return isTransferFormDisplayed()
                && isAmountFieldDisplayed()
                && isFromAccountDropdownDisplayed()
                && isToAccountDropdownDisplayed()
                && isTransferButtonDisplayed();
    }

    // ==================================================
    // AMOUNT FIELD INTERACTIONS
    // ==================================================

    public void enterAmount(String amount) {

        if (amount == null) {

            throw new IllegalArgumentException(
                    "Amount must not be null");
        }

        WebElement field = waitFor(
                ExpectedConditions.elementToBeClickable(
                        amountField));

        field.clear();

        if (!amount.isEmpty()) {

            field.sendKeys(amount);
        }
    }

    public void enterAmount(BigDecimal amount) {

        if (amount == null) {

            throw new IllegalArgumentException(
                    "Amount must not be null");
        }

        enterAmount(amount.toPlainString());
    }

    public void clearAmount() {

        enterAmount("");
    }

    public String getEnteredAmount() {

        return waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        amountField))
                .getDomProperty("value");
    }

    // ==================================================
    // ACCOUNT DROPDOWN INTERACTIONS
    // ==================================================

    public List<String> getFromAccountOptions() {

        return waitForAccountOptions(fromAccountDropdown);
    }

    public List<String> getToAccountOptions() {

        return waitForAccountOptions(toAccountDropdown);
    }

    public String getSelectedFromAccount() {

        return getSelectedAccount(fromAccountDropdown);
    }

    public String getSelectedToAccount() {

        return getSelectedAccount(toAccountDropdown);
    }

    public void selectFromAccount(String accountNumber) {

        selectAccount(fromAccountDropdown, accountNumber);
    }

    public void selectToAccount(String accountNumber) {

        selectAccount(toAccountDropdown, accountNumber);
    }

    // ==================================================
    // TRANSFER SUBMISSION
    // ==================================================

    public void clickTransfer() {

        EnvironmentValidator.validateApplicationAvailability(
                driver);

        waitFor(ExpectedConditions.elementToBeClickable(
                transferButton)).click();
    }

    public TransferOutcome waitForTransferOutcome() {

        return waitFor(currentDriver -> {

            boolean successVisible =
                    isVisible(successContainer);

            boolean errorVisible =
                    isVisible(errorContainer);

            boolean formVisible =
                    isVisible(formContainer);

            // Wait until the form is replaced by
            // exactly one terminal response.

            if (formVisible
                    || successVisible == errorVisible) {

                return null;
            }

            if (successVisible) {

                return TransferOutcome.SUCCESS;
            }

            return TransferOutcome.ERROR;
        });
    }

    public TransferOutcome transferFunds(
            String amount,
            String fromAccount,
            String toAccount) {

        enterAmount(amount);

        selectFromAccount(fromAccount);
        selectToAccount(toAccount);

        // Validate the selected accounts before
        // submitting the financial operation.

        if (!fromAccount.equals(getSelectedFromAccount())) {

            throw new IllegalStateException(
                    "Source account selection failed");
        }

        if (!toAccount.equals(getSelectedToAccount())) {

            throw new IllegalStateException(
                    "Destination account selection failed");
        }

        // Submit exactly once.

        clickTransfer();

        return waitForTransferOutcome();
    }

    public TransferOutcome transferFunds(
            BigDecimal amount,
            String fromAccount,
            String toAccount) {

        if (amount == null) {

            throw new IllegalArgumentException(
                    "Amount must not be null");
        }

        return transferFunds(
                amount.toPlainString(),
                fromAccount,
                toAccount);
    }

    // ==================================================
    // SUCCESS RESPONSE
    // ==================================================

    public boolean isTransferSuccessful() {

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

    public String getTransferredAmountText() {

        return getVisibleText(transferredAmount);
    }

    public BigDecimal getTransferredAmount() {

        return CurrencyUtils.parseCurrency(
                getTransferredAmountText());
    }

    public String getResultFromAccount() {

        return getVisibleText(resultFromAccount);
    }

    public String getResultToAccount() {

        return getVisibleText(resultToAccount);
    }

    // ==================================================
    // ERROR RESPONSE
    // ==================================================

    public boolean isErrorDisplayed() {

        return isVisible(errorContainer);
    }

    public String getErrorHeading() {

        return getVisibleText(errorHeading);
    }

    public String getErrorMessage() {

        return getVisibleText(errorMessage);
    }

    // ==================================================
    // PRIVATE HELPER METHODS
    // ==================================================

    private List<String> waitForAccountOptions(
            By dropdownLocator) {

        return waitFor(currentDriver -> {

            List<WebElement> dropdowns =
                    currentDriver.findElements(dropdownLocator);

            if (dropdowns.isEmpty()
                    || !dropdowns.get(0).isDisplayed()) {

                return null;
            }

            Select dropdown = new Select(dropdowns.get(0));

            List<String> accountNumbers =
                    dropdown.getOptions()
                            .stream()
                            .map(option ->
                                    option.getText().trim())
                            .toList();

            if (accountNumbers.isEmpty()) {

                return null;
            }

            boolean validAccountNumbers =
                    accountNumbers.stream()
                            .allMatch(accountNumber ->
                                    accountNumber.matches("\\d+"));

            if (!validAccountNumbers) {

                return null;
            }

            return List.copyOf(accountNumbers);
        });
    }

    private void selectAccount(
            By dropdownLocator,
            String accountNumber) {

        if (accountNumber == null
                || !accountNumber.matches("\\d+")) {

            throw new IllegalArgumentException(
                    "Invalid account number: "
                    + accountNumber);
        }

        List<String> accountOptions =
                waitForAccountOptions(dropdownLocator);

        if (!accountOptions.contains(accountNumber)) {

            throw new IllegalArgumentException(
                    "Account is not available in dropdown: "
                    + accountNumber);
        }

        WebElement dropdownElement = waitFor(
                ExpectedConditions.elementToBeClickable(
                        dropdownLocator));

        Select dropdown = new Select(dropdownElement);

        dropdown.selectByVisibleText(accountNumber);

        waitFor(currentDriver -> {

            Select selectedDropdown = new Select(
                    currentDriver.findElement(dropdownLocator));

            return accountNumber.equals(
                    selectedDropdown
                            .getFirstSelectedOption()
                            .getText()
                            .trim());
        });
    }

    private String getSelectedAccount(By dropdownLocator) {

        waitForAccountOptions(dropdownLocator);

        return waitFor(currentDriver -> {

            Select dropdown = new Select(
                    currentDriver.findElement(dropdownLocator));

            String accountNumber = dropdown
                    .getFirstSelectedOption()
                    .getText()
                    .trim();

            return accountNumber.isBlank()
                    ? null
                    : accountNumber;
        });
    }

    private String getVisibleText(By locator) {

        return waitFor(currentDriver -> {

            List<WebElement> elements =
                    currentDriver.findElements(locator);

            for (WebElement element : elements) {

                if (element.isDisplayed()) {

                    String text = element.getText().trim();

                    if (!text.isBlank()) {

                        return text;
                    }
                }
            }

            return null;
        });
    }

    private boolean isVisible(By locator) {

        try {

            return driver.findElements(locator)
                    .stream()
                    .anyMatch(WebElement::isDisplayed);

        } catch (StaleElementReferenceException exception) {

            return false;
        }
    }

    private <T> T waitFor(ExpectedCondition<T> condition) {

        return wait.until(currentDriver -> {

            EnvironmentValidator.validateApplicationAvailability(
                    currentDriver);

            try {

                return condition.apply(currentDriver);

            } catch (StaleElementReferenceException exception) {

                return null;
            }
        });
    }
}
