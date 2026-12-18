package com.parabank.tests.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.parabank.api.BankApiService;
import com.parabank.base.BaseTest;
import com.parabank.models.AccountData;
import com.parabank.models.CustomerData;
import com.parabank.pages.RequestLoanPage;
import com.parabank.pages.RequestLoanPage.LoanOutcome;
import com.parabank.utils.CustomerProvisioningUtils;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class AccountsApiTest extends BaseTest {

    private BankApiService bankApi;

    private CustomerData customer;

    private AccountData sourceAccount;
    private AccountData destinationAccount;

    private long customerId;
    private long sourceAccountId;
    private long destinationAccountId;

    @BeforeMethod(alwaysRun = true)
    public void initializeApiTests() {

        bankApi = new BankApiService();

        CustomerProvisioningUtils.ProvisionedCustomer provisioned =
                CustomerProvisioningUtils
                    .provisionCustomerWithTwoAccounts(driver);

        customer = provisioned.customer();

        sourceAccount = provisioned.sourceAccount();
        destinationAccount = provisioned.destinationAccount();

        sourceAccountId = Long.parseLong(
                sourceAccount.getAccountNumber());

        destinationAccountId = Long.parseLong(
                destinationAccount.getAccountNumber());

        // Retrieve customer ID dynamically from the account API.

        Response accountResponse =
                bankApi.getAccount(sourceAccountId);

        accountResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        customerId = accountResponse.jsonPath()
                .getLong("customerId");

        Assert.assertTrue(
                customerId > 0,
                "Customer ID must be positive");

        System.out.println("Customer ID: " + customerId);
        System.out.println("Source account: " + sourceAccountId);
        System.out.println(
                "Destination account: " + destinationAccountId);
    }

    @Test(
        description = "TC_API_001 - Retrieve customer information",
        groups = {
            "api", "regression", "positive",
            "credential-independent"
        }
    )
    public void verifyCustomerInformation() {

        Response response = bankApi.getCustomer(customerId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        Assert.assertEquals(
                response.jsonPath().getLong("id"),
                customerId);

        Assert.assertEquals(
                response.jsonPath().getString("firstName"),
                customer.getFirstName());

        Assert.assertEquals(
                response.jsonPath().getString("lastName"),
                customer.getLastName());

        Assert.assertEquals(
                response.jsonPath().getString("address.street"),
                customer.getAddress());

        Assert.assertEquals(
                response.jsonPath().getString("address.city"),
                customer.getCity());

        Assert.assertEquals(
                response.jsonPath().getString("address.state"),
                customer.getState());

        Assert.assertEquals(
                response.jsonPath().getString("address.zipCode"),
                customer.getZipCode());

        Assert.assertEquals(
                response.jsonPath().getString("phoneNumber"),
                customer.getPhoneNumber());

        System.out.println(
                "TC_API_001 - Customer information: PASSED");
    }

    @Test(
        description = "TC_API_002 - Retrieve customer accounts",
        groups = {
            "api", "regression", "positive",
            "credential-independent"
        }
    )
    public void verifyCustomerAccounts() {

        Response response =
                bankApi.getCustomerAccounts(customerId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        List<Map<String, Object>> accounts =
                response.jsonPath().getList("$");

        Assert.assertEquals(
                accounts.size(),
                2,
                "Expected two customer accounts");

        List<Long> accountIds = accounts.stream()
                .map(account ->
                    ((Number) account.get("id")).longValue())
                .toList();

        Assert.assertTrue(
                accountIds.contains(sourceAccountId));

        Assert.assertTrue(
                accountIds.contains(destinationAccountId));

        for (Map<String, Object> account : accounts) {

            Assert.assertEquals(
                    ((Number) account.get("customerId")).longValue(),
                    customerId);

            Assert.assertNotNull(
                    account.get("balance"));

            Assert.assertNotNull(
                    account.get("type"));
        }

        System.out.println(
                "TC_API_002 - Customer accounts: PASSED");
    }

    @Test(
        description = "TC_API_003 - Retrieve account details",
        groups = {
            "api", "regression", "positive",
            "credential-independent"
        }
    )
    public void verifyAccountDetails() {

        Response response =
                bankApi.getAccount(destinationAccountId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        Assert.assertEquals(
                response.jsonPath().getLong("id"),
                destinationAccountId);

        Assert.assertEquals(
                response.jsonPath().getLong("customerId"),
                customerId);

        Assert.assertEquals(
                response.jsonPath().getString("type"),
                "SAVINGS");

        BigDecimal apiBalance = new BigDecimal(
                response.jsonPath()
                    .get("balance").toString());

        assertAmountEquals(
                apiBalance,
                destinationAccount.getBalance(),
                "Account balance mismatch");

        System.out.println("API balance: " + apiBalance);

        System.out.println(
                "TC_API_003 - Account details: PASSED");
    }

    @Test(
        description = "TC_API_004 - Retrieve account transactions",
        groups = {
            "api", "regression", "positive",
            "financial", "credential-independent"
        }
    )
    public void verifyAccountTransactions() {

        Response response =
                bankApi.getAccountTransactions(
                        destinationAccountId);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        List<Map<String, Object>> transactions =
                response.jsonPath().getList("$");

        Assert.assertEquals(
                transactions.size(),
                1,
                "Expected initial savings deposit transaction");

        Map<String, Object> transaction =
                transactions.get(0);

        Assert.assertTrue(
                ((Number) transaction.get("id")).longValue() > 0);

        Assert.assertEquals(
                ((Number) transaction.get("accountId")).longValue(),
                destinationAccountId);

        Assert.assertEquals(
                transaction.get("type"),
                "Credit");

        Assert.assertTrue(
                ((Number) transaction.get("date")).longValue() > 0,
                "Invalid transaction timestamp");

        BigDecimal amount = new BigDecimal(
                transaction.get("amount").toString());

        assertAmountEquals(
                amount,
                destinationAccount.getBalance(),
                "Initial deposit amount mismatch");

        Assert.assertFalse(
                transaction.get("description")
                    .toString().isBlank());

        System.out.println(
                "Transaction ID: " + transaction.get("id"));

        System.out.println(
                "Transaction amount: " + amount);

        System.out.println(
                "TC_API_004 - Account transactions: PASSED");
    }

    @Test(
        description = "TC_API_007 - Retrieve nonexistent account",
        groups = {
            "api", "regression", "negative",
            "credential-independent"
        }
    )
    public void verifyNonexistentAccount() {

        long invalidAccountId = 2147483647L;

        Response response =
                bankApi.getAccount(invalidAccountId);

        response.then()
                .statusCode(400)
                .contentType(ContentType.TEXT);

        Assert.assertEquals(
                response.asString().trim(),
                "Could not find account #" + invalidAccountId);

        System.out.println(
                "Invalid account status: "
                + response.statusCode());

        System.out.println(
                "TC_API_007 - Nonexistent account: PASSED");
    }

    @Test(
        description = "TC_API_009 - Verify approved loan through API",
        groups = {
            "api", "regression", "positive",
            "financial", "credential-independent"
        }
    )
    public void verifyLoanAccountThroughApi() {

        BigDecimal loanAmount =
                new BigDecimal("200.00");

        BigDecimal downPayment =
                new BigDecimal("100.00");

        RequestLoanPage loanPage =
                new RequestLoanPage(driver);

        loanPage.openRequestLoanPage();

        LoanOutcome outcome = loanPage.applyForLoan(
                loanAmount,
                downPayment,
                String.valueOf(sourceAccountId));

        Assert.assertEquals(
                outcome,
                LoanOutcome.APPROVED);

        long loanAccountId = Long.parseLong(
                loanPage.getNewAccountNumber());

        Response loanResponse =
                bankApi.getAccount(loanAccountId);

        loanResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        Assert.assertEquals(
                loanResponse.jsonPath().getLong("id"),
                loanAccountId);

        Assert.assertEquals(
                loanResponse.jsonPath().getLong("customerId"),
                customerId);

        Assert.assertEquals(
                loanResponse.jsonPath().getString("type"),
                "LOAN");

        assertAmountEquals(
                new BigDecimal(
                    loanResponse.jsonPath()
                        .get("balance").toString()),
                loanAmount,
                "Loan balance mismatch");

        Response fundingResponse =
                bankApi.getAccount(sourceAccountId);

        fundingResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        assertAmountEquals(
                new BigDecimal(
                    fundingResponse.jsonPath()
                        .get("balance").toString()),
                sourceAccount.getBalance().subtract(downPayment),
                "Down payment deduction mismatch");

        Response transactionResponse =
                bankApi.getAccountTransactions(sourceAccountId);

        transactionResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        List<Map<String, Object>> transactions =
                transactionResponse.jsonPath().getList("$");

        List<Map<String, Object>> loanTransactions =
                transactions.stream()
                    .filter(transaction ->
                        ("Down Payment for Loan # " + loanAccountId)
                            .equals(transaction.get("description")))
                    .toList();

        Assert.assertEquals(
                loanTransactions.size(),
                1,
                "Expected one loan down payment transaction");

        Map<String, Object> loanTransaction =
                loanTransactions.get(0);

        Assert.assertEquals(
                loanTransaction.get("type"),
                "Debit");

        assertAmountEquals(
                new BigDecimal(
                    loanTransaction.get("amount").toString()),
                downPayment,
                "Loan transaction amount mismatch");

        System.out.println("Loan account: " + loanAccountId);
        System.out.println("Loan balance: " + loanAmount);
        System.out.println("Down payment: " + downPayment);

        System.out.println(
                "TC_API_009 - Loan account API validation: PASSED");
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