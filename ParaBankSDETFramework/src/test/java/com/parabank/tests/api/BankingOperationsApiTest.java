package com.parabank.tests.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.parabank.api.BankApiService;
import com.parabank.base.BaseTest;
import com.parabank.utils.CustomerProvisioningUtils;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class BankingOperationsApiTest extends BaseTest {

    private BankApiService bankApi;

    private long customerId;
    private long sourceAccountId;
    private long destinationAccountId;

    private static final int SAVINGS_ACCOUNT_TYPE = 1;

    private static final BigDecimal OPENING_DEPOSIT =
            new BigDecimal("100.00");

    private static final BigDecimal TRANSFER_AMOUNT =
            new BigDecimal("50.00");

    @BeforeMethod(alwaysRun = true)
    public void initializeApiTests() {

        bankApi = new BankApiService();

        CustomerProvisioningUtils.ProvisionedCustomer provisioned =
                CustomerProvisioningUtils
                    .provisionCustomerWithTwoAccounts(driver);

        sourceAccountId = Long.parseLong(
                provisioned.getSourceAccountNumber());

        destinationAccountId = Long.parseLong(
                provisioned.getDestinationAccountNumber());

        Response response =
                bankApi.getAccount(sourceAccountId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        customerId = response.jsonPath()
                .getLong("customerId");

        Assert.assertTrue(customerId > 0);

        System.out.println("Customer ID: " + customerId);

        System.out.println(
                "Source account: " + sourceAccountId);

        System.out.println(
                "Destination account: " + destinationAccountId);
    }

    @Test(
        description = "TC_API_005 - Create savings account through API",
        groups = {
            "api",
            "regression",
            "positive",
            "financial",
            "credential-independent"
        }
    )
    public void verifyCreateSavingsAccount() {

        List<Map<String, Object>> accountsBefore =
                getCustomerAccounts();

        BigDecimal sourceBalanceBefore =
                getAccountBalance(sourceAccountId);

        BigDecimal destinationBalanceBefore =
                getAccountBalance(destinationAccountId);

        BigDecimal totalBefore =
                calculateTotalBalance(accountsBefore);

        Assert.assertTrue(
                sourceBalanceBefore.compareTo(OPENING_DEPOSIT) >= 0,
                "Insufficient funds for account creation test");

        // Create a new savings account through POST API.

        Response response = bankApi.createAccount(
                customerId,
                SAVINGS_ACCOUNT_TYPE,
                sourceAccountId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        long newAccountId =
                response.jsonPath().getLong("id");

        Assert.assertTrue(
                newAccountId > 0,
                "New account ID must be positive");

        Assert.assertEquals(
                response.jsonPath().getLong("customerId"),
                customerId);

        Assert.assertEquals(
                response.jsonPath().getString("type"),
                "SAVINGS");

        Assert.assertTrue(
                accountsBefore.stream().noneMatch(
                    account ->
                        ((Number) account.get("id"))
                            .longValue() == newAccountId),
                "Account ID must be newly generated");

        System.out.println(
                "Created account: " + newAccountId);

        System.out.println(
                "POST response balance: "
                + response.jsonPath().get("balance"));

        // Retrieve persisted account details.

        Response accountResponse =
                bankApi.getAccount(newAccountId);

        accountResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        Assert.assertEquals(
                accountResponse.jsonPath().getLong("id"),
                newAccountId);

        Assert.assertEquals(
                accountResponse.jsonPath().getLong("customerId"),
                customerId);

        Assert.assertEquals(
                accountResponse.jsonPath().getString("type"),
                "SAVINGS");

        BigDecimal newAccountBalance = new BigDecimal(
                accountResponse.jsonPath()
                    .get("balance").toString());

        assertAmountEquals(
                newAccountBalance,
                OPENING_DEPOSIT,
                "New account opening balance mismatch");

        BigDecimal sourceBalanceAfter =
                getAccountBalance(sourceAccountId);

        assertAmountEquals(
                sourceBalanceAfter,
                sourceBalanceBefore.subtract(OPENING_DEPOSIT),
                "Opening deposit deduction mismatch");

        assertAmountEquals(
                getAccountBalance(destinationAccountId),
                destinationBalanceBefore,
                "Unrelated account balance changed");

        List<Map<String, Object>> accountsAfter =
                getCustomerAccounts();

        Assert.assertEquals(
                accountsAfter.size(),
                accountsBefore.size() + 1,
                "Expected exactly one new account");

        Assert.assertTrue(
                accountsAfter.stream().anyMatch(
                    account ->
                        ((Number) account.get("id"))
                            .longValue() == newAccountId),
                "New account missing from customer accounts");

        BigDecimal totalAfter =
                calculateTotalBalance(accountsAfter);

        assertAmountEquals(
                totalAfter,
                totalBefore,
                "Total balance changed after account creation");

        System.out.println(
                "Source balance before: " + sourceBalanceBefore);

        System.out.println(
                "Source balance after: " + sourceBalanceAfter);

        System.out.println(
                "New account balance: " + newAccountBalance);

        System.out.println("Total before: " + totalBefore);
        System.out.println("Total after: " + totalAfter);

        System.out.println(
                "TC_API_005 - Create savings account: PASSED");
    }

    @Test(
        description = "TC_API_006 - Transfer funds through API",
        groups = {
            "api",
            "regression",
            "positive",
            "financial",
            "credential-independent"
        }
    )
    public void verifyFundTransfer() {

        BigDecimal sourceBalanceBefore =
                getAccountBalance(sourceAccountId);

        BigDecimal destinationBalanceBefore =
                getAccountBalance(destinationAccountId);

        BigDecimal totalBefore =
                calculateTotalBalance(getCustomerAccounts());

        List<Map<String, Object>> sourceTransactionsBefore =
                getTransactions(sourceAccountId);

        List<Map<String, Object>> destinationTransactionsBefore =
                getTransactions(destinationAccountId);

        Assert.assertTrue(
                sourceBalanceBefore.compareTo(TRANSFER_AMOUNT) >= 0,
                "Insufficient funds for transfer test");

        // Execute fund transfer through POST API.

        Response response = bankApi.transferFunds(
                sourceAccountId,
                destinationAccountId,
                TRANSFER_AMOUNT);

        response.then().statusCode(200);

        // Response body is plain text despite JSON content type.

        String expectedMessage =
                "Successfully transferred $"
                + TRANSFER_AMOUNT.toPlainString()
                + " from account #" + sourceAccountId
                + " to account #" + destinationAccountId;

        Assert.assertEquals(
                response.asString().trim(),
                expectedMessage,
                "Transfer confirmation mismatch");

        BigDecimal sourceBalanceAfter =
                getAccountBalance(sourceAccountId);

        BigDecimal destinationBalanceAfter =
                getAccountBalance(destinationAccountId);

        assertAmountEquals(
                sourceBalanceAfter,
                sourceBalanceBefore.subtract(TRANSFER_AMOUNT),
                "Source account debit mismatch");

        assertAmountEquals(
                destinationBalanceAfter,
                destinationBalanceBefore.add(TRANSFER_AMOUNT),
                "Destination account credit mismatch");

        BigDecimal totalAfter =
                calculateTotalBalance(getCustomerAccounts());

        assertAmountEquals(
                totalAfter,
                totalBefore,
                "Total balance changed after transfer");

        // Verify debit and credit transaction entries.

        List<Map<String, Object>> sourceTransactionsAfter =
                getTransactions(sourceAccountId);

        List<Map<String, Object>> destinationTransactionsAfter =
                getTransactions(destinationAccountId);

        assertNewTransaction(
                sourceTransactionsBefore,
                sourceTransactionsAfter,
                sourceAccountId,
                "Debit",
                "Funds Transfer Sent",
                TRANSFER_AMOUNT);

        assertNewTransaction(
                destinationTransactionsBefore,
                destinationTransactionsAfter,
                destinationAccountId,
                "Credit",
                "Funds Transfer Received",
                TRANSFER_AMOUNT);

        System.out.println(
                "Transferred amount: " + TRANSFER_AMOUNT);

        System.out.println(
                "Source balance before: " + sourceBalanceBefore);

        System.out.println(
                "Source balance after: " + sourceBalanceAfter);

        System.out.println(
                "Destination balance before: "
                + destinationBalanceBefore);

        System.out.println(
                "Destination balance after: "
                + destinationBalanceAfter);

        System.out.println("Total before: " + totalBefore);
        System.out.println("Total after: " + totalAfter);

        System.out.println(
                "TC_API_006 - Fund transfer: PASSED");
    }

    private BigDecimal getAccountBalance(long accountId) {

        Response response = bankApi.getAccount(accountId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        Assert.assertEquals(
                response.jsonPath().getLong("id"),
                accountId);

        return new BigDecimal(
                response.jsonPath()
                    .get("balance").toString());
    }

    private List<Map<String, Object>> getCustomerAccounts() {

        Response response =
                bankApi.getCustomerAccounts(customerId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        return response.jsonPath().getList("$");
    }

    private List<Map<String, Object>> getTransactions(
            long accountId) {

        Response response =
                bankApi.getAccountTransactions(accountId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        return response.jsonPath().getList("$");
    }

    private BigDecimal calculateTotalBalance(
            List<Map<String, Object>> accounts) {

        return accounts.stream()
                .map(account ->
                    new BigDecimal(
                        account.get("balance").toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void assertNewTransaction(
            List<Map<String, Object>> before,
            List<Map<String, Object>> after,
            long accountId,
            String expectedType,
            String expectedDescription,
            BigDecimal expectedAmount) {

        Assert.assertEquals(
                after.size(),
                before.size() + 1,
                "Expected exactly one new transaction");

        Set<Long> previousIds = before.stream()
                .map(transaction ->
                    ((Number) transaction.get("id")).longValue())
                .collect(Collectors.toSet());

        Set<Long> currentIds = after.stream()
                .map(transaction ->
                    ((Number) transaction.get("id")).longValue())
                .collect(Collectors.toSet());

        Assert.assertEquals(
                currentIds.size(),
                after.size(),
                "Duplicate transaction IDs detected");

        Assert.assertTrue(
                currentIds.containsAll(previousIds),
                "Existing transaction IDs are missing");

        List<Map<String, Object>> newTransactions =
                after.stream()
                    .filter(transaction ->
                        !previousIds.contains(
                            ((Number) transaction.get("id"))
                                .longValue()))
                    .toList();

        Assert.assertEquals(
                newTransactions.size(),
                1,
                "Expected one newly generated transaction");

        Map<String, Object> transaction =
                newTransactions.get(0);

        Assert.assertTrue(
                ((Number) transaction.get("id")).longValue() > 0);

        Assert.assertEquals(
                ((Number) transaction.get("accountId")).longValue(),
                accountId);

        Assert.assertEquals(
                transaction.get("type"),
                expectedType);

        Assert.assertEquals(
                transaction.get("description"),
                expectedDescription);

        assertAmountEquals(
                new BigDecimal(
                    transaction.get("amount").toString()),
                expectedAmount,
                "Transaction amount mismatch");

        System.out.println(
                "Verified " + expectedType
                + " transaction: " + transaction.get("id"));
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