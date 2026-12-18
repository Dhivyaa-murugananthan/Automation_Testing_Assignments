package com.parabank.tests.ui;

import java.math.BigDecimal;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.models.AccountData;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.RequestLoanPage;
import com.parabank.pages.RequestLoanPage.LoanOutcome;
import com.parabank.utils.CustomerProvisioningUtils;

public class RequestLoanTest extends BaseTest {

    private RequestLoanPage loanPage;
    private AccountsOverviewPage overviewPage;

    private AccountData fundingAccount;
    private List<AccountData> accountsBefore;

    private static final BigDecimal LOAN_AMOUNT =
            new BigDecimal("200.00");

    private static final BigDecimal DOWN_PAYMENT =
            new BigDecimal("100.00");

    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        CustomerProvisioningUtils
                .provisionNewCustomer(driver);

        overviewPage = new AccountsOverviewPage(driver);

        accountsBefore = overviewPage.getAllAccounts();

        fundingAccount = overviewPage.getFirstAccount();

        Assert.assertTrue(
                fundingAccount.getAvailableAmount()
                        .compareTo(DOWN_PAYMENT) >= 0,
                "Funding account has insufficient test funds");

        loanPage = new RequestLoanPage(driver);

        loanPage.openRequestLoanPage();

        System.out.println(
                "Funding account: "
                + fundingAccount.getAccountNumber());

