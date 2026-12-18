package com.parabank.pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.utils.EnvironmentValidator;

public class FindTransactionsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By findTransactionsLink =
            By.linkText("Find Transactions");

    private final By formContainer =
            By.id("formContainer");

    private final By accountDropdown =
            By.id("accountId");

    private final By transactionIdInput =
            By.id("transactionId");

    private final By transactionDateInput =
            By.id("transactionDate");

    private final By amountInput =
            By.id("amount");

    private final By findByIdButton =
            By.id("findById");

    private final By findByDateButton =
            By.id("findByDate");

    private final By findByAmountButton =
            By.id("findByAmount");

    private final By resultContainer =
            By.id("resultContainer");

    private final By errorContainer =
            By.id("errorContainer");

    private final By resultHeading =
            By.cssSelector("#resultContainer h1.title");

    private final By resultRows =
            By.cssSelector("#transactionBody tr");

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("MM-dd-uuuu");

    public FindTransactionsPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                        ConfigReader.getIntProperty("explicitWait")));
    }

    public void openFindTransactionsPage() {

        EnvironmentValidator.validateApplicationAvailability(driver);

        wait.until(ExpectedConditions.elementToBeClickable(
                findTransactionsLink)).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                formContainer));

        wait.until(d -> !new Select(
                d.findElement(accountDropdown))
                .getOptions().isEmpty());
    }

    public void selectAccount(String accountNumber) {

        WebElement dropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        accountDropdown));

        new Select(dropdown).selectByValue(accountNumber);
    }

    private void enterValue(By locator, String value) {

        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator));

        element.clear();
        element.sendKeys(value);
    }

    public void findByTransactionId(String transactionId) {

        enterValue(transactionIdInput, transactionId);
        submitSearch(findByIdButton);
    }

    public void findByDate(LocalDate date) {

        enterValue(transactionDateInput,
                date.format(dateFormatter));

        submitSearch(findByDateButton);
    }

    public void findByAmount(BigDecimal amount) {

        enterValue(amountInput, amount.toPlainString());
        submitSearch(findByAmountButton);
    }

    private void submitSearch(By button) {

        wait.until(ExpectedConditions.elementToBeClickable(
                button)).click();

        wait.until(d -> {

            EnvironmentValidator.validateApplicationAvailability(d);

            return isDisplayed(resultContainer)
                    || isDisplayed(errorContainer);
        });

        if (isDisplayed(errorContainer)) {

            throw new IllegalStateException(
                    "Transaction search returned an application error: "
                    + driver.findElement(errorContainer).getText());
        }
    }

    private boolean isDisplayed(By locator) {

        return driver.findElements(locator)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public String getResultHeading() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        resultHeading)).getText().trim();
    }

    public int getResultCount() {

        return driver.findElements(resultRows).size();
    }

    public List<String> getResultTransactionIds() {

        return driver.findElements(resultRows)
                .stream()
                .map(row -> row.findElement(
                        By.cssSelector("td a")))
                .map(link -> link.getAttribute("href"))
                .map(href -> href.substring(
                        href.lastIndexOf("id=") + 3))
                .toList();
    }

    public boolean containsTransaction(String transactionId) {

        return getResultTransactionIds()
                .contains(transactionId);
    }

    public List<String> getResultDates() {

        return driver.findElements(resultRows)
                .stream()
                .map(row -> row.findElements(By.tagName("td"))
                        .get(0).getText().trim())
                .toList();
    }

    public List<BigDecimal> getResultAmounts() {

        return driver.findElements(resultRows)
                .stream()
                .map(row -> {

                    List<WebElement> cells =
                            row.findElements(By.tagName("td"));

                    String debit = cells.get(2).getText().trim();
                    String credit = cells.get(3).getText().trim();

                    String amount = debit.isEmpty()
                            ? credit : debit;

                    return new BigDecimal(
                            amount.replace("$", "")
                                  .replace(",", ""));
                })
                .toList();
    }
}