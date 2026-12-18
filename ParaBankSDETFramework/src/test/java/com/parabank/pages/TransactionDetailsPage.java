
package com.parabank.pages;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.EnvironmentValidator;

public class TransactionDetailsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==========================================
    // DATE FORMAT
    // ==========================================

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter
                    .ofPattern("MM-dd-uuuu", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT);

    // ==========================================
    // PAGE LOCATORS
    // ==========================================

    private final By pageHeading =
            By.cssSelector("#rightPanel h1.title");

    private final By transactionDetailsTable =
            By.cssSelector("#rightPanel table");

    // ==========================================
    // TRANSACTION FIELD LOCATORS
    // ==========================================

    private final By transactionId =
            fieldValueLocator("Transaction ID:");

    private final By transactionDate =
            fieldValueLocator("Date:");

    private final By transactionDescription =
            fieldValueLocator("Description:");

    private final By transactionType =
            fieldValueLocator("Type:");

    private final By transactionAmount =
            fieldValueLocator("Amount:");

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public TransactionDetailsPage(WebDriver driver) {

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
    // PAGE VALIDATION
    // ==========================================

    public String getPageHeading() {

        return getVisibleText(pageHeading);
    }

    public boolean isTransactionDetailsDisplayed() {

        return waitFor(d -> {

            if (!isVisible(pageHeading)
                    || !isVisible(transactionDetailsTable)) {

                return false;
            }

            String heading = d.findElement(pageHeading)
                    .getText()
                    .strip();

            if (!"Transaction Details".equals(heading)) {
                return false;
            }

            List<By> requiredFields = List.of(
                    transactionId,
                    transactionDate,
                    transactionDescription,
                    transactionType,
                    transactionAmount
            );

            return requiredFields.stream()
                    .allMatch(this::hasVisibleNonBlankText);
        });
    }

    public void waitForTransactionDetails(
            String expectedTransactionId) {

        validateTransactionId(expectedTransactionId);

        waitFor(d -> {

            URI currentUri = URI.create(
                    d.getCurrentUrl());

            String path = currentUri.getPath();
            String query = currentUri.getQuery();

            if (path == null
                    || !path.endsWith("/transaction.htm")
                    || !("id=" + expectedTransactionId)
                            .equals(query)) {

                return false;
            }

            if (!isVisible(pageHeading)
                    || !isVisible(transactionDetailsTable)
                    || !hasVisibleNonBlankText(transactionId)) {

                return false;
            }

            String heading = d.findElement(pageHeading)
                    .getText()
                    .strip();

            String displayedId = d.findElement(transactionId)
                    .getText()
                    .strip();

            return "Transaction Details".equals(heading)
                    && expectedTransactionId.equals(displayedId);
        });

        isTransactionDetailsDisplayed();
    }

    // ==========================================
    // TRANSACTION IDENTIFICATION
    // ==========================================

    public String getTransactionId() {

        return getVisibleText(transactionId);
    }

    public boolean isTransactionIdNumeric() {

        return getTransactionId()
                .matches("[0-9]+");
    }

    // ==========================================
    // TRANSACTION DATE
    // ==========================================

    public String getTransactionDateText() {

        return getVisibleText(transactionDate);
    }

    public LocalDate getTransactionDate() {

        return LocalDate.parse(
                getTransactionDateText(),
                DATE_FORMATTER
        );
    }

    // ==========================================
    // TRANSACTION DESCRIPTION
    // ==========================================

    public String getDescription() {

        return getVisibleText(transactionDescription);
    }

    // ==========================================
    // TRANSACTION TYPE
    // ==========================================

    public String getTransactionType() {

        return getVisibleText(transactionType);
    }

    public boolean isDebitTransaction() {

        return "Debit".equals(getTransactionType());
    }

    public boolean isCreditTransaction() {

        return "Credit".equals(getTransactionType());
    }

    public boolean isTransactionTypeValid() {

        String type = getTransactionType();

        return "Debit".equals(type)
                || "Credit".equals(type);
    }

    // ==========================================
    // TRANSACTION AMOUNT
    // ==========================================

    public String getAmountText() {

        return getVisibleText(transactionAmount);
    }

    public BigDecimal getAmount() {

        return CurrencyUtils.parseCurrency(
                getAmountText()
        );
    }

    public boolean isCurrencyFormatValid() {

        return CurrencyUtils.isValidCurrencyFormat(
                getAmountText()
        );
    }

    // ==========================================
    // PRIVATE LOCATOR HELPER
    // ==========================================

    private static By fieldValueLocator(String label) {

        return By.xpath(
                "//div[@id='rightPanel']//table//tr"
                + "[td/b[normalize-space()='"
                + label
                + "']]/td[2]"
        );
    }

    // ==========================================
    // PRIVATE VALIDATION HELPERS
    // ==========================================

    private void validateTransactionId(
            String expectedTransactionId) {

        if (expectedTransactionId == null
                || !expectedTransactionId.matches("[0-9]+")) {

            throw new IllegalArgumentException(
                    "Transaction ID must be numeric"
            );
        }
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

    private boolean hasVisibleNonBlankText(By locator) {

        List<WebElement> elements =
                driver.findElements(locator);

        return elements.stream()
                .anyMatch(element ->
                        element.isDisplayed()
                        && !element.getText().isBlank());
    }

    private String getVisibleText(By locator) {

        return waitFor(d -> {

            WebElement element =
                    d.findElement(locator);

            if (!element.isDisplayed()) {
                return null;
            }

            String text = element.getText().strip();

            return text.isEmpty()
                    ? null
                    : text;
        });
    }

    // ==========================================
    // ENVIRONMENT-AWARE EXPLICIT WAIT
    // ==========================================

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
