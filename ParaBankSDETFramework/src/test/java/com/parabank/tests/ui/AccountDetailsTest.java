package com.parabank.tests.ui;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


import com.parabank.base.BaseTest;
import com.parabank.models.AccountData;
import com.parabank.models.CustomerData;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.CustomerProvisioningUtils;

public class AccountDetailsTest extends BaseTest {

    private AccountsOverviewPage accountsOverviewPage;
    private AccountDetailsPage accountDetailsPage;

    private AccountData overviewAccount;

    // ==========================================
    // Test preconditions
    // ==========================================

    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        accountsOverviewPage =
                new AccountsOverviewPage(driver);

        accountDetailsPage =
                new AccountDetailsPage(driver);

        CustomerData customer =
                CustomerProvisioningUtils.provisionNewCustomer(driver);

        System.out.println(
                "Customer provisioned for Account Details validation: "
                + customer.getUsername()
        );

        // Capture account data before navigation
        overviewAccount =
                accountsOverviewPage.getFirstAccount();

        System.out.println(
                "Selected account: "
                + overviewAccount.getAccountNumber()
        );

        // Navigate dynamically to Account Details
        accountsOverviewPage.openAccountDetails(
                overviewAccount.getAccountNumber()
        );
    }

    // ==========================================
    // TC_ACC_008 - Account Details navigation
    // ==========================================

    @Test(
            description = "TC_ACC_008 - Verify Account Details navigation",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive",
                    "smoke"
            }
    )
    public void verifyAccountDetailsNavigation() {

        String actualHeading =
                accountDetailsPage.getPageHeading();

        Assert.assertEquals(
                actualHeading,
                "Account Details",
                "Account Details heading is incorrect"
        );

        URI currentUri =
                URI.create(driver.getCurrentUrl());

        Assert.assertTrue(
                currentUri.getPath().endsWith("/activity.htm"),
                "Incorrect Account Details page URL"
        );

        String expectedQuery =
                "id=" + overviewAccount.getAccountNumber();

        Assert.assertEquals(
                currentUri.getQuery(),
                expectedQuery,
                "Account ID in URL is incorrect"
        );

        System.out.println(
                "Page heading: " + actualHeading
        );

        System.out.println(
                "Account Details URL: "
                + driver.getCurrentUrl()
        );

        System.out.println(
                "TC_ACC_008 - Account Details navigation : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_009 - Account number consistency
    // ==========================================

    @Test(
            description = "TC_ACC_009 - Verify account number consistency",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyAccountNumberConsistency() {

        String expectedAccountNumber =
                overviewAccount.getAccountNumber();

        String actualAccountNumber =
                accountDetailsPage.getAccountNumber();

        Assert.assertEquals(
                actualAccountNumber,
                expectedAccountNumber,
                "Account number mismatch between pages"
        );

        System.out.println(
                "Overview account number: "
                + expectedAccountNumber
        );

        System.out.println(
                "Details account number: "
                + actualAccountNumber
        );

        System.out.println(
                "TC_ACC_009 - Account number consistency : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_010 - Account type validation
    // ==========================================

    @Test(
            description = "TC_ACC_010 - Verify supported account type",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyAccountType() {

        Set<String> supportedAccountTypes =
                Set.of("CHECKING", "SAVINGS");

        String actualAccountType =
                accountDetailsPage.getAccountType();

        Assert.assertTrue(
                supportedAccountTypes.contains(actualAccountType),
                "Unexpected account type: " + actualAccountType
        );

        System.out.println(
                "Account type: " + actualAccountType
        );

        System.out.println(
                "TC_ACC_010 - Account type validation : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_011 - Balance consistency
    // ==========================================

    @Test(
            description = "TC_ACC_011 - Verify account balance consistency",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive",
                    "financial"
            }
    )
    public void verifyBalanceConsistency() {

        BigDecimal expectedBalance =
                overviewAccount.getBalance();

        BigDecimal actualBalance =
                accountDetailsPage.getBalance();

        System.out.println(
                "Overview balance: $"
                + expectedBalance.toPlainString()
        );

        System.out.println(
                "Details balance: $"
                + actualBalance.toPlainString()
        );

        Assert.assertTrue(
                CurrencyUtils.areAmountsEqual(
                        expectedBalance,
                        actualBalance
                ),
                "Balance mismatch. Expected: "
                + expectedBalance.toPlainString()
                + ", Actual: "
                + actualBalance.toPlainString()
        );

        System.out.println(
                "TC_ACC_011 - Balance consistency : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_012 - Available balance consistency
    // ==========================================

    @Test(
            description = "TC_ACC_012 - Verify available balance consistency",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive",
                    "financial"
            }
    )
    public void verifyAvailableBalanceConsistency() {

        BigDecimal expectedAvailableBalance =
                overviewAccount.getAvailableAmount();

        BigDecimal actualAvailableBalance =
                accountDetailsPage.getAvailableBalance();

        System.out.println(
                "Overview available amount: $"
                + expectedAvailableBalance.toPlainString()
        );

        System.out.println(
                "Details available balance: $"
                + actualAvailableBalance.toPlainString()
        );

        Assert.assertTrue(
                CurrencyUtils.areAmountsEqual(
                        expectedAvailableBalance,
                        actualAvailableBalance
                ),
                "Available balance mismatch. Expected: "
                + expectedAvailableBalance.toPlainString()
                + ", Actual: "
                + actualAvailableBalance.toPlainString()
        );

        System.out.println(
                "TC_ACC_012 - Available balance consistency : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_013 - Account Activity section
    // ==========================================

    @Test(
            description = "TC_ACC_013 - Verify Account Activity section",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyAccountActivitySection() {

        Assert.assertEquals(
                accountDetailsPage.getAccountActivityHeading(),
                "Account Activity",
                "Account Activity heading is incorrect"
        );

        Assert.assertTrue(
                accountDetailsPage
                        .isAccountActivitySectionDisplayed(),
                "Account Activity controls are not displayed"
        );

        System.out.println(
                "Account Activity heading and controls are visible"
        );

        System.out.println(
                "TC_ACC_013 - Account Activity section : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_014 - Activity Period options
    // ==========================================

    @Test(
            description = "TC_ACC_014 - Verify Activity Period options",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyActivityPeriodOptions() {

        List<String> expectedOptions = List.of(
                "All",
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
        );

        List<String> actualOptions =
                accountDetailsPage.getActivityPeriodOptions();

        Assert.assertEquals(
                actualOptions,
                expectedOptions,
                "Activity Period dropdown options are incorrect"
        );

        System.out.println(
                "Expected Activity Period options: "
                + expectedOptions
        );

        System.out.println(
                "Actual Activity Period options: "
                + actualOptions
        );

        System.out.println(
                "TC_ACC_014 - Activity Period options : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_015 - Transaction Type options
    // ==========================================

    @Test(
            description = "TC_ACC_015 - Verify Transaction Type options",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyTransactionTypeOptions() {

        List<String> expectedOptions =
                List.of("All", "Credit", "Debit");

        List<String> actualOptions =
                accountDetailsPage.getTransactionTypeOptions();

        Assert.assertEquals(
                actualOptions,
                expectedOptions,
                "Transaction Type dropdown options are incorrect"
        );

        System.out.println(
                "Expected Transaction Type options: "
                + expectedOptions
        );

        System.out.println(
                "Actual Transaction Type options: "
                + actualOptions
        );

        System.out.println(
                "TC_ACC_015 - Transaction Type options : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_016 - Default dropdown selections
    // ==========================================

    @Test(
            description = "TC_ACC_016 - Verify default dropdown selections",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyDefaultDropdownSelections() {

        String selectedPeriod =
                accountDetailsPage.getSelectedActivityPeriod();

        String selectedType =
                accountDetailsPage.getSelectedTransactionType();

        Assert.assertEquals(
                selectedPeriod,
                "All",
                "Incorrect default Activity Period"
        );

        Assert.assertEquals(
                selectedType,
                "All",
                "Incorrect default Transaction Type"
        );

        System.out.println(
                "Default Activity Period: " + selectedPeriod
        );

        System.out.println(
                "Default Transaction Type: " + selectedType
        );

        System.out.println(
                "TC_ACC_016 - Default dropdown selections : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_017 - Dropdown selection functionality
    // ==========================================

    @Test(
            description = "TC_ACC_017 - Verify dropdown selection functionality",
            groups = {
                    "account-details",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyDropdownSelectionFunctionality() {

        // Select January and Credit
        accountDetailsPage.selectActivityPeriod("January");

        accountDetailsPage.selectTransactionType("Credit");

        Assert.assertEquals(
                accountDetailsPage.getSelectedActivityPeriod(),
                "January",
                "January selection failed"
        );

        Assert.assertEquals(
                accountDetailsPage.getSelectedTransactionType(),
                "Credit",
                "Credit selection failed"
        );

        System.out.println(
                "Selection verified: January / Credit"
        );

        // Change selections to December and Debit
        accountDetailsPage.selectActivityPeriod("December");

        accountDetailsPage.selectTransactionType("Debit");

        Assert.assertEquals(
                accountDetailsPage.getSelectedActivityPeriod(),
                "December",
                "December selection failed"
        );

        Assert.assertEquals(
                accountDetailsPage.getSelectedTransactionType(),
                "Debit",
                "Debit selection failed"
        );

        System.out.println(
                "Selection verified: December / Debit"
        );

        // Restore default selections
        accountDetailsPage.selectActivityPeriod("All");

        accountDetailsPage.selectTransactionType("All");

        Assert.assertEquals(
                accountDetailsPage.getSelectedActivityPeriod(),
                "All",
                "Activity Period reset failed"
        );

        Assert.assertEquals(
                accountDetailsPage.getSelectedTransactionType(),
                "All",
                "Transaction Type reset failed"
        );

        System.out.println(
                "Selection verified: All / All"
        );

        System.out.println(
                "TC_ACC_017 - Dropdown selection functionality : PASSED"
        );
    }
}