        System.out.println(
                "Initial balance: "
                + fundingAccount.getBalance());
    }

    @Test(
        description = "TC_RL_001 - Verify loan application form",
        groups = {
            "request-loan",
            "regression",
            "positive",
            "credential-independent"
        }
    )
    public void verifyLoanApplicationForm() {

        Assert.assertEquals(
                loanPage.getPageHeading(),
                "Apply for a Loan");

        Assert.assertTrue(
                loanPage.areFormControlsDisplayed(),
                "Loan application controls are missing");

        Assert.assertTrue(
                loanPage.isApplyButtonEnabled(),
                "Apply Now button is disabled");

        Assert.assertEquals(
                loanPage.getSelectedFundingAccount(),
                fundingAccount.getAccountNumber());

        System.out.println(
                "TC_RL_001 - Loan application form: PASSED");
    }

    @Test(
        description = "TC_RL_002 - Verify valid loan approval",
        groups = {
            "request-loan",
            "regression",
            "positive",
            "credential-independent"
        }
    )
    public void verifyValidLoanApproval() {

        LoanOutcome outcome = loanPage.applyForLoan(
                LOAN_AMOUNT,
                DOWN_PAYMENT,
                fundingAccount.getAccountNumber());

        assertLoanApproval(outcome);

        System.out.println(
                "Loan provider: " + loanPage.getLoanProvider());

        System.out.println(
                "Loan status: " + loanPage.getLoanStatus());

        System.out.println(
                "New loan account: "
                + loanPage.getNewAccountNumber());

        System.out.println(
                "TC_RL_002 - Valid loan approval: PASSED");
    }

    @Test(
        description = "TC_RL_003 - Verify loan account and balances",
        groups = {
            "request-loan",
            "regression",
            "positive",
            "financial",
            "credential-independent"
        }
    )
    public void verifyLoanAccountAndBalanceChanges() {

        LoanOutcome outcome = loanPage.applyForLoan(
                LOAN_AMOUNT,
                DOWN_PAYMENT,
                fundingAccount.getAccountNumber());

        assertLoanApproval(outcome);

        String newAccountNumber =
                loanPage.getNewAccountNumber();

        overviewPage.openAccountsOverview();

        List<AccountData> accountsAfter =
                overviewPage.getAllAccounts();

        Assert.assertEquals(
                accountsAfter.size(),
                accountsBefore.size() + 1,
                "Approved loan must create one new account");

        Assert.assertTrue(
                accountsBefore.stream().noneMatch(
                    account -> account.getAccountNumber()
                        .equals(newAccountNumber)),
                "Loan account number must be new");

        AccountData updatedFundingAccount =
                findAccount(
                    accountsAfter,
                    fundingAccount.getAccountNumber());

        BigDecimal expectedFundingBalance =
                fundingAccount.getBalance()
                        .subtract(DOWN_PAYMENT);

        assertAmountEquals(
                updatedFundingAccount.getBalance(),
                expectedFundingBalance,
                "Down payment was not deducted correctly");

        AccountData newLoanAccount =
                findAccount(accountsAfter, newAccountNumber);

        assertAmountEquals(
                newLoanAccount.getBalance(),
                LOAN_AMOUNT,
                "Loan account balance is incorrect");

        overviewPage.openAccountDetails(newAccountNumber);

        AccountDetailsPage detailsPage =
                new AccountDetailsPage(driver);

        Assert.assertEquals(
                detailsPage.getAccountNumber(),
                newAccountNumber);

        Assert.assertEquals(
                detailsPage.getAccountType(),
                "LOAN",
                "New account must be of type LOAN");

        assertAmountEquals(
                detailsPage.getBalance(),
                LOAN_AMOUNT,
                "Loan account details balance is incorrect");

        System.out.println(
                "Funding balance before: "
                + fundingAccount.getBalance());

        System.out.println(
                "Funding balance after: "
                + updatedFundingAccount.getBalance());

        System.out.println(
                "Loan account: " + newAccountNumber);

        System.out.println(
                "Loan balance: " + newLoanAccount.getBalance());

        System.out.println(
                "TC_RL_003 - Loan account and balances: PASSED");
    }

    @Test(
        description = "TC_RL_004 - Verify insufficient funds denial",
        groups = {
            "request-loan",
            "regression",
            "negative",
            "financial",
            "credential-independent"
        }
    )
    public void verifyInsufficientDownPaymentFunds() {

        BigDecimal excessiveDownPayment =
                fundingAccount.getAvailableAmount()
                        .add(new BigDecimal("0.01"));

        BigDecimal requestedLoan =
                excessiveDownPayment.multiply(
                        new BigDecimal("4"));

        LoanOutcome outcome = loanPage.applyForLoan(
                requestedLoan,
                excessiveDownPayment,
                fundingAccount.getAccountNumber());

        Assert.assertEquals(
                outcome,
                LoanOutcome.DENIED,
                "Loan must be denied when down payment "
                + "exceeds available funds");

        Assert.assertEquals(
                loanPage.getResultHeading(),
                "Loan Request Processed");

        Assert.assertEquals(
                loanPage.getLoanStatus(),
                "Denied");

        Assert.assertTrue(
                loanPage.isDenialDisplayed());

        Assert.assertFalse(
                loanPage.isApprovalDisplayed());

        Assert.assertFalse(
                loanPage.getDenialMessage().isBlank(),
                "Denial reason must be displayed");

        System.out.println(
                "Denial reason: " + loanPage.getDenialMessage());

        overviewPage.openAccountsOverview();

        List<AccountData> accountsAfter =
                overviewPage.getAllAccounts();

        Assert.assertEquals(
                accountsAfter.size(),
                accountsBefore.size(),
                "Denied loan must not create a new account");

        for (AccountData before : accountsBefore) {

            AccountData after = findAccount(
                    accountsAfter,
                    before.getAccountNumber());

            assertAmountEquals(
                    after.getBalance(),
                    before.getBalance(),
                    "Denied loan changed account balance");

            assertAmountEquals(
                    after.getAvailableAmount(),
                    before.getAvailableAmount(),
                    "Denied loan changed available balance");
        }

        System.out.println(
                "Requested down payment: "
                + excessiveDownPayment);

        System.out.println(
                "TC_RL_004 - Insufficient funds denial: PASSED");
    }

    private void assertLoanApproval(LoanOutcome outcome) {

        Assert.assertEquals(
                outcome,
                LoanOutcome.APPROVED,
                "Expected loan approval");

        Assert.assertEquals(
                loanPage.getResultHeading(),
                "Loan Request Processed");

        Assert.assertEquals(
                loanPage.getLoanStatus(),
                "Approved");

        Assert.assertTrue(
                loanPage.isApprovalDisplayed());

        Assert.assertFalse(
                loanPage.isDenialDisplayed());

        Assert.assertEquals(
                loanPage.getApprovalMessage(),
                "Congratulations, your loan has been approved.");

        Assert.assertFalse(
                loanPage.getLoanProvider().isBlank(),
                "Loan provider is missing");

        Assert.assertFalse(
                loanPage.getResponseDate().isBlank(),
                "Loan response date is missing");

        Assert.assertTrue(
                loanPage.getNewAccountNumber().matches("\\d+"),
                "Invalid loan account number");
    }

    private AccountData findAccount(
            List<AccountData> accounts,
            String accountNumber) {

        return accounts.stream()
                .filter(account -> account.getAccountNumber()
                        .equals(accountNumber))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Account not found: " + accountNumber));
    }

    private void assertAmountEquals(
            BigDecimal actual,
            BigDecimal expected,
            String message) {

        Assert.assertEquals(
                actual.compareTo(expected),
                0,
                message + " | Expected: " + expected
                        + " | Actual: " + actual);
    }
}