package com.parabank.pages;

import java.math.BigDecimal;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;
import com.parabank.utils.EnvironmentValidator;

public class RequestLoanPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By requestLoanLink =
            By.linkText("Request Loan");

    private final By loanForm =
            By.id("requestLoanForm");

    private final By pageHeading =
            By.cssSelector("#requestLoanForm h1.title");

    private final By loanAmount =
            By.id("amount");

    private final By downPayment =
            By.id("downPayment");

    private final By fundingAccount =
            By.id("fromAccountId");

    private final By applyButton =
            By.cssSelector(
                "#requestLoanForm input[value='Apply Now']");

    private final By resultContainer =
            By.id("requestLoanResult");

    private final By resultHeading =
            By.cssSelector("#requestLoanResult h1.title");

    private final By loanProvider =
            By.id("loanProviderName");

    private final By responseDate =
            By.id("responseDate");

    private final By loanStatus =
            By.id("loanStatus");

    private final By approvedContainer =
            By.id("loanRequestApproved");

    private final By deniedContainer =
            By.id("loanRequestDenied");

    private final By approvalMessage =
            By.cssSelector("#loanRequestApproved p:first-child");

    private final By denialMessage =
            By.cssSelector("#loanRequestDenied p.error");

    private final By newAccountId =
            By.id("newAccountId");

    private final By errorContainer =
            By.id("requestLoanError");

    public enum LoanOutcome {
        APPROVED,
        DENIED,
        ERROR
    }

    public RequestLoanPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                    ConfigReader.getIntProperty("explicitWait")));
    }

    public void openRequestLoanPage() {

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        wait.until(ExpectedConditions.elementToBeClickable(
                requestLoanLink)).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                loanForm));

        wait.until(d -> !new Select(
                d.findElement(fundingAccount))
                .getOptions().isEmpty());
    }

    public String getPageHeading() {

        return getText(pageHeading);
    }

    public boolean areFormControlsDisplayed() {

        return isDisplayed(loanForm)
                && isDisplayed(loanAmount)
                && isDisplayed(downPayment)
                && isDisplayed(fundingAccount)
                && isDisplayed(applyButton);
    }

    public boolean isApplyButtonEnabled() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        applyButton)).isEnabled();
    }

    public void enterLoanAmount(BigDecimal amount) {

        enterValue(loanAmount, amount.toPlainString());
    }

    public void enterDownPayment(BigDecimal amount) {

        enterValue(downPayment, amount.toPlainString());
    }

    public void selectFundingAccount(String accountNumber) {

        WebElement dropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        fundingAccount));

        new Select(dropdown).selectByValue(accountNumber);
    }

    public String getSelectedFundingAccount() {

        return new Select(driver.findElement(fundingAccount))
                .getFirstSelectedOption()
                .getAttribute("value");
    }

    public LoanOutcome applyForLoan(
            BigDecimal amount,
            BigDecimal payment,
            String accountNumber) {

        enterLoanAmount(amount);
        enterDownPayment(payment);
        selectFundingAccount(accountNumber);

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        wait.until(ExpectedConditions.elementToBeClickable(
                applyButton)).click();

        return wait.until(d -> {

            EnvironmentValidator
                    .validateApplicationAvailability(d);

            if (isDisplayed(loanForm)) {
                return null;
            }

            if (isDisplayed(errorContainer)) {
                return LoanOutcome.ERROR;
            }

            if (isDisplayed(resultContainer)) {

                String status =
                        d.findElement(loanStatus).getText().trim();

                if ("Approved".equals(status)
                        && isDisplayed(approvedContainer)
                        && !getText(newAccountId).isBlank()) {

                    return LoanOutcome.APPROVED;
                }

                if ("Denied".equals(status)
                        && isDisplayed(deniedContainer)) {

                    return LoanOutcome.DENIED;
                }
            }

            return null;
        });
    }

    public String getResultHeading() {

        return getText(resultHeading);
    }

    public String getLoanProvider() {

        return getText(loanProvider);
    }

    public String getResponseDate() {

        return getText(responseDate);
    }

    public String getLoanStatus() {

        return getText(loanStatus);
    }

    public String getApprovalMessage() {

        return getText(approvalMessage);
    }

    public String getDenialMessage() {

        return getText(denialMessage);
    }

    public String getNewAccountNumber() {

        return getText(newAccountId);
    }

    public boolean isApprovalDisplayed() {

        return isDisplayed(approvedContainer);
    }

    public boolean isDenialDisplayed() {

        return isDisplayed(deniedContainer);
    }

    public boolean isErrorDisplayed() {

        return isDisplayed(errorContainer);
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