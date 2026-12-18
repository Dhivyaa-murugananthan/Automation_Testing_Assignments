package com.parabank.tests.playwright;

import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.parabank.models.CustomerData;
import com.parabank.playwright.base.PlaywrightBaseTest;
import com.parabank.playwright.pages.PlaywrightBankingPage;
import com.parabank.playwright.pages.PlaywrightLoginPage;
import com.parabank.playwright.pages.PlaywrightRegistrationPage;
import com.parabank.utils.TestDataGenerator;

public class PlaywrightBankingTest extends PlaywrightBaseTest {

    private PlaywrightRegistrationPage registrationPage;
    private PlaywrightLoginPage loginPage;
    private PlaywrightBankingPage bankingPage;

    private static final BigDecimal OPENING_DEPOSIT =
            new BigDecimal("100.00");

    private static final BigDecimal TRANSFER_AMOUNT =
            new BigDecimal("50.00");

    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        registrationPage =
                new PlaywrightRegistrationPage(page);

        loginPage =
                new PlaywrightLoginPage(page);

        bankingPage =
                new PlaywrightBankingPage(page);
    }

    @Test(
        description = "TC_PW_001 - Customer registration",
        groups = {
            "playwright", "regression", "positive",
            "credential-independent"
        }
    )
    public void verifyCustomerRegistration() {

        CustomerData customer = registerNewCustomer();

        Assert.assertEquals(
                registrationPage.getWelcomeHeading(),
                "Welcome " + customer.getUsername());

        Assert.assertEquals(
                registrationPage.getSuccessMessage(),
                "Your account was created successfully. "
                + "You are now logged in.");

        loginPage.assertLoggedIn();

        bankingPage.openAccountsOverview();

        Assert.assertTrue(
                bankingPage.getFirstAccountNumber()
                    .matches("\\d+"));

        System.out.println(
                "TC_PW_001 - Customer registration: PASSED");
    }

    @Test(
        description = "TC_PW_002 - Login and logout",
        groups = {
            "playwright", "regression", "positive",
            "credential-independent"
        }
    )
    public void verifyLoginAndLogout() {

        CustomerData customer = registerNewCustomer();

        loginPage.logout();

        loginPage.login(
                customer.getUsername(),
                customer.getPassword());

        loginPage.assertLoggedIn();

        Assert.assertEquals(
                loginPage.getDashboardHeading(),
                "Accounts Overview");

        loginPage.logout();

        loginPage.assertLoginFormDisplayed();

        System.out.println(
                "TC_PW_002 - Login and logout: PASSED");
    }

    @Test(
        description = "TC_PW_003 - Open savings account",
        groups = {
            "playwright", "regression", "positive",
            "financial", "credential-independent"
        }
    )
    public void verifySavingsAccountCreation() {

        registerNewCustomer();

        bankingPage.openAccountsOverview();

        String sourceAccount =
                bankingPage.getFirstAccountNumber();

        int accountCountBefore =
                bankingPage.getAllAccountNumbers().size();

        BigDecimal sourceBalanceBefore =
                bankingPage.getAccountBalance(sourceAccount);

        BigDecimal totalBefore =
                bankingPage.getTotalBalance();

        String newAccount =
                bankingPage.createSavingsAccount(sourceAccount);

        Assert.assertTrue(newAccount.matches("\\d+"));

        Assert.assertNotEquals(
                newAccount,
                sourceAccount);

        bankingPage.openAccountsOverview();

        Assert.assertEquals(
                bankingPage.getAllAccountNumbers().size(),
                accountCountBefore + 1);

        Assert.assertTrue(
                bankingPage.getAllAccountNumbers()
                    .contains(newAccount));

        assertAmountEquals(
                bankingPage.getAccountBalance(newAccount),
                OPENING_DEPOSIT,
                "Opening deposit mismatch");

        assertAmountEquals(
                bankingPage.getAccountBalance(sourceAccount),
                sourceBalanceBefore.subtract(OPENING_DEPOSIT),
                "Funding account deduction mismatch");

        assertAmountEquals(
                bankingPage.getTotalBalance(),
                totalBefore,
                "Total balance changed");

        bankingPage.openAccountDetails(newAccount);

        Assert.assertEquals(
                bankingPage.getAccountType(),
                "SAVINGS");

        System.out.println(
                "New savings account: " + newAccount);

        System.out.println(
                "TC_PW_003 - Savings account creation: PASSED");
    }

    @Test(
        description = "TC_PW_004 - Fund transfer",
        groups = {
            "playwright", "regression", "positive",
            "financial", "credential-independent"
        }
    )
    public void verifyFundTransfer() {

        BankingAccounts accounts = provisionTwoAccounts();

        BigDecimal sourceBefore =
                bankingPage.getAccountBalance(
                        accounts.source());

        BigDecimal destinationBefore =
                bankingPage.getAccountBalance(
                        accounts.destination());

        BigDecimal totalBefore =
                bankingPage.getTotalBalance();

        bankingPage.transferFunds(
                accounts.source(),
                accounts.destination(),
                TRANSFER_AMOUNT);

        bankingPage.openAccountsOverview();

        assertAmountEquals(
                bankingPage.getAccountBalance(accounts.source()),
                sourceBefore.subtract(TRANSFER_AMOUNT),
                "Source debit mismatch");

        assertAmountEquals(
                bankingPage.getAccountBalance(
                        accounts.destination()),
                destinationBefore.add(TRANSFER_AMOUNT),
                "Destination credit mismatch");

        assertAmountEquals(
                bankingPage.getTotalBalance(),
                totalBefore,
                "Total balance changed after transfer");

        System.out.println(
                "Transferred amount: " + TRANSFER_AMOUNT);

        System.out.println(
                "TC_PW_004 - Fund transfer: PASSED");
    }

    @Test(
        description = "TC_PW_005 - Transaction history",
        groups = {
            "playwright", "regression", "positive",
            "financial", "credential-independent"
        }
    )
    public void verifyTransactionHistory() {

        BankingAccounts accounts = provisionTwoAccounts();

        bankingPage.transferFunds(
                accounts.source(),
                accounts.destination(),
                TRANSFER_AMOUNT);

        bankingPage.openAccountDetails(accounts.source());

        bankingPage.assertTransactionDisplayed(
                "Funds Transfer Sent",
                TRANSFER_AMOUNT,
                true);

        bankingPage.openAccountDetails(
                accounts.destination());

        bankingPage.assertTransactionDisplayed(
                "Funds Transfer Received",
                TRANSFER_AMOUNT,
                false);

        System.out.println(
                "Debit and credit transactions verified");

        System.out.println(
                "TC_PW_005 - Transaction history: PASSED");
    }

    private CustomerData registerNewCustomer() {

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        registrationPage.register(customer);

        return customer;
    }

    private BankingAccounts provisionTwoAccounts() {

        registerNewCustomer();

        bankingPage.openAccountsOverview();

        String source =
                bankingPage.getFirstAccountNumber();

        String destination =
                bankingPage.createSavingsAccount(source);

        bankingPage.openAccountsOverview();

        Assert.assertNotEquals(source, destination);

        return new BankingAccounts(source, destination);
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

    private record BankingAccounts(
            String source,
            String destination) {
    }
}