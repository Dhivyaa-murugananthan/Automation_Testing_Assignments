
package com.parabank.pages;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.models.AccountData;
import com.parabank.models.TransactionData;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.EnvironmentValidator;

public class AccountDetailsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==========================================
    // Account Details locators
    // ==========================================

    private final By accountDetailsHeading =
            By.xpath("//h1[normalize-space()='Account Details']");

    private final By accountNumber =
            By.id("accountId");

    private final By accountType =
            By.id("accountType");

    private final By accountBalance =
            By.id("balance");

    private final By availableBalance =
            By.id("availableBalance");

    // ==========================================
    // Account Activity locators
    // ==========================================

    private final By accountActivityHeading =
            By.xpath("//h1[normalize-space()='Account Activity']");

    private final By activityPeriodDropdown =
            By.id("month");

    private final By transactionTypeDropdown =
            By.id("transactionType");

    private final By goButton =
            By.cssSelector(
                "table.form_activity input[value='Go']"
            );

    private final By noTransactionsMessage =
            By.id("noTransactions");

    // ==========================================
    // Transaction table locators
    // ==========================================

    private final By transactionTable =
            By.id("transactionTable");

    private final By transactionColumnHeaders =
            By.cssSelector("#transactionTable thead th");

    private final By transactionRows =
            By.cssSelector("#transactionTable tbody tr");

    // ==========================================
    // Transaction date formatter
    // ==========================================

    private static final DateTimeFormatter
            TRANSACTION_DATE_FORMATTER =
                DateTimeFormatter
                    .ofPattern("MM-dd-uuuu", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT);

    // ==========================================
    // Constructor
    // ==========================================

    public AccountDetailsPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                    ConfigReader.getIntProperty("explicitWait")
                )
        );
    }

    // ==========================================
    // Account Details methods
    // ==========================================

    public String getPageHeading() {

        return getVisibleText(accountDetailsHeading);
    }

    public String getAccountNumber() {

        return getVisibleText(accountNumber);
    }

    public String getAccountType() {

        return getVisibleText(accountType);
    }

    public String getBalanceText() {

        return getVisibleText(accountBalance);
    }

    public String getAvailableBalanceText() {

        return getVisibleText(availableBalance);
    }

    public BigDecimal getBalance() {

        return CurrencyUtils.parseCurrency(
                getBalanceText()
        );
    }

    public BigDecimal getAvailableBalance() {

        return CurrencyUtils.parseCurrency(
                getAvailableBalanceText()
        );
    }

    public boolean areCurrencyFormatsValid() {

        return CurrencyUtils.isValidCurrencyFormat(
                    getBalanceText()
                )
                && CurrencyUtils.isValidCurrencyFormat(
                    getAvailableBalanceText()
                );
    }

    public AccountData getAccountData() {

        return new AccountData(
                getAccountNumber(),
                getBalance(),
                getAvailableBalance()
        );
    }

    // ==========================================
    // Account Activity methods
    // ==========================================

    public String getAccountActivityHeading() {

        return getVisibleText(accountActivityHeading);
    }

    public boolean isAccountActivitySectionDisplayed() {

        return waitFor(
                    ExpectedConditions.visibilityOfElementLocated(
                        accountActivityHeading
                    )
                ).isDisplayed()

                && waitFor(
                    ExpectedConditions.visibilityOfElementLocated(
                        activityPeriodDropdown
                    )
                ).isDisplayed()

                && waitFor(
                    ExpectedConditions.visibilityOfElementLocated(
                        transactionTypeDropdown
                    )
                ).isDisplayed()

                && waitFor(
                    ExpectedConditions.visibilityOfElementLocated(
                        goButton
                    )
                ).isDisplayed();
    }

    // ==========================================
    // Activity dropdown methods
    // ==========================================

    public List<String> getActivityPeriodOptions() {

        return getDropdownOptions(
                activityPeriodDropdown
        );
    }

    public List<String> getTransactionTypeOptions() {

        return getDropdownOptions(
                transactionTypeDropdown
        );
    }

    public String getSelectedActivityPeriod() {

        return getSelect(activityPeriodDropdown)
                .getFirstSelectedOption()
                .getText()
                .trim();
    }

    public String getSelectedTransactionType() {

        return getSelect(transactionTypeDropdown)
                .getFirstSelectedOption()
                .getText()
                .trim();
    }

    public void selectActivityPeriod(String period) {

        waitFor(
                ExpectedConditions.elementToBeClickable(
                        activityPeriodDropdown
                )
        );

        getSelect(activityPeriodDropdown)
                .selectByVisibleText(period);
    }

    public void selectTransactionType(String type) {

        waitFor(
                ExpectedConditions.elementToBeClickable(
                        transactionTypeDropdown
                )
        );

        getSelect(transactionTypeDropdown)
                .selectByVisibleText(type);
    }

    public void clickGo() {

        waitFor(
                ExpectedConditions.elementToBeClickable(
                        goButton
                )
        ).click();

        EnvironmentValidator
                .validateApplicationAvailability(driver);
    }

    public void filterTransactions(
            String period,
            String type) {

        selectActivityPeriod(period);

        selectTransactionType(type);

        clickGo();
    }

    // ==========================================
    // No transactions methods
    // ==========================================

    public boolean isNoTransactionsMessageDisplayed() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return driver.findElements(noTransactionsMessage)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public String getNoTransactionsMessage() {

        return getVisibleText(noTransactionsMessage);
    }

    // ==========================================
    // Transaction table methods
    // ==========================================

    public boolean isTransactionTableDisplayed() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        return driver.findElements(transactionTable)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public List<String> getTransactionColumnHeaders() {

        List<WebElement> headers = waitFor(
                ExpectedConditions
                    .visibilityOfAllElementsLocatedBy(
                        transactionColumnHeaders
                    )
        );

        return headers.stream()
                .map(header -> header.getText().trim())
                .toList();
    }

    // ==========================================
    // Retrieve all displayed transactions
    // ==========================================

    public List<TransactionData> getAllTransactions() {

        return waitFor(currentDriver -> {

            boolean tableVisible =
                    isTransactionTableDisplayed();

            boolean noTransactionsVisible =
                    isNoTransactionsMessageDisplayed();

            // Wait for an unambiguous result state
            if (tableVisible && noTransactionsVisible) {

                return null;
            }

            if (noTransactionsVisible) {

                return List.<TransactionData>of();
            }

            if (!tableVisible) {

                return null;
            }

            List<WebElement> rows =
                    currentDriver.findElements(
                            transactionRows
                    )
                    .stream()
                    .filter(WebElement::isDisplayed)
                    .toList();

            // Table is visible but AJAX data
            // may not have been populated yet
            if (rows.isEmpty()) {

                return null;
            }

            List<TransactionData> transactions =
                    new ArrayList<>();

            for (WebElement row : rows) {

                transactions.add(
                        extractTransactionData(row)
                );
            }

            return List.copyOf(transactions);
        });
    }

    // ==========================================
    // Open individual transaction details
    // ==========================================

    public void openTransactionDetails(String transactionId) {

        if (transactionId == null
                || !transactionId.matches("[0-9]+")) {

            throw new IllegalArgumentException(
                    "Transaction ID must be numeric"
            );
        }

        By transactionLink = By.cssSelector(
                "#transactionTable a[href='transaction.htm?id="
                + transactionId + "']"
        );

        waitFor(ExpectedConditions
                .elementToBeClickable(transactionLink))
                .click();

        TransactionDetailsPage transactionDetailsPage =
                new TransactionDetailsPage(driver);

        transactionDetailsPage
                .waitForTransactionDetails(transactionId);
    }

    public int getTransactionCount() {

        return getAllTransactions().size();
    }

    // ==========================================
    // Retrieve debit and credit transactions
    // ==========================================

    public List<TransactionData> getCreditTransactions() {

        return getAllTransactions()
                .stream()
                .filter(
                    TransactionData::isCreditTransaction
                )
                .toList();
    }

    public List<TransactionData> getDebitTransactions() {

        return getAllTransactions()
                .stream()
                .filter(
                    TransactionData::isDebitTransaction
                )
                .toList();
    }

    // ==========================================
    // Calculate transaction totals
    // ==========================================

    public BigDecimal getTotalCreditAmount() {

        return getAllTransactions()
                .stream()
                .map(TransactionData::getCreditAmount)
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );
    }

    public BigDecimal getTotalDebitAmount() {

        return getAllTransactions()
                .stream()
                .map(TransactionData::getDebitAmount)
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );
    }

    // ==========================================
    // Extract transaction data from a table row
    // ==========================================

    private TransactionData extractTransactionData(
            WebElement row) {

        List<WebElement> cells =
                row.findElements(By.tagName("td"));

        if (cells.size() != 4) {

            throw new IllegalStateException(
                    "Unexpected transaction column count: "
                    + cells.size()
            );
        }

        // Column 1: Transaction date
        String dateText =
                cells.get(0).getText().trim();

        LocalDate transactionDate =
                LocalDate.parse(
                    dateText,
                    TRANSACTION_DATE_FORMATTER
                );

        // Column 2: Description and transaction ID
        WebElement transactionLink =
                cells.get(1)
                     .findElement(By.tagName("a"));

        String description =
                transactionLink.getText().trim();

        String transactionUrl =
                transactionLink.getAttribute("href");

        String transactionId =
                extractTransactionId(transactionUrl);

        // Column 3: Debit amount
        String debitText =
                cells.get(2).getText().trim();

        BigDecimal debitAmount =
                parseTransactionAmount(debitText);

        // Column 4: Credit amount
        String creditText =
                cells.get(3).getText().trim();

        BigDecimal creditAmount =
                parseTransactionAmount(creditText);

        return new TransactionData(
                transactionId,
                transactionDate,
                description,
                debitAmount,
                creditAmount
        );
    }

    // ==========================================
    // Extract transaction ID from hyperlink
    // ==========================================

    private String extractTransactionId(
            String transactionUrl) {

        if (transactionUrl == null
                || transactionUrl.isBlank()) {

            throw new IllegalStateException(
                    "Transaction hyperlink is missing"
            );
        }

        URI uri = URI.create(transactionUrl);

        String query = uri.getQuery();

        if (query == null || query.isBlank()) {

            throw new IllegalStateException(
                    "Transaction URL has no query parameters: "
                    + transactionUrl
            );
        }

        for (String parameter : query.split("&")) {

            String[] keyValue =
                    parameter.split("=", 2);

            if (keyValue.length == 2
                    && "id".equals(keyValue[0])
                    && !keyValue[1].isBlank()) {

                return keyValue[1];
            }
        }

        throw new IllegalStateException(
                "Transaction ID is missing from URL: "
                + transactionUrl
        );
    }

    // ==========================================
    // Handle blank monetary cells
    // ==========================================

    private BigDecimal parseTransactionAmount(
            String amountText) {

        if (amountText.isBlank()) {

            return BigDecimal.ZERO;
        }

        return CurrencyUtils.parseCurrency(amountText);
    }

    // ==========================================
    // Existing synchronization helpers
    // ==========================================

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

    private Select getSelect(By locator) {

        return new Select(
                waitFor(
                    ExpectedConditions
                        .visibilityOfElementLocated(locator)
                )
        );
    }

    private List<String> getDropdownOptions(
            By locator) {

        return getSelect(locator)
                .getOptions()
                .stream()
                .map(option -> option.getText().trim())
                .toList();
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

                // Retry observation during the next poll
                return null;
            }
        });
    }
}
