
package com.parabank.pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.models.AccountData;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.EnvironmentValidator;

public class AccountsOverviewPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==========================================
    // Existing locators
    // ==========================================

    private final By overviewHeading =
            By.cssSelector("#showOverview h1.title");

    private final By accountTable =
            By.id("accountTable");

    private final By accountLinks =
            By.cssSelector("#accountTable tbody a");

    private final By logoutLink =
            By.linkText("Log Out");

    // ==========================================
    // New locators
    // ==========================================

    private final By accountsOverviewLink =
            By.linkText("Accounts Overview");

    private final By columnHeaders =
            By.cssSelector("#accountTable thead th");

    private final By accountRows =
            By.xpath(
                "//table[@id='accountTable']/tbody/tr[td[1]/a]"
            );

    private final By totalBalance =
            By.xpath(
                "//table[@id='accountTable']/tbody/tr"
                + "[td[1][normalize-space()='Total']]/td[2]"
            );

    private final By balanceDisclaimer =
            By.cssSelector("#accountTable tfoot td");

    private final By accountDetailsHeading =
            By.xpath(
                "//h1[normalize-space()='Account Details']"
            );

    // ==========================================
    // Constructor
    // ==========================================

    public AccountsOverviewPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                    ConfigReader.getIntProperty("explicitWait")
                )
        );
    }

    // ==========================================
    // Existing public methods
    // ==========================================

    // Retrieve page heading
    public String getPageHeading() {

        return waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        overviewHeading
                )
        ).getText().trim();
    }

    // Verify account table visibility
    public boolean isAccountTableDisplayed() {

        return waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        accountTable
                )
        ).isDisplayed();
    }

    // Retrieve first account number dynamically
    public String getFirstAccountNumber() {

        return waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        accountLinks
                )
        ).getText().trim();
    }

    // Verify whether account information is currently visible
    public boolean isAccountInformationVisible() {

        return driver.findElements(accountLinks)
                     .stream()
                     .anyMatch(WebElement::isDisplayed);
    }

    // Logout
    public void logout() {

        waitFor(
                ExpectedConditions.elementToBeClickable(
                        logoutLink
                )
        ).click();
    }

    // ==========================================
    // New navigation methods
    // ==========================================

    // Navigate to Accounts Overview
    public enum OverviewOutcome { SUCCESS, ERROR }

    private final By overviewErrorHeading = By.xpath(
            "//*[@id='rightPanel']//h1[normalize-space()='Error!']");

    public String getOverviewErrorMessage() {
        return waitFor(currentDriver -> {
            for (WebElement heading : currentDriver.findElements(overviewErrorHeading)) {
                if (heading.isDisplayed()) {
                    return heading.findElement(By.xpath(".." )).getText().trim();
                }
            }
            return null;
        });
    }

    public OverviewOutcome openAccountsOverviewWithOutcome() {
        waitFor(ExpectedConditions.elementToBeClickable(accountsOverviewLink)).click();
        return waitFor(currentDriver -> {
            try {
                if (!java.net.URI.create(currentDriver.getCurrentUrl()).getPath().endsWith("/overview.htm")) {
                    return null;
                }
                for (WebElement heading : currentDriver.findElements(overviewErrorHeading)) {
                    if (heading.isDisplayed()) return OverviewOutcome.ERROR;
                }
                if (Boolean.TRUE.equals(ExpectedConditions.textToBe(overviewHeading, "Accounts Overview").apply(currentDriver))
                        && ExpectedConditions.visibilityOfAllElementsLocatedBy(accountRows).apply(currentDriver) != null
                        && ExpectedConditions.visibilityOfElementLocated(totalBalance).apply(currentDriver) != null) {
                    return OverviewOutcome.SUCCESS;
                }
                return null;
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                return null;
            }
        });
    }

    public void openAccountsOverview() {
        if (openAccountsOverviewWithOutcome() == OverviewOutcome.ERROR) {
            throw new IllegalStateException("Accounts Overview application error: " + getOverviewErrorMessage());
        }
    }

    // Navigate to a specific account's details
    public void openAccountDetails(String accountNumber) {

        if (accountNumber == null
                || !accountNumber.matches("\\d+")) {

            throw new IllegalArgumentException(
                    "Invalid account number: " + accountNumber
            );
        }

        By specificAccountLink = By.xpath(
                "//table[@id='accountTable']/tbody/tr/td[1]/a"
                + "[normalize-space()='" + accountNumber + "']"
        );

        waitFor(
                ExpectedConditions.elementToBeClickable(
                        specificAccountLink
                )
        ).click();

        waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        accountDetailsHeading
                )
        );
    }

    // ==========================================
    // Table information methods
    // ==========================================

    // Retrieve account table column headers
    public List<String> getColumnHeaders() {

        List<WebElement> headers = waitFor(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        columnHeaders
                )
        );

        List<String> headerNames = new ArrayList<>();

        for (WebElement header : headers) {

            headerNames.add(header.getText().trim());
        }

        return headerNames;
    }

    // Retrieve actual account rows
    private List<WebElement> waitForAccountRows() {

        return waitFor(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        accountRows
                )
        );
    }

    // Count actual bank accounts
    public int getAccountCount() {

        return waitForAccountRows().size();
    }

    // Retrieve all account numbers
    public List<String> getAllAccountNumbers() {

        List<String> accountNumbers = new ArrayList<>();

        for (WebElement row : waitForAccountRows()) {

            String accountNumber = row.findElement(
                    By.cssSelector("td:first-child a")
            ).getText().trim();

            accountNumbers.add(accountNumber);
        }

        return accountNumbers;
    }

    // ==========================================
    // Financial information methods
    // ==========================================

    // Validate raw currency formats
    public boolean areAllCurrencyFormatsValid() {

        for (WebElement row : waitForAccountRows()) {

            List<WebElement> cells =
                    row.findElements(By.tagName("td"));

            String balanceText =
                    cells.get(1).getText().trim();

            String availableAmountText =
                    cells.get(2).getText().trim();

            if (!CurrencyUtils.isValidCurrencyFormat(
                        balanceText
                )
                || !CurrencyUtils.isValidCurrencyFormat(
                        availableAmountText
                )) {

                return false;
            }
        }

        return true;
    }

    // Extract all accounts as AccountData objects
    public List<AccountData> getAllAccounts() {

        List<AccountData> accounts = new ArrayList<>();

        for (WebElement row : waitForAccountRows()) {

            List<WebElement> cells =
                    row.findElements(By.tagName("td"));

            String accountNumber = cells.get(0)
                    .findElement(By.tagName("a"))
                    .getText().trim();

            String balanceText =
                    cells.get(1).getText().trim();

            String availableAmountText =
                    cells.get(2).getText().trim();

            BigDecimal balance =
                    CurrencyUtils.parseCurrency(balanceText);

            BigDecimal availableAmount =
                    CurrencyUtils.parseCurrency(
                            availableAmountText
                    );

            AccountData account = new AccountData(
                    accountNumber,
                    balance,
                    availableAmount
            );

            accounts.add(account);
        }

        return accounts;
    }

    // Retrieve first account as structured data
    public AccountData getFirstAccount() {

        return getAllAccounts().get(0);
    }

    // Retrieve total balance displayed by ParaBank
    public BigDecimal getDisplayedTotalBalance() {

        String totalText = waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        totalBalance
                )
        ).getText().trim();

        return CurrencyUtils.parseCurrency(totalText);
    }

    // Calculate total balance independently
    public BigDecimal calculateTotalBalance() {

        BigDecimal calculatedTotal = BigDecimal.ZERO;

        for (AccountData account : getAllAccounts()) {

            calculatedTotal = calculatedTotal.add(
                    account.getBalance()
            );
        }

        return calculatedTotal;
    }

    // Retrieve balance disclaimer
    public String getBalanceDisclaimer() {

        return waitFor(
                ExpectedConditions.visibilityOfElementLocated(
                        balanceDisclaimer
                )
        ).getText().trim();
    }

    // ==========================================
    // Environment-aware explicit wait
    // ==========================================

    private <T> T waitFor(ExpectedCondition<T> condition) {

        return wait.until(currentDriver -> {

            EnvironmentValidator
                    .validateApplicationAvailability(
                            currentDriver
                    );

            return condition.apply(currentDriver);
        });
    }
}
