
package com.parabank.pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

public class OpenNewAccountPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==========================================
    // Navigation locator
    // ==========================================

    private final By openNewAccountLink =
            By.linkText("Open New Account");

    // ==========================================
    // Account creation form locators
    // ==========================================

    private final By accountForm =
            By.id("openAccountForm");

    private final By pageHeading =
            By.cssSelector("#openAccountForm h1.title");

    private final By accountTypeDropdown =
            By.id("type");

    private final By fundingAccountDropdown =
            By.id("fromAccountId");

    private final By depositInstruction =
            By.cssSelector(
                "#openAccountForm form > p:nth-of-type(2) > b"
            );

    private final By openAccountButton =
            By.cssSelector(
                "#openAccountForm input[value='Open New Account']"
            );

    // ==========================================
    // Successful response locators
    // ==========================================

    private final By resultContainer =
            By.id("openAccountResult");

    private final By successHeading =
            By.cssSelector("#openAccountResult h1.title");

    private final By successMessage =
            By.cssSelector(
                "#openAccountResult > p:first-of-type"
            );

    private final By newAccountId =
            By.id("newAccountId");

    // ==========================================
    // Error response locators
    // ==========================================

    private final By errorContainer =
            By.id("openAccountError");

    private final By errorHeading =
            By.cssSelector("#openAccountError h1.title");

    private final By errorMessage =
            By.cssSelector("#openAccountError p.error");

    // ==========================================
    // Account Details locator
    // ==========================================

    private final By accountDetailsHeading =
            By.cssSelector("#accountDetails h1.title");

    // ==========================================
    // Minimum deposit extraction pattern
    // ==========================================

    private static final Pattern MINIMUM_DEPOSIT_PATTERN =
            Pattern.compile(
                "A minimum of\\s+"
                + "(\\$(?:\\d{1,3}(?:,\\d{3})+|\\d+)\\.\\d{2})"
            );

    // ==========================================
    // Constructor
    // ==========================================

    public OpenNewAccountPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                    ConfigReader.getIntProperty("explicitWait")
                )
        );
    }

    // ==========================================
    // Navigation methods
    // ==========================================

    public void openNewAccountPage() {

        waitFor(
                ExpectedConditions.elementToBeClickable(
                        openNewAccountLink
                )
        ).click();

        waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        accountForm
                )
        );

        waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        pageHeading
                )
        );

        // Funding accounts are loaded asynchronously
        waitForFundingAccountOptions();
    }

    public String getPageHeading() {

        return getVisibleText(pageHeading);
    }

    // ==========================================
    // Form validation methods
    // ==========================================

    public boolean isAccountCreationFormDisplayed() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return isElementDisplayed(accountForm)
                && isElementDisplayed(pageHeading)
                && isElementDisplayed(accountTypeDropdown)
                && isElementDisplayed(fundingAccountDropdown)
                && isElementDisplayed(depositInstruction)
                && isElementDisplayed(openAccountButton);
    }

    // ==========================================
    // Account type dropdown methods
    // ==========================================

    public List<String> getAccountTypeOptions() {

        return getSelect(accountTypeDropdown)
                .getOptions()
                .stream()
                .map(option -> option.getText().trim())
                .toList();
    }

    public String getSelectedAccountType() {

        return getSelect(accountTypeDropdown)
                .getFirstSelectedOption()
                .getText()
                .trim();
    }

    public void selectAccountType(String type) {

        if (type == null || type.isBlank()) {

            throw new IllegalArgumentException(
                    "Account type must not be empty"
            );
        }

        WebElement dropdown = waitFor(
                ExpectedConditions.elementToBeClickable(
                        accountTypeDropdown
                )
        );

        new Select(dropdown)
                .selectByVisibleText(type);
    }

    // ==========================================
    // Funding account dropdown methods
    // ==========================================

    public List<String> getFundingAccountOptions() {

        return waitForFundingAccountOptions();
    }

    public String getSelectedFundingAccount() {

        waitForFundingAccountOptions();

        return getSelect(fundingAccountDropdown)
                .getFirstSelectedOption()
                .getText()
                .trim();
    }

    public void selectFundingAccount(String accountId) {

        if (accountId == null
                || !accountId.matches("\\d+")) {

            throw new IllegalArgumentException(
                    "Invalid funding account ID: " + accountId
            );
        }

        // Wait until the requested account becomes available
        waitFor(currentDriver -> {

            ensureNoApplicationError();

            WebElement dropdown =
                    currentDriver.findElement(
                            fundingAccountDropdown
                    );

            if (!dropdown.isDisplayed()
                    || !dropdown.isEnabled()) {

                return null;
            }

            Select select = new Select(dropdown);

            boolean accountAvailable =
                    select.getOptions()
                          .stream()
                          .anyMatch(option ->
                              accountId.equals(
                                  option.getText().trim()
                              )
                          );

            return accountAvailable ? dropdown : null;

        });

        getSelect(fundingAccountDropdown)
                .selectByVisibleText(accountId);
    }

    // ==========================================
    // Minimum deposit methods
    // ==========================================

    public String getDepositInstruction() {

        return getVisibleText(depositInstruction);
    }

    public BigDecimal getMinimumDepositAmount() {

        String instruction = getDepositInstruction();

        Matcher matcher =
                MINIMUM_DEPOSIT_PATTERN.matcher(instruction);

        if (!matcher.find()) {

            throw new IllegalStateException(
                    "Minimum deposit amount could not be "
                    + "extracted from instruction: "
                    + instruction
            );
        }

        String depositText = matcher.group(1);

        return CurrencyUtils.parseCurrency(depositText);
    }

    // ==========================================
    // Account creation methods
    // ==========================================

    public void clickOpenNewAccount() {

        waitForFundingAccountOptions();

        ensureNoApplicationError();

        WebElement button = waitFor(
                ExpectedConditions.elementToBeClickable(
                        openAccountButton
                )
        );

        // State-changing operation:
        // Click once only. Never retry the submission.
        button.click();

        waitForSubmissionResult();
    }

    public String createAccount(
            String type,
            String fundingAccountId) {

        selectAccountType(type);

        selectFundingAccount(fundingAccountId);

        clickOpenNewAccount();

        ensureNoApplicationError();

        return getNewAccountNumber();
    }

    // ==========================================
    // Successful response methods
    // ==========================================

    public boolean isAccountOpenedSuccessfully() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return isElementDisplayed(resultContainer)
                && !isElementDisplayed(errorContainer);
    }

    public String getSuccessHeading() {

        return getVisibleText(successHeading);
    }

    public String getSuccessMessage() {

        return getVisibleText(successMessage);
    }

    public String getNewAccountNumber() {

        return getVisibleText(newAccountId);
    }

    public void openNewAccountDetails() {

        ensureNoApplicationError();

        waitFor(
                ExpectedConditions.elementToBeClickable(
                        newAccountId
                )
        ).click();

        waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        accountDetailsHeading
                )
        );
    }

    // ==========================================
    // Error response methods
    // ==========================================

    public boolean isErrorDisplayed() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return isElementDisplayed(errorContainer);
    }

    public String getErrorHeading() {

        return getVisibleText(errorHeading);
    }

    public String getErrorMessage() {

        return getVisibleText(errorMessage);
    }

    // ==========================================
    // Private synchronization helpers
    // ==========================================

    private List<String> waitForFundingAccountOptions() {

        return waitFor(currentDriver -> {

            ensureNoApplicationError();

            WebElement dropdown =
                    currentDriver.findElement(
                            fundingAccountDropdown
                    );

            if (!dropdown.isDisplayed()) {

                return null;
            }

            List<String> accountOptions =
                    new Select(dropdown)
                            .getOptions()
                            .stream()
                            .map(option ->
                                option.getText().trim()
                            )
                            .toList();

            if (accountOptions.isEmpty()) {

                return null;
            }

            boolean hasNonEmptyOption =
                    accountOptions.stream()
                                  .anyMatch(option ->
                                      !option.isBlank()
                                  );

            return hasNonEmptyOption
                    ? accountOptions
                    : null;
        });
    }

    private void waitForSubmissionResult() {

        waitFor(currentDriver -> {

            boolean successVisible =
                    isElementDisplayed(resultContainer);

            boolean errorVisible =
                    isElementDisplayed(errorContainer);

            return successVisible || errorVisible;
        });
    }

    private void ensureNoApplicationError() {

        if (isElementDisplayed(errorContainer)) {

            String message = driver
                    .findElements(errorMessage)
                    .stream()
                    .findFirst()
                    .map(element -> element.getText().trim())
                    .orElse("No error message available");

            throw new IllegalStateException(
                    "Open New Account application error: "
                    + message
            );
        }
    }

    private Select getSelect(By locator) {

        WebElement dropdown = waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        locator
                )
        );

        return new Select(dropdown);
    }

    private boolean isElementDisplayed(By locator) {

        return driver.findElements(locator)
                     .stream()
                     .anyMatch(WebElement::isDisplayed);
    }

    private String getVisibleText(By locator) {

        return waitFor(currentDriver -> {

            WebElement element =
                    currentDriver.findElement(locator);

            if (!element.isDisplayed()) {

                return null;
            }

            String text = element.getText().trim();

            return text.isEmpty() ? null : text;
        });
    }

    private <T> T waitFor(
            ExpectedCondition<T> condition) {

        return wait.until(currentDriver -> {

            try {

                EnvironmentValidator
                        .validateApplicationAvailability(
                                currentDriver
                        );

                return condition.apply(currentDriver);

            } catch (StaleElementReferenceException exception) {

                // Reacquire elements during the next poll.
                // Only observation conditions are retried.
                return null;
            }
        });
    }
}
