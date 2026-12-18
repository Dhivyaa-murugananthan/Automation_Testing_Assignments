
package com.parabank.tests.ui;

import java.math.BigDecimal;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.models.CustomerData;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.CustomerProvisioningUtils;

public class AccountsOverviewTest extends BaseTest {

    private AccountsOverviewPage accountsOverviewPage;

    // ==========================================
    // Test preconditions
    // Independent customer provisioning
    // ==========================================

    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        accountsOverviewPage =
                new AccountsOverviewPage(driver);

        CustomerData customer =
                CustomerProvisioningUtils
                        .provisionNewCustomer(driver);

        System.out.println(
                "Customer provisioned for Accounts Overview validation: "
                + customer.getUsername()
        );
    }

    // ==========================================
    // TC_ACC_001 - Verify Accounts Overview page
    // ==========================================

    @Test(
            description = "TC_ACC_001 - Verify Accounts Overview page",
            groups = {
                    "accounts-overview",
                    "regression",
                    "credential-independent",
                    "positive",
                    "smoke"
            }
    )
    public void verifyAccountsOverviewPage() {

        String actualHeading =
                accountsOverviewPage.getPageHeading();

        Assert.assertEquals(
                actualHeading,
                "Accounts Overview",
                "Accounts Overview heading is incorrect"
        );

        Assert.assertTrue(
                accountsOverviewPage.isAccountTableDisplayed(),
                "Account table is not displayed"
        );

        System.out.println(
                "Page heading: " + actualHeading
        );

        System.out.println(
                "TC_ACC_001 - Accounts Overview page : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_002 - Verify table column headers
    // ==========================================

    @Test(
            description = "TC_ACC_002 - Verify table column headers",
            groups = {
                    "accounts-overview",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyAccountTableColumnHeaders() {

        List<String> expectedHeaders = List.of(
                "Account",
                "Balance*",
                "Available Amount"
        );

        List<String> actualHeaders =
                accountsOverviewPage.getColumnHeaders();

        Assert.assertEquals(
                actualHeaders,
                expectedHeaders,
                "Account table column headers are incorrect"
        );

        System.out.println(
                "Expected headers: " + expectedHeaders
        );

        System.out.println(
                "Actual headers: " + actualHeaders
        );

        System.out.println(
                "TC_ACC_002 - Table column headers : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_003 - Verify account availability
    // ==========================================

    @Test(
            description = "TC_ACC_003 - Verify account availability",
            groups = {
                    "accounts-overview",
                    "regression",
                    "credential-independent",
                    "positive",
                    "smoke"
            }
    )
    public void verifyAccountAvailability() {

        int accountCount =
                accountsOverviewPage.getAccountCount();

        Assert.assertTrue(
                accountCount > 0,
                "No bank accounts are available"
        );

        System.out.println(
                "Number of accounts: " + accountCount
        );

        System.out.println(
                "TC_ACC_003 - Account availability : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_004 - Verify account number format
    // ==========================================

    @Test(
            description = "TC_ACC_004 - Verify account number format",
            groups = {
                    "accounts-overview",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyAccountNumberFormat() {

        List<String> accountNumbers =
                accountsOverviewPage.getAllAccountNumbers();

        Assert.assertFalse(
                accountNumbers.isEmpty(),
                "No account numbers were retrieved"
        );

        for (String accountNumber : accountNumbers) {

            Assert.assertTrue(
                    accountNumber.matches("\\d+"),
                    "Invalid account number: " + accountNumber
            );

            System.out.println(
                    "Valid account number: " + accountNumber
            );
        }

        System.out.println(
                "TC_ACC_004 - Account number format : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_005 - Verify monetary display format
    // ==========================================

    @Test(
            description = "TC_ACC_005 - Verify monetary display format",
            groups = {
                    "accounts-overview",
                    "regression",
                    "credential-independent",
                    "positive",
                    "financial"
            }
    )
    public void verifyAccountCurrencyFormats() {

        Assert.assertTrue(
                accountsOverviewPage.areAllCurrencyFormatsValid(),
                "Invalid currency format found in account table"
        );

        System.out.println(
                "All account balances and available amounts "
                + "have valid currency formats"
        );

        System.out.println(
                "TC_ACC_005 - Monetary display format : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_006 - Verify total account balance
    // ==========================================

    @Test(
            description = "TC_ACC_006 - Verify total account balance",
            groups = {
                    "accounts-overview",
                    "regression",
                    "credential-independent",
                    "positive",
                    "financial"
            }
    )
    public void verifyTotalAccountBalance() {

        BigDecimal calculatedTotal =
                accountsOverviewPage.calculateTotalBalance();

        BigDecimal displayedTotal =
                accountsOverviewPage.getDisplayedTotalBalance();

        System.out.println(
                "Calculated total balance: $"
                + calculatedTotal.toPlainString()
        );

        System.out.println(
                "Displayed total balance: $"
                + displayedTotal.toPlainString()
        );

        Assert.assertTrue(
                CurrencyUtils.areAmountsEqual(
                        calculatedTotal,
                        displayedTotal
                ),
                "Total balance mismatch. Expected: "
                + calculatedTotal.toPlainString()
                + ", Actual: "
                + displayedTotal.toPlainString()
        );

        System.out.println(
                "TC_ACC_006 - Total account balance : PASSED"
        );
    }

    // ==========================================
    // TC_ACC_007 - Verify balance disclaimer
    // ==========================================

    @Test(
            description = "TC_ACC_007 - Verify balance disclaimer",
            groups = {
                    "accounts-overview",
                    "regression",
                    "credential-independent",
                    "positive"
            }
    )
    public void verifyBalanceDisclaimer() {

        String expectedDisclaimer =
                "*Balance includes deposits "
                + "that may be subject to holds";

        String actualDisclaimer =
                accountsOverviewPage.getBalanceDisclaimer();

        Assert.assertEquals(
                actualDisclaimer,
                expectedDisclaimer,
                "Balance disclaimer is incorrect"
        );

        System.out.println(
                "Balance disclaimer: " + actualDisclaimer
        );

        System.out.println(
                "TC_ACC_007 - Balance disclaimer : PASSED"
        );
    }
}
