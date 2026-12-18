package com.parabank.tests.database;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.parabank.api.BankApiService;
import com.parabank.base.BaseTest;
import com.parabank.database.BankDatabaseService;
import com.parabank.database.DatabaseConnection;
import com.parabank.database.BankDatabaseService.AccountRecord;
import com.parabank.database.BankDatabaseService.CustomerRecord;
import com.parabank.database.BankDatabaseService.TransactionRecord;
import com.parabank.models.AccountData;
import com.parabank.models.CustomerData;
import com.parabank.models.TransactionData;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.utils.CustomerProvisioningUtils;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class BankingDatabaseTest extends BaseTest {

    private final BankDatabaseService databaseService =
            new BankDatabaseService();

    private final BankApiService bankApi =
            new BankApiService();

    private static final BigDecimal OPENING_DEPOSIT =
            new BigDecimal("100.00");

    private static final BigDecimal TRANSFER_AMOUNT =
            new BigDecimal("50.00");

    @BeforeClass(alwaysRun = true)
    public void verifyDatabaseConnectivity()
            throws SQLException {

        DatabaseConnection.verifyConnection();
    }

    @Test(
        description = "TC_DB_001 - Customer registration "
                    + "UI API and database validation",
        groups = {
            "database", "integration", "regression",
            "positive", "credential-independent"
        }
    )
    public void verifyRegisteredCustomerInDatabase()
            throws SQLException {

        CustomerData customer =
                CustomerProvisioningUtils
                    .provisionNewCustomer(driver);

        CustomerRecord dbCustomer =
                databaseService.getCustomerByUsername(
                        customer.getUsername());

        Assert.assertTrue(dbCustomer.id() > 0);

        Assert.assertEquals(
                dbCustomer.username(),
                customer.getUsername());

        Assert.assertEquals(
                dbCustomer.firstName(),
                customer.getFirstName());

        Assert.assertEquals(
                dbCustomer.lastName(),
                customer.getLastName());

        Assert.assertEquals(
                dbCustomer.address(),
                customer.getAddress());

        Assert.assertEquals(
                dbCustomer.city(),
                customer.getCity());

        Assert.assertEquals(
                dbCustomer.state(),
                customer.getState());

        Assert.assertEquals(
                dbCustomer.zipCode(),
                customer.getZipCode());

        Assert.assertEquals(
                dbCustomer.phoneNumber(),
                customer.getPhoneNumber());

        Response apiCustomer =
                bankApi.getCustomer(dbCustomer.id());

        apiCustomer.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        Assert.assertEquals(
                apiCustomer.jsonPath().getLong("id"),
                dbCustomer.id());

        Assert.assertEquals(
                apiCustomer.jsonPath()
                    .getString("firstName"),
                dbCustomer.firstName());

        Assert.assertEquals(
                apiCustomer.jsonPath()
                    .getString("lastName"),
                dbCustomer.lastName());

        Assert.assertEquals(
                apiCustomer.jsonPath()
                    .getString("address.street"),
                dbCustomer.address());

        Assert.assertEquals(
                apiCustomer.jsonPath()
                    .getString("address.city"),
                dbCustomer.city());

        Assert.assertEquals(
                apiCustomer.jsonPath()
                    .getString("address.state"),
                dbCustomer.state());

        Assert.assertEquals(
                apiCustomer.jsonPath()
                    .getString("address.zipCode"),
                dbCustomer.zipCode());

        Assert.assertEquals(
                apiCustomer.jsonPath()
                    .getString("phoneNumber"),
                dbCustomer.phoneNumber());

        System.out.println(
                "[DATABASE] Customer ID: "
                + dbCustomer.id());

        System.out.println(
                "TC_DB_001 - Customer UI/API/DB "
                + "validation: PASSED");
    }

    @Test(
        description = "TC_DB_002 - Savings account "
                    + "UI API and database validation",
        groups = {
            "database", "integration", "regression",
            "positive", "financial",
            "credential-independent"
        }
    )
    public void verifySavingsAccountInDatabase()
            throws SQLException {

        var provisioned =
                CustomerProvisioningUtils
                    .provisionCustomerWithTwoAccounts(
                        driver);

        CustomerRecord dbCustomer =
                databaseService.getCustomerByUsername(
                    provisioned.customer().getUsername());

        long sourceId = Long.parseLong(
                provisioned.getSourceAccountNumber());

        long savingsId = Long.parseLong(
                provisioned.getDestinationAccountNumber());

        AccountRecord dbSource =
                databaseService.getAccount(sourceId);

        AccountRecord dbSavings =
                databaseService.getAccount(savingsId);

        Assert.assertEquals(
                dbSavings.id(), savingsId);

        Assert.assertEquals(
                dbSavings.customerId(),
                dbCustomer.id());

        Assert.assertEquals(
                dbSource.customerId(),
                dbCustomer.id());

        // Verified API account creation uses type 1
        // for SAVINGS. Validate the stored code.
        Assert.assertEquals(
                dbSavings.type(), 1,
                "Unexpected database savings account type");

        Assert.assertNotEquals(
                dbSource.type(),
                dbSavings.type());

        assertAmountEquals(
                dbSavings.balance(),
                OPENING_DEPOSIT,
                "Database opening deposit mismatch");

        List<AccountRecord> dbAccounts =
                databaseService.getCustomerAccounts(
                        dbCustomer.id());

        Assert.assertEquals(
                dbAccounts.size(), 2);

        Set<Long> accountIds = dbAccounts.stream()
                .map(AccountRecord::id)
                .collect(Collectors.toSet());

        Assert.assertEquals(
                accountIds,
                Set.of(sourceId, savingsId));

        verifyAccountAcrossLayers(sourceId);
        verifyAccountAcrossLayers(savingsId);

        AccountsOverviewPage overview =
                new AccountsOverviewPage(driver);

        overview.openAccountDetails(
                String.valueOf(savingsId));

        AccountDetailsPage details =
                new AccountDetailsPage(driver);

        Assert.assertEquals(
                details.getAccountType(),
                "SAVINGS");

        assertAmountEquals(
                details.getBalance(),
                dbSavings.balance(),
                "Savings UI and DB balance mismatch");

        System.out.println(
                "[DATABASE] Savings account ID: "
                + savingsId);

        System.out.println(
                "[DATABASE] Savings balance: "
                + dbSavings.balance());

        System.out.println(
                "TC_DB_002 - Savings account UI/API/DB "
                + "validation: PASSED");
    }

    @Test(
        description = "TC_DB_003 - Fund transfer "
                    + "UI API and database validation",
        groups = {
            "database", "integration", "regression",
            "positive", "financial",
            "credential-independent"
        }
    )
    public void verifyFundTransferInDatabase()
            throws SQLException {

        var provisioned =
                CustomerProvisioningUtils
                    .provisionCustomerWithTwoAccounts(
                        driver);

        long sourceId = Long.parseLong(
                provisioned.getSourceAccountNumber());

        long destinationId = Long.parseLong(
                provisioned.getDestinationAccountNumber());

        BigDecimal sourceBefore =
                databaseService.getAccount(sourceId)
                    .balance();

        BigDecimal destinationBefore =
                databaseService.getAccount(destinationId)
                    .balance();

        BigDecimal totalBefore =
                sourceBefore.add(destinationBefore);

        List<TransactionRecord> sourceLedgerBefore =
                databaseService.getAccountTransactions(
                        sourceId);

        List<TransactionRecord> destinationLedgerBefore =
                databaseService.getAccountTransactions(
                        destinationId);

        TransferFundsPage transferPage =
                new TransferFundsPage(driver);

        transferPage.openTransferFundsPage();

        var outcome = transferPage.transferFunds(
                TRANSFER_AMOUNT,
                String.valueOf(sourceId),
                String.valueOf(destinationId));

        Assert.assertEquals(
                outcome,
                TransferFundsPage.TransferOutcome.SUCCESS);

        Assert.assertTrue(
                transferPage.isTransferSuccessful());

        assertAmountEquals(
                transferPage.getTransferredAmount(),
                TRANSFER_AMOUNT,
                "Transfer confirmation mismatch");

        AccountRecord sourceAfter =
                databaseService.getAccount(sourceId);

        AccountRecord destinationAfter =
                databaseService.getAccount(destinationId);

        assertAmountEquals(
                sourceAfter.balance(),
                sourceBefore.subtract(TRANSFER_AMOUNT),
                "Database source debit mismatch");

        assertAmountEquals(
                destinationAfter.balance(),
                destinationBefore.add(TRANSFER_AMOUNT),
                "Database destination credit mismatch");

        assertAmountEquals(
                sourceAfter.balance()
                    .add(destinationAfter.balance()),
                totalBefore,
                "Database total balance changed");

        TransactionRecord debit =
                verifyNewDatabaseTransaction(
                    sourceId,
                    sourceLedgerBefore,
                    "Funds Transfer Sent",
                    TRANSFER_AMOUNT);

        TransactionRecord credit =
                verifyNewDatabaseTransaction(
                    destinationId,
                    destinationLedgerBefore,
                    "Funds Transfer Received",
                    TRANSFER_AMOUNT);

        Assert.assertNotEquals(
                debit.id(), credit.id());

        Assert.assertNotEquals(
                debit.type(), credit.type(),
                "Debit and credit type codes must differ");

        verifyAccountAcrossLayers(sourceId);
        verifyAccountAcrossLayers(destinationId);

        verifyTransactionAcrossLayers(debit, true);
        verifyTransactionAcrossLayers(credit, false);

        System.out.println(
                "[DATABASE] Source balance: "
                + sourceBefore + " -> "
                + sourceAfter.balance());

        System.out.println(
                "[DATABASE] Destination balance: "
                + destinationBefore + " -> "
                + destinationAfter.balance());

        System.out.println(
                "[DATABASE] Debit transaction ID: "
                + debit.id());

        System.out.println(
                "[DATABASE] Credit transaction ID: "
                + credit.id());

        System.out.println(
                "[DATABASE] Debit type code: "
                + debit.type());

        System.out.println(
                "[DATABASE] Credit type code: "
                + credit.type());

        System.out.println(
                "TC_DB_003 - Fund transfer UI/API/DB "
                + "validation: PASSED");
    }

    private void verifyAccountAcrossLayers(
            long accountId) throws SQLException {

        AccountRecord dbAccount =
                databaseService.getAccount(accountId);

        Response apiAccount =
                bankApi.getAccount(accountId);

        apiAccount.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        Assert.assertEquals(
                apiAccount.jsonPath().getLong("id"),
                dbAccount.id());

        Assert.assertEquals(
                apiAccount.jsonPath()
                    .getLong("customerId"),
                dbAccount.customerId());

        BigDecimal apiBalance =
                apiAccount.jsonPath()
                    .getObject(
                        "balance", BigDecimal.class);

        assertAmountEquals(
                apiBalance,
                dbAccount.balance(),
                "API and database balance mismatch");

        AccountsOverviewPage overview =
                new AccountsOverviewPage(driver);

        overview.openAccountsOverview();

        AccountData uiAccount =
                overview.getAllAccounts().stream()
                    .filter(account ->
                        account.getAccountNumber()
                            .equals(
                                String.valueOf(accountId)))
                    .findFirst()
                    .orElseThrow(() ->
                        new AssertionError(
                            "UI account not found: "
                            + accountId));

        assertAmountEquals(
                uiAccount.getBalance(),
                dbAccount.balance(),
                "UI and database balance mismatch");

        System.out.println(
                "[DATABASE] UI/API/DB account match: "
                + accountId
                + " | Balance: "
                + dbAccount.balance());
    }

    private TransactionRecord verifyNewDatabaseTransaction(
            long accountId,
            List<TransactionRecord> before,
            String expectedDescription,
            BigDecimal expectedAmount)
            throws SQLException {

        List<TransactionRecord> after =
                databaseService.getAccountTransactions(
                        accountId);

        Assert.assertEquals(
                after.size(),
                before.size() + 1,
                "Database transaction count mismatch");

        Set<Long> previousIds = before.stream()
                .map(TransactionRecord::id)
                .collect(Collectors.toSet());

        Set<Long> currentIds = after.stream()
                .map(TransactionRecord::id)
                .collect(Collectors.toSet());

        Assert.assertEquals(
                currentIds.size(), after.size(),
                "Duplicate database transaction IDs");

        Assert.assertTrue(
                currentIds.containsAll(previousIds),
                "Existing database transactions missing");

        Assert.assertTrue(
                new HashSet<>(after).containsAll(before),
                "Existing database transactions modified");

        List<TransactionRecord> newTransactions =
                after.stream()
                    .filter(transaction ->
                        !previousIds.contains(
                            transaction.id()))
                    .toList();

        Assert.assertEquals(
                newTransactions.size(), 1);

        TransactionRecord transaction =
                newTransactions.get(0);

        Assert.assertTrue(transaction.id() > 0);

        Assert.assertEquals(
                transaction.accountId(),
                accountId);

        Assert.assertEquals(
                transaction.description(),
                expectedDescription);

        Assert.assertNotNull(transaction.date());

        assertAmountEquals(
                transaction.amount(),
                expectedAmount,
                "Database transaction amount mismatch");

        return transaction;
    }

    private void verifyTransactionAcrossLayers(
            TransactionRecord dbTransaction,
            boolean debit) {

        Response response =
                bankApi.getAccountTransactions(
                        dbTransaction.accountId());

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        List<Map<String, Object>> apiTransactions =
                response.jsonPath().getList("$");

        List<Map<String, Object>> matches =
                apiTransactions.stream()
                    .filter(transaction ->
                        ((Number) transaction.get("id"))
                            .longValue()
                            == dbTransaction.id())
                    .toList();

        Assert.assertEquals(
                matches.size(), 1,
                "API transaction ID match failed");

        Map<String, Object> apiTransaction =
                matches.get(0);

        Assert.assertEquals(
                ((Number) apiTransaction.get("accountId"))
                    .longValue(),
                dbTransaction.accountId());

        Assert.assertEquals(
                apiTransaction.get("description"),
                dbTransaction.description());

        Assert.assertEquals(
                apiTransaction.get("type"),
                debit ? "Debit" : "Credit");

        assertAmountEquals(
                new BigDecimal(
                    apiTransaction.get("amount").toString()),
                dbTransaction.amount(),
                "API and DB transaction amount mismatch");

        long apiDate =
                ((Number) apiTransaction.get("date"))
                    .longValue();

        Assert.assertEquals(
                Instant.ofEpochMilli(apiDate)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate(),
                dbTransaction.date(),
                "API and DB transaction date mismatch");

        AccountsOverviewPage overview =
                new AccountsOverviewPage(driver);

        overview.openAccountsOverview();

        overview.openAccountDetails(
                String.valueOf(
                    dbTransaction.accountId()));

        AccountDetailsPage details =
                new AccountDetailsPage(driver);

        List<TransactionData> uiMatches =
                details.getAllTransactions().stream()
                    .filter(transaction ->
                        transaction.getTransactionId()
                            .equals(String.valueOf(
                                dbTransaction.id())))
                    .toList();

        Assert.assertEquals(
                uiMatches.size(), 1,
                "UI transaction ID match failed");

        TransactionData uiTransaction =
                uiMatches.get(0);

        Assert.assertEquals(
                uiTransaction.getDescription(),
                dbTransaction.description());

        Assert.assertEquals(
                uiTransaction.getTransactionDate(),
                dbTransaction.date());

        Assert.assertTrue(
                debit
                    ? uiTransaction.isDebitTransaction()
                    : uiTransaction.isCreditTransaction(),
                "UI transaction direction mismatch");

        BigDecimal uiAmount = debit
                ? uiTransaction.getDebitAmount()
                : uiTransaction.getCreditAmount();

        assertAmountEquals(
                uiAmount,
                dbTransaction.amount(),
                "UI and DB transaction amount mismatch");

        System.out.println(
                "[DATABASE] UI/API/DB transaction match: "
                + dbTransaction.id()
                + " | Amount: "
                + dbTransaction.amount());
    }

    private void assertAmountEquals(
            BigDecimal actual,
            BigDecimal expected,
            String message) {

        Assert.assertNotNull(actual, message);
        Assert.assertNotNull(expected, message);

        Assert.assertEquals(
                actual.compareTo(expected),
                0,
                message
                + " | Expected: " + expected
                + " | Actual: " + actual);
    }
}