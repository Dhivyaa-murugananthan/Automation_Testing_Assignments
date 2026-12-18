
package com.parabank.tests.ui;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.models.AccountData;
import com.parabank.models.CustomerData;
import com.parabank.models.TransactionData;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.OpenNewAccountPage;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.CustomerProvisioningUtils;
import com.parabank.utils.EnvironmentValidator;

public class OpenNewAccountTest extends BaseTest {

    private LoginPage loginPage;
    private AccountsOverviewPage accountsOverviewPage;
    private OpenNewAccountPage openNewAccountPage;
    private AccountDetailsPage accountDetailsPage;

    // ==========================================
    // Page object initialization
    // ==========================================

    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        loginPage = new LoginPage(driver);

        accountsOverviewPage =
                new AccountsOverviewPage(driver);

        openNewAccountPage =
                new OpenNewAccountPage(driver);

        accountDetailsPage =
                new AccountDetailsPage(driver);
    }

    // ==========================================
    // Shared customer authentication
    // Used only for read-only tests
    // ==========================================


 // ==========================================
 // Independent customer provisioning
 // Used for read-only account validation
 // ==========================================

 private void provisionCustomerForReadOnlyTest() {

     CustomerData customer =
             CustomerProvisioningUtils
                     .provisionNewCustomer(driver);

     System.out.println(
             "Customer provisioned for read-only validation: "
             + customer.getUsername()
     );
 }


    // ==========================================
    // TC_OA_001 - Page navigation
    // ==========================================

    @Test(description =
            "TC_OA_001 - Verify Open New Account page navigation",
            groups = {"open-account", "regression", "credential-independent", "positive", "smoke"}
    )
    public void verifyOpenNewAccountPageNavigation() {

    	provisionCustomerForReadOnlyTest();

        openNewAccountPage.openNewAccountPage();

        String actualHeading =
                openNewAccountPage.getPageHeading();

        String actualUrl = driver.getCurrentUrl();

        Assert.assertEquals(
                actualHeading,
                "Open New Account",
                "Open New Account page heading is incorrect"
        );

        Assert.assertTrue(
                actualUrl.endsWith("/openaccount.htm"),
                "Unexpected Open New Account URL: "
                + actualUrl
        );

        System.out.println(
                "Page heading: " + actualHeading
        );

        System.out.println(
                "Page URL: " + actualUrl
        );

        System.out.println(
                "TC_OA_001 - Page navigation : PASSED"
        );
    }

    // ==========================================
    // TC_OA_002 - Form controls
    // ==========================================

    @Test(description =
            "TC_OA_002 - Verify account creation form controls",
            groups = {"open-account", "regression", "credential-independent", "positive"}
    )
    public void verifyAccountCreationFormControls() {

    	provisionCustomerForReadOnlyTest();

        openNewAccountPage.openNewAccountPage();

        Assert.assertTrue(
                openNewAccountPage
                        .isAccountCreationFormDisplayed(),
                "One or more account creation "
                + "form controls are missing"
        );

        System.out.println(
                "Account creation form controls are visible"
        );

        System.out.println(
                "TC_OA_002 - Form controls : PASSED"
        );
    }

    // ==========================================
    // TC_OA_003 - Account type options
    // ==========================================

    @Test(description =
            "TC_OA_003 - Verify supported account types",
            groups = {"open-account", "regression", "credential-independent", "positive"}
    )
    public void verifyAccountTypeOptions() {

    	provisionCustomerForReadOnlyTest();

        openNewAccountPage.openNewAccountPage();

        List<String> expectedOptions =
                List.of("CHECKING", "SAVINGS");

        List<String> actualOptions =
                openNewAccountPage.getAccountTypeOptions();

        Assert.assertEquals(
                actualOptions,
                expectedOptions,
                "Account type dropdown options are incorrect"
        );

        System.out.println(
                "Expected account types: " + expectedOptions
        );

        System.out.println(
                "Actual account types: " + actualOptions
        );

        System.out.println(
                "TC_OA_003 - Account type options : PASSED"
        );
    }

    // ==========================================
    // TC_OA_004 - Funding account options
    // ==========================================

    @Test(description =
            "TC_OA_004 - Verify funding account dropdown",
            groups = {"open-account", "regression", "credential-independent", "positive"}
    )
    public void verifyFundingAccountOptions() {

    	provisionCustomerForReadOnlyTest();

        List<String> expectedAccounts =
                accountsOverviewPage.getAllAccountNumbers();

        Assert.assertFalse(
                expectedAccounts.isEmpty(),
                "No existing customer accounts are available"
        );

        openNewAccountPage.openNewAccountPage();

        List<String> actualAccounts =
                openNewAccountPage.getFundingAccountOptions();

        Assert.assertFalse(
                actualAccounts.isEmpty(),
                "Funding account dropdown is empty"
        );

        for (String accountNumber : actualAccounts) {

            Assert.assertTrue(
                    accountNumber.matches("\\d+"),
                    "Invalid funding account number: "
                    + accountNumber
            );
        }

        Assert.assertEquals(
                new HashSet<>(actualAccounts).size(),
                actualAccounts.size(),
                "Duplicate funding account options detected"
        );

        Assert.assertEquals(
                new HashSet<>(actualAccounts),
                new HashSet<>(expectedAccounts),
                "Funding account options do not match "
                + "existing customer accounts"
        );

        System.out.println(
                "Accounts Overview IDs: " + expectedAccounts
        );

        System.out.println(
                "Funding dropdown IDs: " + actualAccounts
        );

        System.out.println(
                "TC_OA_004 - Funding account options : PASSED"
        );
    }

    // ==========================================
    // TC_OA_005 - Default account type
    // ==========================================

    @Test(description =
            "TC_OA_005 - Verify default account type",
            groups = {"open-account", "regression", "credential-independent", "positive"}
    )
    public void verifyDefaultAccountType() {

    	provisionCustomerForReadOnlyTest();

        openNewAccountPage.openNewAccountPage();

        String actualAccountType =
                openNewAccountPage.getSelectedAccountType();

        Assert.assertEquals(
                actualAccountType,
                "CHECKING",
                "Default account type is incorrect"
        );

        System.out.println(
                "Default account type: " + actualAccountType
        );

        System.out.println(
                "TC_OA_005 - Default account type : PASSED"
        );
    }

    // ==========================================
    // TC_OA_006 - Minimum deposit instruction
    // ==========================================

    @Test(description =
            "TC_OA_006 - Verify minimum deposit instruction",
            groups = {"open-account", "regression", "credential-independent", "positive"}
    )
    public void verifyMinimumDepositInstruction() {

    	provisionCustomerForReadOnlyTest();

        openNewAccountPage.openNewAccountPage();

        String instruction =
                openNewAccountPage.getDepositInstruction();

        Assert.assertTrue(
                instruction.startsWith("A minimum of "),
                "Minimum deposit instruction is incorrect"
        );

        Assert.assertTrue(
                instruction.contains(
                        "Please choose an existing account "
                        + "to transfer funds into the new account."
                ),
                "Funding account instruction is missing"
        );

        BigDecimal minimumDeposit =
                openNewAccountPage.getMinimumDepositAmount();

        Assert.assertTrue(
                minimumDeposit.compareTo(BigDecimal.ZERO) > 0,
                "Minimum deposit must be greater than zero"
        );

        System.out.println(
                "Deposit instruction: " + instruction
        );

        System.out.println(
                "Extracted minimum deposit: $"
                + minimumDeposit.toPlainString()
        );

        System.out.println(
                "TC_OA_006 - Minimum deposit instruction : PASSED"
        );
    }

    // ==========================================
    // Account creation test data
    // ==========================================

    @DataProvider(
            name = "accountTypes",
            parallel = false
    )
    public Object[][] accountTypes() {

        return new Object[][] {

            {"TC_OA_007", "CHECKING"},

            {"TC_OA_008", "SAVINGS"}
        };
    }

    // ==========================================
    // TC_OA_007 to TC_OA_021
    // Account creation, financial validation
    // and persistence validation
    // ==========================================

    @Test(
        dataProvider = "accountTypes",
        description =
            "Verify account creation, financial consistency "
            + "and account persistence"
    ,
            groups = {"open-account", "regression", "credential-independent", "positive", "financial", "persistence"}
    )
    public void verifyAccountCreation(
            String testCaseId,
            String accountType) {

        System.out.println(
                "========================================"
        );

        System.out.println(
                "Executing: " + testCaseId
                + " - Create " + accountType + " account"
        );

        // ======================================
        // Provision independent customer
        // ======================================

        CustomerData customer =
                CustomerProvisioningUtils
                        .provisionNewCustomer(driver);

        System.out.println(
                "Customer provisioned successfully: "
                + customer.getUsername()
        );

        // ======================================
        // Capture pre-creation account state
        // ======================================

        List<AccountData> accountsBefore =
                accountsOverviewPage.getAllAccounts();

        Assert.assertFalse(
                accountsBefore.isEmpty(),
                "Provisioned customer has no bank accounts"
        );

        List<String> accountIdsBefore =
                accountsBefore.stream()
                        .map(AccountData::getAccountNumber)
                        .toList();

        Assert.assertEquals(
                new HashSet<>(accountIdsBefore).size(),
                accountIdsBefore.size(),
                "Duplicate account IDs before creation"
        );

        int accountCountBefore =
                accountsBefore.size();

        BigDecimal totalBalanceBefore =
                calculateTotalBalance(accountsBefore);

        BigDecimal displayedTotalBefore =
                accountsOverviewPage.getDisplayedTotalBalance();

        assertAmountEquals(
                displayedTotalBefore,
                totalBalanceBefore,
                "Pre-creation total balance reconciliation"
        );

        System.out.println(
                "Account IDs before creation: "
                + accountIdsBefore
        );

        System.out.println(
                "Account count before creation: "
                + accountCountBefore
        );

        System.out.println(
                "Total balance before creation: $"
                + totalBalanceBefore.toPlainString()
        );

        // ======================================
        // Retrieve minimum deposit
        // ======================================

        openNewAccountPage.openNewAccountPage();

        BigDecimal minimumDeposit =
                openNewAccountPage.getMinimumDepositAmount();

        Assert.assertTrue(
                minimumDeposit.compareTo(BigDecimal.ZERO) > 0,
                "Minimum deposit must be positive"
        );

        List<String> fundingOptions =
                openNewAccountPage.getFundingAccountOptions();

        // ======================================
        // Select eligible funding account
        // ======================================

        AccountData fundingAccountBefore =
                accountsBefore.stream()
                        .filter(account ->
                            fundingOptions.contains(
                                account.getAccountNumber()
                            )
                        )
                        .filter(account ->
                            account.getBalance()
                                .compareTo(minimumDeposit) >= 0
                        )
                        .filter(account ->
                            account.getAvailableAmount()
                                .compareTo(minimumDeposit) >= 0
                        )
                        .findFirst()
                        .orElseThrow(() ->
                            new IllegalStateException(
                                "No eligible funding account "
                                + "with sufficient funds"
                            )
                        );

        String fundingAccountNumber =
                fundingAccountBefore.getAccountNumber();

        System.out.println(
                "Selected funding account: "
                + fundingAccountNumber
        );

        System.out.println(
                "Funding account balance before: $"
                + fundingAccountBefore
                        .getBalance().toPlainString()
        );

        System.out.println(
                "Minimum deposit: $"
                + minimumDeposit.toPlainString()
        );

        // ======================================
        // Create new account
        // ======================================

        String newAccountNumber =
                openNewAccountPage.createAccount(
                        accountType,
                        fundingAccountNumber
                );

        // ======================================
        // TC_OA_009 - Success confirmation
        // ======================================

        Assert.assertTrue(
                openNewAccountPage
                        .isAccountOpenedSuccessfully(),
                "Account creation was not successful"
        );

        Assert.assertEquals(
                openNewAccountPage.getSuccessHeading(),
                "Account Opened!",
                "Incorrect success heading"
        );

        Assert.assertEquals(
                openNewAccountPage.getSuccessMessage(),
                "Congratulations, your account is now open.",
                "Incorrect success message"
        );

        Assert.assertFalse(
                openNewAccountPage
                        .isAccountCreationFormDisplayed(),
                "Account creation form remains displayed"
        );

        System.out.println(
                "TC_OA_009 - Success confirmation : PASSED"
        );

        // ======================================
        // TC_OA_010 - Generated account number
        // ======================================

        Assert.assertNotNull(
                newAccountNumber,
                "Generated account number is null"
        );

        Assert.assertTrue(
                newAccountNumber.matches("\\d+"),
                "Invalid generated account number: "
                + newAccountNumber
        );

        System.out.println(
                "Generated account number: "
                + newAccountNumber
        );

        System.out.println(
                "TC_OA_010 - Generated account number : PASSED"
        );

        // ======================================
        // TC_OA_011 - Account ID uniqueness
        // ======================================

        Assert.assertFalse(
                accountIdsBefore.contains(newAccountNumber),
                "Generated account number already existed"
        );

        System.out.println(
                "TC_OA_011 - Account ID uniqueness : PASSED"
        );

        // ======================================
        // Capture post-creation account state
        // ======================================

        accountsOverviewPage.openAccountsOverview();

        List<AccountData> accountsAfter =
                accountsOverviewPage.getAllAccounts();

        List<String> accountIdsAfter =
                accountsAfter.stream()
                        .map(AccountData::getAccountNumber)
                        .toList();

        int accountCountAfter =
                accountsAfter.size();

        System.out.println(
                "Account IDs after creation: "
                + accountIdsAfter
        );

        System.out.println(
                "Account count after creation: "
                + accountCountAfter
        );

        // ======================================
        // TC_OA_012 - New account visibility
        // ======================================

        Assert.assertTrue(
                accountIdsAfter.contains(newAccountNumber),
                "New account is missing from Accounts Overview"
        );

        Assert.assertTrue(
                accountIdsAfter.containsAll(accountIdsBefore),
                "One or more existing accounts are missing"
        );

        System.out.println(
                "TC_OA_012 - New account visibility : PASSED"
        );

        // ======================================
        // TC_OA_013 - Account count increment
        // ======================================

        Assert.assertEquals(
                accountCountAfter,
                accountCountBefore + 1,
                "Account count did not increase by exactly one"
        );

        Assert.assertEquals(
                new HashSet<>(accountIdsAfter).size(),
                accountCountAfter,
                "Duplicate account IDs detected"
        );

        System.out.println(
                "TC_OA_013 - Account count increment : PASSED"
        );

        // ======================================
        // Retrieve individual account snapshots
        // ======================================

        AccountData newAccount =
                findAccountByNumber(
                        accountsAfter,
                        newAccountNumber
                );

        AccountData fundingAccountAfter =
                findAccountByNumber(
                        accountsAfter,
                        fundingAccountNumber
                );

        BigDecimal displayedTotalAfter =
                accountsOverviewPage.getDisplayedTotalBalance();

        // ======================================
        // TC_OA_015 to TC_OA_019
        // Financial validation
        // ======================================

        validateNewAccountBalances(
                newAccount,
                minimumDeposit
        );

        validateFundingAccountBalances(
                fundingAccountBefore,
                fundingAccountAfter,
                minimumDeposit
        );

        validateUnrelatedAccounts(
                accountsBefore,
                accountsAfter,
                fundingAccountNumber
        );

        validateTotalBalanceConservation(
                totalBalanceBefore,
                accountsAfter,
                displayedTotalAfter
        );

        // ======================================
        // TC_OA_014 - Account type consistency
        // ======================================

        accountsOverviewPage.openAccountDetails(
                newAccountNumber
        );

        Assert.assertEquals(
                accountDetailsPage.getAccountNumber(),
                newAccountNumber,
                "Account Details number is incorrect"
        );

        Assert.assertEquals(
                accountDetailsPage.getAccountType(),
                accountType,
                "Created account type is incorrect"
        );

        System.out.println(
                "Expected account type: " + accountType
        );

        System.out.println(
                "Actual account type: "
                + accountDetailsPage.getAccountType()
        );

        System.out.println(
                "TC_OA_014 - Account type consistency : PASSED"
        );

        // ======================================
        // Cross-page financial consistency
        // ======================================

        assertAmountEquals(
                accountDetailsPage.getBalance(),
                newAccount.getBalance(),
                "New account Details balance consistency"
        );

        assertAmountEquals(
                accountDetailsPage.getAvailableBalance(),
                newAccount.getAvailableAmount(),
                "New account Details available balance consistency"
        );

        // ======================================
        // TC_OA_020 - Initial credit transaction
        // Capture immutable transaction snapshot
        // ======================================

        TransactionData initialTransaction =
                validateInitialCreditTransaction(
                        minimumDeposit
                );

        // ======================================
        // Funding account Details consistency
        // ======================================

        accountsOverviewPage.openAccountsOverview();

        accountsOverviewPage.openAccountDetails(
                fundingAccountNumber
        );

        Assert.assertEquals(
                accountDetailsPage.getAccountNumber(),
                fundingAccountNumber,
                "Incorrect funding account Details page"
        );

        assertAmountEquals(
                accountDetailsPage.getBalance(),
                fundingAccountAfter.getBalance(),
                "Funding account Details balance consistency"
        );

        assertAmountEquals(
                accountDetailsPage.getAvailableBalance(),
                fundingAccountAfter.getAvailableAmount(),
                "Funding account Details available balance consistency"
        );

        // ======================================
        // TC_OA_021 - Account persistence
        // ======================================

        validateAccountPersistence(
                customer,
                accountsAfter,
                newAccountNumber,
                accountType,
                initialTransaction
        );

        // ======================================
        // Final workflow result
        // ======================================

        System.out.println(
                testCaseId + " - Create "
                + accountType
                + " account with financial and persistence validation"
                + " : PASSED"
        );

        System.out.println(
                "========================================"
        );
    }

    // ==========================================
    // TC_OA_015 and TC_OA_016
    // Validate new account balances
    // ==========================================

    private void validateNewAccountBalances(
            AccountData newAccount,
            BigDecimal minimumDeposit) {

        assertAmountEquals(
                newAccount.getBalance(),
                minimumDeposit,
                "New account initial balance"
        );

        System.out.println(
                "TC_OA_015 - Initial balance : PASSED"
        );

        assertAmountEquals(
                newAccount.getAvailableAmount(),
                minimumDeposit,
                "New account available amount"
        );

        System.out.println(
                "TC_OA_016 - Initial available amount : PASSED"
        );
    }

    // ==========================================
    // TC_OA_017 and TC_OA_018
    // Validate funding account deductions
    // ==========================================

    private void validateFundingAccountBalances(
            AccountData fundingAccountBefore,
            AccountData fundingAccountAfter,
            BigDecimal minimumDeposit) {

        BigDecimal expectedFundingBalance =
                fundingAccountBefore
                        .getBalance()
                        .subtract(minimumDeposit);

        BigDecimal expectedAvailableAmount =
                fundingAccountBefore
                        .getAvailableAmount()
                        .subtract(minimumDeposit);

        assertAmountEquals(
                fundingAccountAfter.getBalance(),
                expectedFundingBalance,
                "Funding account balance after deduction"
        );

        System.out.println(
                "TC_OA_017 - Funding balance deduction : PASSED"
        );

        assertAmountEquals(
                fundingAccountAfter.getAvailableAmount(),
                expectedAvailableAmount,
                "Funding account available amount after deduction"
        );

        System.out.println(
                "TC_OA_018 - Funding available deduction : PASSED"
        );
    }

    // ==========================================
    // Validate unrelated existing accounts
    // ==========================================

    private void validateUnrelatedAccounts(
            List<AccountData> accountsBefore,
            List<AccountData> accountsAfter,
            String fundingAccountNumber) {

        int validatedAccounts = 0;

        for (AccountData previousAccount : accountsBefore) {

            if (previousAccount.getAccountNumber()
                    .equals(fundingAccountNumber)) {

                continue;
            }

            AccountData currentAccount =
                    findAccountByNumber(
                            accountsAfter,
                            previousAccount.getAccountNumber()
                    );

            assertAmountEquals(
                    currentAccount.getBalance(),
                    previousAccount.getBalance(),
                    "Unrelated account balance: "
                    + previousAccount.getAccountNumber()
            );

            assertAmountEquals(
                    currentAccount.getAvailableAmount(),
                    previousAccount.getAvailableAmount(),
                    "Unrelated account available amount: "
                    + previousAccount.getAccountNumber()
            );

            validatedAccounts++;
        }

        System.out.println(
                "Unrelated accounts validated: "
                + validatedAccounts
        );
    }

    // ==========================================
    // TC_OA_019 - Total balance conservation
    // ==========================================

    private void validateTotalBalanceConservation(
            BigDecimal totalBalanceBefore,
            List<AccountData> accountsAfter,
            BigDecimal displayedTotalAfter) {

        BigDecimal calculatedTotalAfter =
                calculateTotalBalance(accountsAfter);

        assertAmountEquals(
                calculatedTotalAfter,
                totalBalanceBefore,
                "Total balance conservation"
        );

        assertAmountEquals(
                displayedTotalAfter,
                calculatedTotalAfter,
                "Post-creation displayed total reconciliation"
        );

        BigDecimal difference =
                calculatedTotalAfter
                        .subtract(totalBalanceBefore);

        System.out.println(
                "Total balance before: $"
                + totalBalanceBefore.toPlainString()
        );

        System.out.println(
                "Total balance after: $"
                + calculatedTotalAfter.toPlainString()
        );

        System.out.println(
                "Financial discrepancy: $"
                + difference.toPlainString()
        );

        System.out.println(
                "TC_OA_019 - Total balance conservation : PASSED"
        );
    }

    // ==========================================
    // TC_OA_020 - Initial credit transaction
    // Returns transaction snapshot for
    // persistence validation
    // ==========================================

    private TransactionData validateInitialCreditTransaction(
            BigDecimal minimumDeposit) {

        List<TransactionData> transactions =
                accountDetailsPage.getAllTransactions();

        Assert.assertFalse(
                transactions.isEmpty(),
                "New account has no initial transaction"
        );

        Assert.assertTrue(
                accountDetailsPage.isTransactionTableDisplayed(),
                "Transaction table is not displayed"
        );

        List<String> expectedHeaders =
                List.of(
                        "Date",
                        "Transaction",
                        "Debit (-)",
                        "Credit (+)"
                );

        Assert.assertEquals(
                accountDetailsPage.getTransactionColumnHeaders(),
                expectedHeaders,
                "Transaction table headers are incorrect"
        );

        Assert.assertEquals(
                transactions.size(),
                1,
                "Expected exactly one initial transaction"
        );

        TransactionData initialTransaction =
                transactions.get(0);

        Assert.assertTrue(
                initialTransaction.getTransactionId()
                        .matches("\\d+"),
                "Invalid initial transaction ID"
        );

        Assert.assertNotNull(
                initialTransaction.getTransactionDate(),
                "Transaction date is missing"
        );

        Assert.assertEquals(
                initialTransaction.getDescription(),
                "Funds Transfer Received",
                "Initial transaction description is incorrect"
        );

        Assert.assertTrue(
                initialTransaction.isCreditTransaction(),
                "Initial transaction is not a valid credit"
        );

        Assert.assertFalse(
                initialTransaction.isDebitTransaction(),
                "Initial transaction incorrectly classified as debit"
        );

        assertAmountEquals(
                initialTransaction.getCreditAmount(),
                minimumDeposit,
                "Initial transaction credit amount"
        );

        assertAmountEquals(
                initialTransaction.getDebitAmount(),
                BigDecimal.ZERO,
                "Initial transaction debit amount"
        );

        System.out.println(
                "Transaction ID: "
                + initialTransaction.getTransactionId()
        );

        System.out.println(
                "Transaction date: "
                + initialTransaction.getTransactionDate()
        );

        System.out.println(
                "Transaction description: "
                + initialTransaction.getDescription()
        );

        System.out.println(
                "Transaction credit: $"
                + initialTransaction
                        .getCreditAmount().toPlainString()
        );

        System.out.println(
                "Transaction debit: $"
                + initialTransaction
                        .getDebitAmount().toPlainString()
        );

        System.out.println(
                "TC_OA_020 - Initial credit transaction : PASSED"
        );

        return initialTransaction;
    }

    // ==========================================
    // TC_OA_021 - Account persistence
    // ==========================================

    private void validateAccountPersistence(
            CustomerData customer,
            List<AccountData> accountsBeforeLogout,
            String newAccountNumber,
            String expectedAccountType,
            TransactionData transactionBeforeLogout) {

        System.out.println(
                "----------------------------------------"
        );

        System.out.println(
                "TC_OA_021 - Starting account persistence validation"
        );

        // ======================================
        // Capture expected account state
        // ======================================

        List<String> expectedAccountIds =
                accountsBeforeLogout.stream()
                        .map(AccountData::getAccountNumber)
                        .toList();

        BigDecimal expectedTotalBalance =
                calculateTotalBalance(accountsBeforeLogout);

        // ======================================
        // Logout
        // ======================================

        accountsOverviewPage.logout();

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Login form is not displayed after logout"
        );

        System.out.println(
                "Customer logged out successfully"
        );

        // ======================================
        // Re-login with generated credentials
        // ======================================

        loginPage.login(
                customer.getUsername(),
                customer.getPassword()
        );

        EnvironmentValidator
                .validateApplicationAvailability(driver);

        accountsOverviewPage.openAccountsOverview();

        System.out.println(
                "Customer re-authenticated successfully"
        );

        // ======================================
        // Retrieve persisted accounts
        // ======================================

        List<AccountData> accountsAfterLogin =
                accountsOverviewPage.getAllAccounts();

        List<String> actualAccountIds =
                accountsAfterLogin.stream()
                        .map(AccountData::getAccountNumber)
                        .toList();

        System.out.println(
                "Account IDs before logout: "
                + expectedAccountIds
        );

        System.out.println(
                "Account IDs after re-login: "
                + actualAccountIds
        );

        // ======================================
        // Validate account count and membership
        // ======================================

        Assert.assertEquals(
                accountsAfterLogin.size(),
                accountsBeforeLogout.size(),
                "Account count changed after re-login"
        );

        Assert.assertEquals(
                new HashSet<>(actualAccountIds).size(),
                actualAccountIds.size(),
                "Duplicate account IDs after re-login"
        );

        Assert.assertEquals(
                new HashSet<>(actualAccountIds),
                new HashSet<>(expectedAccountIds),
                "Account membership changed after re-login"
        );

        Assert.assertTrue(
                actualAccountIds.contains(newAccountNumber),
                "Newly created account is missing after re-login"
        );

        System.out.println(
                "Account count and membership persistence : PASSED"
        );

        // ======================================
        // Validate all account balances
        // ======================================

        for (AccountData expectedAccount
                : accountsBeforeLogout) {

            AccountData actualAccount =
                    findAccountByNumber(
                            accountsAfterLogin,
                            expectedAccount.getAccountNumber()
                    );

            assertAmountEquals(
                    actualAccount.getBalance(),
                    expectedAccount.getBalance(),
                    "Persisted balance for account "
                    + expectedAccount.getAccountNumber()
            );

            assertAmountEquals(
                    actualAccount.getAvailableAmount(),
                    expectedAccount.getAvailableAmount(),
                    "Persisted available amount for account "
                    + expectedAccount.getAccountNumber()
            );
        }

        // ======================================
        // Validate total balance persistence
        // ======================================

        BigDecimal actualTotalBalance =
                calculateTotalBalance(accountsAfterLogin);

        assertAmountEquals(
                actualTotalBalance,
                expectedTotalBalance,
                "Persisted calculated total balance"
        );

        assertAmountEquals(
                accountsOverviewPage.getDisplayedTotalBalance(),
                expectedTotalBalance,
                "Persisted displayed total balance"
        );

        // ======================================
        // Open newly created account
        // ======================================

        accountsOverviewPage.openAccountDetails(
                newAccountNumber
        );

        Assert.assertEquals(
                accountDetailsPage.getAccountNumber(),
                newAccountNumber,
                "Persisted account number is incorrect"
        );

        Assert.assertEquals(
                accountDetailsPage.getAccountType(),
                expectedAccountType,
                "Persisted account type is incorrect"
        );

        AccountData expectedNewAccount =
                findAccountByNumber(
                        accountsBeforeLogout,
                        newAccountNumber
                );

        assertAmountEquals(
                accountDetailsPage.getBalance(),
                expectedNewAccount.getBalance(),
                "Persisted new account Details balance"
        );

        assertAmountEquals(
                accountDetailsPage.getAvailableBalance(),
                expectedNewAccount.getAvailableAmount(),
                "Persisted new account Details available amount"
        );

        // ======================================
        // Validate persisted transaction history
        // ======================================

        List<TransactionData> transactionsAfterLogin =
                accountDetailsPage.getAllTransactions();

        Assert.assertEquals(
                transactionsAfterLogin.size(),
                1,
                "Initial transaction count changed after re-login"
        );

        TransactionData transactionAfterLogin =
                transactionsAfterLogin.get(0);

        Assert.assertEquals(
                transactionAfterLogin.getTransactionId(),
                transactionBeforeLogout.getTransactionId(),
                "Transaction ID changed after re-login"
        );

        Assert.assertEquals(
                transactionAfterLogin.getTransactionDate(),
                transactionBeforeLogout.getTransactionDate(),
                "Transaction date changed after re-login"
        );

        Assert.assertEquals(
                transactionAfterLogin.getDescription(),
                transactionBeforeLogout.getDescription(),
                "Transaction description changed after re-login"
        );

        assertAmountEquals(
                transactionAfterLogin.getCreditAmount(),
                transactionBeforeLogout.getCreditAmount(),
                "Persisted transaction credit amount"
        );

        assertAmountEquals(
                transactionAfterLogin.getDebitAmount(),
                transactionBeforeLogout.getDebitAmount(),
                "Persisted transaction debit amount"
        );

        Assert.assertTrue(
                transactionAfterLogin.isCreditTransaction(),
                "Persisted transaction is not a valid credit"
        );

        System.out.println(
                "Transaction ID before logout: "
                + transactionBeforeLogout.getTransactionId()
        );

        System.out.println(
                "Transaction ID after re-login: "
                + transactionAfterLogin.getTransactionId()
        );

        System.out.println(
                "Account type after re-login: "
                + accountDetailsPage.getAccountType()
        );

        System.out.println(
                "Transaction persistence : PASSED"
        );

        System.out.println(
                "TC_OA_021 - Account persistence : PASSED"
        );

        System.out.println(
                "----------------------------------------"
        );
    }

    // ==========================================
    // Reusable account lookup
    // ==========================================

    private AccountData findAccountByNumber(
            List<AccountData> accounts,
            String accountNumber) {

        return accounts.stream()
                .filter(account ->
                    account.getAccountNumber()
                            .equals(accountNumber)
                )
                .findFirst()
                .orElseThrow(() ->
                    new IllegalStateException(
                        "Account not found: " + accountNumber
                    )
                );
    }

    // ==========================================
    // Calculate total from captured snapshot
    // ==========================================

    private BigDecimal calculateTotalBalance(
            List<AccountData> accounts) {

        return accounts.stream()
                .map(AccountData::getBalance)
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );
    }

    // ==========================================
    // Reusable monetary assertion
    // ==========================================

    private void assertAmountEquals(
            BigDecimal actual,
            BigDecimal expected,
            String validationMessage) {

        System.out.println(
                validationMessage
                + " | Expected: $"
                + expected.toPlainString()
                + " | Actual: $"
                + actual.toPlainString()
        );

        Assert.assertTrue(
                CurrencyUtils.areAmountsEqual(
                        expected,
                        actual
                ),
                validationMessage
                + " | Expected: $"
                + expected.toPlainString()
                + " | Actual: $"
                + actual.toPlainString()
        );
    }
}
