package com.parabank.tests.ui;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.models.TransactionData;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.FindTransactionsPage;
import com.parabank.utils.CustomerProvisioningUtils;

public class FindTransactionsTest extends BaseTest {

    private FindTransactionsPage findTransactionsPage;

    private String accountNumber;

    private TransactionData expectedTransaction;

    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        CustomerProvisioningUtils.ProvisionedCustomer provisioned =
                CustomerProvisioningUtils
                        .provisionCustomerWithTwoAccounts(driver);

        accountNumber =
                provisioned.getDestinationAccountNumber();

        AccountsOverviewPage overviewPage =
                new AccountsOverviewPage(driver);

        overviewPage.openAccountDetails(accountNumber);

        AccountDetailsPage detailsPage =
                new AccountDetailsPage(driver);

        List<TransactionData> transactions =
                detailsPage.getAllTransactions();

        Assert.assertFalse(
                transactions.isEmpty(),
                "Provisioned account must contain an initial transaction");

        expectedTransaction = transactions.get(0);

        findTransactionsPage =
                new FindTransactionsPage(driver);

        findTransactionsPage.openFindTransactionsPage();

        findTransactionsPage.selectAccount(accountNumber);

        System.out.println("Search account: " + accountNumber);

        System.out.println("Expected transaction ID: "
                + expectedTransaction.getTransactionId());
    }

    @Test(
        description = "TC_FT_001 - Find transaction by ID",
        groups = {
            "find-transactions",
            "regression",
            "positive",
            "credential-independent"
        }
    )
    public void verifyFindTransactionById() {

        String transactionId =
                expectedTransaction.getTransactionId();

        findTransactionsPage.findByTransactionId(transactionId);

        assertResultsPage();

        Assert.assertEquals(
                findTransactionsPage.getResultCount(),
                1,
                "Transaction ID search must return one result");

        Assert.assertTrue(
                findTransactionsPage.containsTransaction(transactionId),
                "Expected transaction was not found");

        System.out.println(
                "TC_FT_001 - Find transaction by ID: PASSED");
    }

    @Test(
        description = "TC_FT_002 - Find transaction by date",
        groups = {
            "find-transactions",
            "regression",
            "positive",
            "credential-independent"
        }
    )
    public void verifyFindTransactionByDate() {

        findTransactionsPage.findByDate(
                expectedTransaction.getTransactionDate());

        assertResultsPage();

        Assert.assertTrue(
                findTransactionsPage.containsTransaction(
                        expectedTransaction.getTransactionId()),
                "Expected transaction was not found");

        String expectedDate =
                expectedTransaction.getTransactionDate()
                        .format(DateTimeFormatter.ofPattern(
                                "MM-dd-uuuu"));

        for (String actualDate :
                findTransactionsPage.getResultDates()) {

            Assert.assertEquals(
                    actualDate,
                    expectedDate,
                    "Search result contains an incorrect date");
        }

        System.out.println("Search date: " + expectedDate);

        System.out.println(
                "TC_FT_002 - Find transaction by date: PASSED");
    }

    @Test(
        description = "TC_FT_003 - Find transaction by amount",
        groups = {
            "find-transactions",
            "regression",
            "positive",
            "credential-independent"
        }
    )
    public void verifyFindTransactionByAmount() {

        BigDecimal expectedAmount =
                expectedTransaction.getCreditAmount();

        Assert.assertTrue(
                expectedAmount.signum() > 0,
                "Initial credit amount must be positive");

        findTransactionsPage.findByAmount(expectedAmount);

        assertResultsPage();

        Assert.assertTrue(
                findTransactionsPage.containsTransaction(
                        expectedTransaction.getTransactionId()),
                "Expected transaction was not found");

        for (BigDecimal actualAmount :
                findTransactionsPage.getResultAmounts()) {

            Assert.assertEquals(
                    actualAmount.compareTo(expectedAmount),
                    0,
                    "Search result contains an incorrect amount");
        }

        System.out.println("Search amount: " + expectedAmount);

        System.out.println(
                "TC_FT_003 - Find transaction by amount: PASSED");
    }

    @Test(
        description = "TC_FT_004 - Search nonexistent transaction",
        groups = {
            "find-transactions",
            "regression",
            "negative",
            "credential-independent"
        }
    )
    public void verifyNonexistentTransaction() {

        String nonexistentId = "2147483647";

        findTransactionsPage.findByTransactionId(nonexistentId);

        assertResultsPage();

        Assert.assertEquals(
                findTransactionsPage.getResultCount(),
                0,
                "Nonexistent transaction must return no results");

        System.out.println("Search ID: " + nonexistentId);

        System.out.println(
                "TC_FT_004 - Search nonexistent transaction: PASSED");
    }

    private void assertResultsPage() {

        Assert.assertEquals(
                findTransactionsPage.getResultHeading(),
                "Transaction Results",
                "Incorrect search result heading");
    }
}