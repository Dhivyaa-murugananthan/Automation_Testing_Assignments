package com.parabank.tests.ui;

import java.math.BigDecimal;
import java.net.URI;
import java.util.HashSet;
import java.util.List;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.models.AccountData;
import com.parabank.models.PayeeData;
import com.parabank.models.TransactionData;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.TransactionDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.BillPayPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.BillPayPage.PaymentOutcome;
import com.parabank.pages.BillPayPage.FieldError;
import com.parabank.utils.CustomerProvisioningUtils;
import com.parabank.utils.CustomerProvisioningUtils.ProvisionedCustomer;
import com.parabank.utils.TestDataGenerator;
import com.parabank.utils.CurrencyUtils;

public class BillPayTest extends BaseTest {

    private BillPayPage billPayPage;
    private AccountsOverviewPage accountsOverviewPage;

    // ==========================================
    // PAGE OBJECT INITIALIZATION
    // ==========================================

    @BeforeMethod(alwaysRun = true)
    public void initializePageObjects() {

        billPayPage = new BillPayPage(driver);

        accountsOverviewPage =
                new AccountsOverviewPage(driver);
    }

    // ==========================================
    // TC_BP_001 / TC_BP_002
    // Bill Pay navigation and page information
    // ==========================================

    @Test(groups = {
            "bill-pay", "regression", "smoke"
    })
    public void verifyBillPayPageNavigation() {

        provisionCustomerAndOpenBillPay();

        URI currentUri =
                URI.create(driver.getCurrentUrl());

        Assert.assertTrue(
                currentUri.getPath()
                        .endsWith("/billpay.htm"),
                "Bill Pay page URL is incorrect"
        );

        Assert.assertTrue(
                billPayPage.isBillPayFormDisplayed(),
                "Bill Pay form must be displayed"
        );

        Assert.assertEquals(
                billPayPage.getPageHeading(),
                "Bill Payment Service",
                "Bill Pay page heading is incorrect"
        );

        Assert.assertEquals(
                billPayPage.getPageInstructions(),
                "Enter payee information",
                "Bill Pay instructions are incorrect"
        );

        System.out.println(
                "Bill Pay URL: " + driver.getCurrentUrl());

        System.out.println(
                "Page heading: "
                        + billPayPage.getPageHeading());

        System.out.println(
                "TC_BP_001 - Bill Pay navigation: PASSED");

        System.out.println(
                "TC_BP_002 - Page information: PASSED");
    }

    // ==========================================
    // TC_BP_003
    // Bill Pay form controls
    // ==========================================

    @Test(groups = {
            "bill-pay", "regression", "smoke"
    })
    public void verifyBillPayFormControls() {

        provisionCustomerAndOpenBillPay();

        Assert.assertTrue(
                billPayPage.areFormControlsDisplayed(),
                "All Bill Pay form controls must be visible"
        );

        Assert.assertTrue(
                billPayPage.isSendPaymentButtonEnabled(),
                "Send Payment button must be enabled"
        );

        Assert.assertFalse(
                billPayPage.hasValidationErrors(),
                "Validation errors must not appear initially"
        );

        Assert.assertFalse(
                billPayPage.isPaymentSuccessful(),
                "Payment success must not appear initially"
        );

        Assert.assertFalse(
                billPayPage.isErrorDisplayed(),
                "Application error must not appear initially"
        );

        System.out.println(
                "All Bill Pay form controls are visible");

        System.out.println(
                "Send Payment button is enabled");

        System.out.println(
                "TC_BP_003 - Bill Pay form controls: PASSED");
    }

    // ==========================================
    // TC_BP_004
    // Default form values
    // ==========================================

    @Test(groups = {
            "bill-pay", "regression"
    })
    public void verifyDefaultFormValues() {

        provisionCustomerAndOpenBillPay();

        PayeeData actualPayee =
                billPayPage.getEnteredPayeeDetails();

        PayeeData expectedPayee =
                TestDataGenerator.generateEmptyPayee();

        assertPayeeDetailsEqual(
                actualPayee,
                expectedPayee
        );

        Assert.assertTrue(
                billPayPage.arePayeeFieldsEmpty(),
                "All payee fields must initially be empty"
        );

        Assert.assertEquals(
                billPayPage.getEnteredAmount(),
                "",
                "Payment amount must initially be empty"
        );

        Assert.assertFalse(
                billPayPage.hasValidationErrors(),
                "Empty initial form must not display errors"
        );

        System.out.println(
                "All eight payee fields are empty");

        System.out.println(
                "Payment amount field is empty");

        System.out.println(
                "TC_BP_004 - Default form values: PASSED");
    }

    // ==========================================
    // TC_BP_005
    // Funding account options
    // ==========================================

    @Test(groups = {
            "bill-pay", "regression"
    })
    public void verifyFundingAccountOptions() {

        ProvisionedCustomer customer =
                CustomerProvisioningUtils
                        .provisionCustomerWithTwoAccounts(driver);

        List<String> expectedAccounts =
                accountsOverviewPage.getAllAccountNumbers();

        Assert.assertEquals(
                expectedAccounts.size(),
                2,
                "Test requires exactly two customer accounts"
        );

        Assert.assertTrue(
                expectedAccounts.contains(
                        customer.getSourceAccountNumber()),
                "Source account is missing from overview"
        );

        Assert.assertTrue(
                expectedAccounts.contains(
                        customer.getDestinationAccountNumber()),
                "Destination account is missing from overview"
        );

        billPayPage.openBillPayPage();

        List<String> actualAccounts =
                billPayPage.getFundingAccountOptions();

        assertFundingAccountsEqual(
                actualAccounts,
                expectedAccounts
        );

        System.out.println(
                "Overview account IDs: "
                        + expectedAccounts);

        System.out.println(
                "Bill Pay funding accounts: "
                        + actualAccounts);

        System.out.println(
                "TC_BP_005 - Funding account options: PASSED");
    }

    // ==========================================
    // TC_BP_006
    // Default funding account
    // ==========================================

    @Test(groups = {
            "bill-pay", "regression"
    })
    public void verifyDefaultFundingAccount() {

        CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);

        List<String> expectedAccounts =
                accountsOverviewPage.getAllAccountNumbers();

        Assert.assertEquals(
                expectedAccounts.size(),
                2,
                "Test requires exactly two customer accounts"
        );

        billPayPage.openBillPayPage();

        List<String> fundingAccounts =
                billPayPage.getFundingAccountOptions();

        assertFundingAccountsEqual(
                fundingAccounts,
                expectedAccounts
        );

        String defaultAccount =
                billPayPage.getSelectedFundingAccount();

        Assert.assertTrue(
                expectedAccounts.contains(defaultAccount),
                "Default funding account must belong "
                        + "to the provisioned customer"
        );

        Assert.assertEquals(
                defaultAccount,
                fundingAccounts.get(0),
                "First funding account option "
                        + "must be selected by default"
        );

        System.out.println(
                "Available funding accounts: "
                        + fundingAccounts);

        System.out.println(
                "Default funding account: "
                        + defaultAccount);

        System.out.println(
                "TC_BP_006 - Default funding account: PASSED");
    }

    // ==========================================
    // TC_BP_007
    // Funding account selection
    // ==========================================

    @Test(groups = {
            "bill-pay", "regression"
    })
    public void verifyFundingAccountSelection() {

        ProvisionedCustomer customer =
                CustomerProvisioningUtils
                        .provisionCustomerWithTwoAccounts(driver);

        String sourceAccount =
                customer.getSourceAccountNumber();

        String destinationAccount =
                customer.getDestinationAccountNumber();

        Assert.assertNotEquals(
                sourceAccount,
                destinationAccount,
                "Two distinct accounts are required"
        );

        billPayPage.openBillPayPage();

        assertFundingAccountsEqual(
                billPayPage.getFundingAccountOptions(),
                List.of(sourceAccount, destinationAccount)
        );

        billPayPage.selectFundingAccount(sourceAccount);

        Assert.assertEquals(
                billPayPage.getSelectedFundingAccount(),
                sourceAccount,
                "Source account selection failed"
        );

        billPayPage.selectFundingAccount(destinationAccount);

        Assert.assertEquals(
                billPayPage.getSelectedFundingAccount(),
                destinationAccount,
                "Destination account selection failed"
        );

        billPayPage.selectFundingAccount(sourceAccount);

        Assert.assertEquals(
                billPayPage.getSelectedFundingAccount(),
                sourceAccount,
                "Switching back to source account failed"
        );

        System.out.println(
                "Source account selected: "
                        + sourceAccount);

        System.out.println(
                "Destination account selected: "
                        + destinationAccount);

        System.out.println(
                "Source account reselected: "
                        + sourceAccount);

        System.out.println(
                "TC_BP_007 - Funding account selection: PASSED");
    }

    // ==========================================
    // TC_BP_008
    // Payee details and amount entry
    // ==========================================

    @Test(groups = {
            "bill-pay", "regression"
    })
    public void verifyPayeeDetailsAndAmountEntry() {

        provisionCustomerAndOpenBillPay();

        PayeeData expectedPayee =
                TestDataGenerator.generateValidPayee();

        billPayPage.fillPayeeDetails(expectedPayee);

        PayeeData actualPayee =
                billPayPage.getEnteredPayeeDetails();

        assertPayeeDetailsEqual(
                actualPayee,
                expectedPayee
        );

        // Verify BigDecimal amount entry
        BigDecimal paymentAmount =
                new BigDecimal("50.00");

        billPayPage.enterAmount(paymentAmount);

        Assert.assertEquals(
                billPayPage.getEnteredAmount(),
                "50.00",
                "BigDecimal amount entry is incorrect"
        );

        // Verify raw string amount entry
        billPayPage.enterAmount("125.75");

        Assert.assertEquals(
                billPayPage.getEnteredAmount(),
                "125.75",
                "String amount entry is incorrect"
        );

        // Verify raw precision is preserved
        billPayPage.enterAmount("10.005");

        Assert.assertEquals(
                billPayPage.getEnteredAmount(),
                "10.005",
                "Raw amount precision must be preserved"
        );

        // Verify invalid input can be entered
        // without submitting a financial transaction
        billPayPage.enterAmount("abc");

        Assert.assertEquals(
                billPayPage.getEnteredAmount(),
                "abc",
                "Raw non-numeric input must be preserved"
        );

        billPayPage.clearAmount();

        Assert.assertEquals(
                billPayPage.getEnteredAmount(),
                "",
                "Amount field must be empty after clearing"
        );

        billPayPage.clearPayeeDetails();

        Assert.assertTrue(
                billPayPage.arePayeeFieldsEmpty(),
                "All payee fields must be empty after clearing"
        );

        assertPayeeDetailsEqual(
                billPayPage.getEnteredPayeeDetails(),
                TestDataGenerator.generateEmptyPayee()
        );

        Assert.assertTrue(
                billPayPage.isBillPayFormDisplayed(),
                "Bill Pay form must remain displayed"
        );

        Assert.assertFalse(
                billPayPage.isPaymentSuccessful(),
                "No payment should have been submitted"
        );

        System.out.println(
                "All eight payee fields validated");

        System.out.println(
                "BigDecimal amount entry validated");

        System.out.println(
                "Raw string amount entry validated");

        System.out.println(
                "Excess decimal precision preserved");

        System.out.println(
                "Non-numeric input preserved");

        System.out.println(
                "Payee and amount clearing validated");

        System.out.println(
                "TC_BP_008 - Payee and amount entry: PASSED");
    }

    // ==========================================
    // TC_BP_009 / TC_BP_010
    // Successful bill payment and confirmation
    // ==========================================

    @Test(groups = {"bill-pay", "regression", "smoke", "positive"})
    public void verifySuccessfulBillPayment() {

        CustomerProvisioningUtils.provisionNewCustomer(driver);

        String fundingAccountId = accountsOverviewPage.getFirstAccountNumber();
        BigDecimal paymentAmount = new BigDecimal("50.00");
        PayeeData payee = TestDataGenerator.generateValidPayee();

        billPayPage.openBillPayPage();

        Assert.assertTrue(
                billPayPage.getFundingAccountOptions().contains(fundingAccountId),
                "Funding account must be available");

        System.out.println("Funding account: " + fundingAccountId);
        System.out.println("Payee name: " + payee.getName());
        System.out.println("Payment amount: " + paymentAmount);

        PaymentOutcome outcome = billPayPage.payBill(
                payee, paymentAmount, fundingAccountId);

        assertPaymentConfirmation(outcome, payee, paymentAmount, fundingAccountId);

        System.out.println("TC_BP_009 - Successful bill payment: PASSED");
        System.out.println("TC_BP_010 - Payment confirmation: PASSED");
    }

    // ==========================================
    // TC_BP_011 - TC_BP_014
    // Financial balance changes
    // ==========================================

    @Test(groups = {"bill-pay", "regression", "positive"})
    public void verifyBillPaymentBalanceChanges() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        BigDecimal amount = new BigDecimal("50.00");
        PayeeData payee = TestDataGenerator.generateValidPayee();

        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        AccountData fundingBefore = findAccount(before, fundingId);
        Assert.assertTrue(fundingBefore.getBalance().compareTo(amount) >= 0,
                "Insufficient initial balance for positive test");
        Assert.assertTrue(fundingBefore.getAvailableAmount().compareTo(amount) >= 0,
                "Insufficient initial available balance for positive test");
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");

        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(payee, amount, fundingId);
        assertPaymentConfirmation(outcome, payee, amount, fundingId);

        accountsOverviewPage.openAccountsOverview();
        List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        assertPaymentBalanceChanges(before, after, totalBefore, totalAfter, fundingId, amount);

        System.out.println("TC_BP_011 - Funding balance deduction: PASSED");
        System.out.println("TC_BP_012 - Available balance deduction: PASSED");
        System.out.println("TC_BP_013 - Total balance deduction: PASSED");
        System.out.println("TC_BP_014 - Unrelated balances unchanged: PASSED");
    }

    // TC_BP_015 - TC_BP_017: ledger and transaction details
    @Test(groups = {"bill-pay", "regression", "positive"})
    public void verifyBillPaymentTransactionHistory() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        BigDecimal amount = new BigDecimal("50.00");
        PayeeData payee = TestDataGenerator.generateValidPayee();
        AccountData funding = findAccount(accountsOverviewPage.getAllAccounts(), fundingId);
        Assert.assertTrue(funding.getBalance().compareTo(amount) >= 0);
        Assert.assertTrue(funding.getAvailableAmount().compareTo(amount) >= 0);

        List<TransactionData> before = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(before.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(payee, amount, fundingId);
        assertPaymentConfirmation(outcome, payee, amount, fundingId);

        List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
        assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
        List<TransactionData> after = readLedger(fundingId);
        TransactionData payment = assertNewPaymentTransaction(before, after, payee, amount);
        // readLedger leaves the browser on the funding account activity page.
        new AccountDetailsPage(driver).openTransactionDetails(payment.getTransactionId());
        TransactionDetailsPage details = new TransactionDetailsPage(driver);
        Assert.assertTrue(details.isTransactionDetailsDisplayed());
        Assert.assertEquals(details.getTransactionId(), payment.getTransactionId());
        Assert.assertEquals(details.getTransactionDate(), payment.getTransactionDate());
        Assert.assertEquals(details.getDescription(), payment.getDescription());
        Assert.assertEquals(details.getTransactionType(), "Debit");
        Assert.assertTrue(details.isCurrencyFormatValid());
        assertAmountEquals(details.getAmount(), amount, "Transaction details amount");
        System.out.println("TC_BP_015 - New debit transaction: PASSED");
        System.out.println("TC_BP_016 - Existing transactions preserved: PASSED");
        System.out.println("TC_BP_017 - Individual transaction details: PASSED");
    }

    // TC_BP_018: payment persistence after logout and relogin
    @Test(groups = {"bill-pay", "regression", "positive", "persistence"})
    public void verifyBillPaymentPersistenceAfterRelogin() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        BigDecimal amount = new BigDecimal("50.00");
        PayeeData payee = TestDataGenerator.generateValidPayee();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        AccountData funding = findAccount(before, fundingId);
        Assert.assertTrue(funding.getBalance().compareTo(amount) >= 0);
        Assert.assertTrue(funding.getAvailableAmount().compareTo(amount) >= 0);
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);

        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        assertPaymentConfirmation(billPayPage.payBill(payee, amount, fundingId),
                payee, amount, fundingId);
        accountsOverviewPage.openAccountsOverview();
        List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        assertPaymentBalanceChanges(before, after, totalBefore, totalAfter, fundingId, amount);
        List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
        assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
        List<TransactionData> fundingAfter = readLedger(fundingId);
        TransactionData payment = assertNewPaymentTransaction(fundingBefore, fundingAfter, payee, amount);

        accountsOverviewPage.logout();
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginFormDisplayed(), "Login form must appear after logout");
        System.out.println("Logout verified");
        loginPage.login(customer.customer().getUsername(), customer.customer().getPassword());
        accountsOverviewPage.openAccountsOverview();
        Assert.assertEquals(accountsOverviewPage.getPageHeading(), "Accounts Overview");
        System.out.println("Relogin verified");
        List<AccountData> persisted = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal persistedTotal = accountsOverviewPage.getDisplayedTotalBalance();
        assertPaymentBalanceChanges(before, persisted, totalBefore, persistedTotal, fundingId, amount);
        assertPaymentBalanceChanges(after, persisted, totalAfter, persistedTotal, fundingId, BigDecimal.ZERO);
        assertLedgerUnchanged(unrelatedAfter, readLedger(unrelatedId), unrelatedId);
        assertLedgerUnchanged(fundingAfter, readLedger(fundingId), fundingId);

        new AccountDetailsPage(driver).openTransactionDetails(payment.getTransactionId());
        TransactionDetailsPage details = new TransactionDetailsPage(driver);
        Assert.assertTrue(details.isTransactionDetailsDisplayed());
        Assert.assertEquals(details.getTransactionId(), payment.getTransactionId());
        Assert.assertEquals(details.getTransactionDate(), payment.getTransactionDate());
        Assert.assertEquals(details.getDescription(), payment.getDescription());
        Assert.assertEquals(details.getTransactionType(), "Debit");
        Assert.assertTrue(details.isCurrencyFormatValid());
        assertAmountEquals(details.getAmount(), amount, "Persisted transaction amount");
        System.out.println("Persisted payment transaction ID: " + payment.getTransactionId());
        System.out.println("TC_BP_018 - Payment persistence after relogin: PASSED");
    }

    // TC_BP_019, TC_BP_024, TC_BP_025: reject empty payment without side effects
    @Test(groups = {"bill-pay", "regression", "negative"})
    public void verifyAllMandatoryFieldsEmpty() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");

        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        Assert.assertTrue(billPayPage.arePayeeFieldsEmpty());
        Assert.assertEquals(billPayPage.getEnteredAmount(), "");
        PaymentOutcome outcome = billPayPage.payBill(
                TestDataGenerator.generateEmptyPayee(), "", fundingId);
        Assert.assertEquals(outcome, PaymentOutcome.VALIDATION_ERROR);
        Assert.assertTrue(billPayPage.isBillPayFormDisplayed());
        Assert.assertFalse(billPayPage.isPaymentSuccessful());
        Assert.assertFalse(billPayPage.isErrorDisplayed());

        assertFieldError(FieldError.PAYEE_NAME_REQUIRED, "Payee name is required.");
        assertFieldError(FieldError.ADDRESS_REQUIRED, "Address is required.");
        assertFieldError(FieldError.CITY_REQUIRED, "City is required.");
        assertFieldError(FieldError.STATE_REQUIRED, "State is required.");
        assertFieldError(FieldError.ZIP_CODE_REQUIRED, "Zip Code is required.");
        assertFieldError(FieldError.PHONE_REQUIRED, "Phone number is required.");
        assertFieldError(FieldError.ACCOUNT_REQUIRED, "Account number is required.");
        assertFieldError(FieldError.VERIFY_ACCOUNT_REQUIRED, "Account number is required.");
        assertFieldError(FieldError.AMOUNT_REQUIRED, "The amount cannot be empty.");
        Assert.assertEquals(billPayPage.getVisibleValidationErrors().size(), 9,
                "Expected exactly nine mandatory-field errors");

        accountsOverviewPage.openAccountsOverview();
        assertPaymentBalanceChanges(before, accountsOverviewPage.getAllAccounts(),
                totalBefore, accountsOverviewPage.getDisplayedTotalBalance(),
                fundingId, BigDecimal.ZERO);
        assertLedgerUnchanged(fundingBefore, readLedger(fundingId), fundingId);
        assertLedgerUnchanged(unrelatedBefore, readLedger(unrelatedId), unrelatedId);
        System.out.println("TC_BP_019 - All mandatory fields empty: PASSED");
        System.out.println("TC_BP_024 - Rejected payment balances unchanged: PASSED");
        System.out.println("TC_BP_025 - Rejected payment ledgers unchanged: PASSED");
    }

    @DataProvider(name = "mandatoryFieldData", parallel = false)
    public Object[][] mandatoryFieldData() {
        return new Object[][] {
            {FieldError.PAYEE_NAME_REQUIRED, "Payee name is required."},
            {FieldError.ADDRESS_REQUIRED, "Address is required."},
            {FieldError.CITY_REQUIRED, "City is required."},
            {FieldError.STATE_REQUIRED, "State is required."},
            {FieldError.ZIP_CODE_REQUIRED, "Zip Code is required."},
            {FieldError.PHONE_REQUIRED, "Phone number is required."},
            {FieldError.ACCOUNT_REQUIRED, "Account number is required."},
            {FieldError.VERIFY_ACCOUNT_REQUIRED, "Account number is required."},
            {FieldError.AMOUNT_REQUIRED, "The amount cannot be empty."}
        };
    }

    @Test(dataProvider = "mandatoryFieldData",
            groups = {"bill-pay", "regression", "negative"})
    public void verifyIndividualMandatoryFieldValidation(
            FieldError field, String expectedMessage) {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");

        PayeeData payee = TestDataGenerator.generateValidPayee();
        String amount = "50.00";
        switch (field) {
            case PAYEE_NAME_REQUIRED -> payee.setName("");
            case ADDRESS_REQUIRED -> payee.setAddress("");
            case CITY_REQUIRED -> payee.setCity("");
            case STATE_REQUIRED -> payee.setState("");
            case ZIP_CODE_REQUIRED -> payee.setZipCode("");
            case PHONE_REQUIRED -> payee.setPhoneNumber("");
            case ACCOUNT_REQUIRED -> payee.setAccountNumber("");
            case VERIFY_ACCOUNT_REQUIRED -> payee.setVerifyAccountNumber("");
            case AMOUNT_REQUIRED -> amount = "";
            default -> throw new IllegalArgumentException("Unsupported mandatory field: " + field);
        }
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(payee, amount, fundingId);
        Assert.assertEquals(outcome, PaymentOutcome.VALIDATION_ERROR,
                "Expected validation rejection for " + field);
        Assert.assertTrue(billPayPage.isBillPayFormDisplayed());
        Assert.assertFalse(billPayPage.isPaymentSuccessful());
        Assert.assertFalse(billPayPage.isErrorDisplayed());
        assertFieldError(field, expectedMessage);
        System.out.println("Visible validation errors: " + billPayPage.getVisibleValidationErrors());

        accountsOverviewPage.openAccountsOverview();
        assertPaymentBalanceChanges(before, accountsOverviewPage.getAllAccounts(),
                totalBefore, accountsOverviewPage.getDisplayedTotalBalance(),
                fundingId, BigDecimal.ZERO);
        assertLedgerUnchanged(fundingBefore, readLedger(fundingId), fundingId);
        assertLedgerUnchanged(unrelatedBefore, readLedger(unrelatedId), unrelatedId);
        System.out.println("TC_BP_020 - " + field + ": PASSED");
        System.out.println("TC_BP_024 - Rejected payment balances unchanged: PASSED");
        System.out.println("TC_BP_025 - Rejected payment ledgers unchanged: PASSED");
    }

    @Test(groups = {"bill-pay", "regression", "negative"})
    public void verifyPayeeAccountMismatchRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");

        PayeeData payee = TestDataGenerator.generateValidPayee();
        String amount = "50.00";
        String accountNumber = payee.getAccountNumber();
        String verifyAccountNumber = accountNumber.equals("987654")
                ? "987655" : "987654";
        payee.setVerifyAccountNumber(verifyAccountNumber);
        Assert.assertTrue(accountNumber.matches("[0-9]+"));
        Assert.assertTrue(verifyAccountNumber.matches("[0-9]+"));
        Assert.assertNotEquals(accountNumber, verifyAccountNumber);
        System.out.println("Payee account: " + accountNumber);
        System.out.println("Verify account: " + verifyAccountNumber);
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(payee, amount, fundingId);
        Assert.assertEquals(outcome, PaymentOutcome.VALIDATION_ERROR,
                "Expected account mismatch rejection");
        Assert.assertTrue(billPayPage.isBillPayFormDisplayed());
        Assert.assertFalse(billPayPage.isPaymentSuccessful());
        Assert.assertFalse(billPayPage.isErrorDisplayed());
        assertFieldError(FieldError.ACCOUNT_MISMATCH, "The account numbers do not match.");
        Assert.assertEquals(billPayPage.getVisibleValidationErrors(),
                List.of("The account numbers do not match."),
                "Only account mismatch validation should be displayed");
        System.out.println("Visible validation errors: " + billPayPage.getVisibleValidationErrors());

        accountsOverviewPage.openAccountsOverview();
        assertPaymentBalanceChanges(before, accountsOverviewPage.getAllAccounts(),
                totalBefore, accountsOverviewPage.getDisplayedTotalBalance(),
                fundingId, BigDecimal.ZERO);
        assertLedgerUnchanged(fundingBefore, readLedger(fundingId), fundingId);
        assertLedgerUnchanged(unrelatedBefore, readLedger(unrelatedId), unrelatedId);
        System.out.println("TC_BP_021 - Payee account mismatch: PASSED");
        System.out.println("TC_BP_024 - Rejected payment balances unchanged: PASSED");
        System.out.println("TC_BP_025 - Rejected payment ledgers unchanged: PASSED");
    }

    @Test(groups = {"bill-pay", "regression", "negative"})
    public void verifyNonNumericPayeeAccountRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");

        PayeeData payee = TestDataGenerator.generateValidPayee();
        String amount = "50.00";
        payee.setAccountNumber("ABC123");
        payee.setVerifyAccountNumber("ABC123");
        Assert.assertEquals(payee.getAccountNumber(), payee.getVerifyAccountNumber());
        Assert.assertFalse(payee.getAccountNumber().matches("[0-9]+"));
        System.out.println("Payee account: " + payee.getAccountNumber());
        System.out.println("Verify account: " + payee.getVerifyAccountNumber());
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(payee, amount, fundingId);
        Assert.assertEquals(outcome, PaymentOutcome.VALIDATION_ERROR,
                "Expected non-numeric account rejection");
        Assert.assertTrue(billPayPage.isBillPayFormDisplayed());
        Assert.assertFalse(billPayPage.isPaymentSuccessful());
        Assert.assertFalse(billPayPage.isErrorDisplayed());
        assertFieldError(FieldError.ACCOUNT_INVALID, "Please enter a valid number.");
        assertFieldError(FieldError.VERIFY_ACCOUNT_INVALID, "Please enter a valid number.");
        Assert.assertEquals(billPayPage.getVisibleValidationErrors(),
                List.of("Please enter a valid number.", "Please enter a valid number."),
                "Only the two numeric validation errors should be displayed");
        System.out.println("Visible validation errors: " + billPayPage.getVisibleValidationErrors());

        accountsOverviewPage.openAccountsOverview();
        assertPaymentBalanceChanges(before, accountsOverviewPage.getAllAccounts(),
                totalBefore, accountsOverviewPage.getDisplayedTotalBalance(),
                fundingId, BigDecimal.ZERO);
        assertLedgerUnchanged(fundingBefore, readLedger(fundingId), fundingId);
        assertLedgerUnchanged(unrelatedBefore, readLedger(unrelatedId), unrelatedId);
        System.out.println("TC_BP_022 - Non-numeric payee account: PASSED");
        System.out.println("TC_BP_024 - Rejected payment balances unchanged: PASSED");
        System.out.println("TC_BP_025 - Rejected payment ledgers unchanged: PASSED");
    }

    @Test(groups = {"bill-pay", "regression", "negative"})
    public void verifyNonNumericAmountRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");

        PayeeData payee = TestDataGenerator.generateValidPayee();
        String amount = "abc";
        Assert.assertTrue(payee.getAccountNumber().matches("[0-9]+"));
        Assert.assertEquals(payee.getAccountNumber(), payee.getVerifyAccountNumber());
        System.out.println("Payment amount: " + amount);
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(payee, amount, fundingId);
        Assert.assertEquals(outcome, PaymentOutcome.VALIDATION_ERROR,
                "Expected non-numeric amount rejection");
        Assert.assertTrue(billPayPage.isBillPayFormDisplayed());
        Assert.assertFalse(billPayPage.isPaymentSuccessful());
        Assert.assertFalse(billPayPage.isErrorDisplayed());
        assertFieldError(FieldError.AMOUNT_INVALID, "Please enter a valid amount.");
        Assert.assertEquals(billPayPage.getVisibleValidationErrors(),
                List.of("Please enter a valid amount."),
                "Only amount validation should be displayed");
        System.out.println("Visible validation errors: " + billPayPage.getVisibleValidationErrors());

        accountsOverviewPage.openAccountsOverview();
        assertPaymentBalanceChanges(before, accountsOverviewPage.getAllAccounts(),
                totalBefore, accountsOverviewPage.getDisplayedTotalBalance(),
                fundingId, BigDecimal.ZERO);
        assertLedgerUnchanged(fundingBefore, readLedger(fundingId), fundingId);
        assertLedgerUnchanged(unrelatedBefore, readLedger(unrelatedId), unrelatedId);
        System.out.println("TC_BP_023 - Non-numeric payment amount: PASSED");
        System.out.println("TC_BP_024 - Rejected payment balances unchanged: PASSED");
        System.out.println("TC_BP_025 - Rejected payment ledgers unchanged: PASSED");
    }

    // TC_BP_026: smallest positive two-decimal payment
    @Test(groups = {"bill-pay", "regression", "positive", "boundary"})
    public void verifyMinimumAmountPayment() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        BigDecimal amount = new BigDecimal("0.01");
        PayeeData payee = TestDataGenerator.generateValidPayee();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        AccountData funding = findAccount(before, fundingId);
        Assert.assertTrue(funding.getBalance().compareTo(amount) >= 0);
        Assert.assertTrue(funding.getAvailableAmount().compareTo(amount) >= 0);
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);

        Assert.assertFalse(fundingBefore.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        assertPaymentConfirmation(billPayPage.payBill(payee, amount, fundingId),
                payee, amount, fundingId);
        accountsOverviewPage.openAccountsOverview();
        List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        assertPaymentBalanceChanges(before, after, totalBefore, totalAfter, fundingId, amount);
        List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
        assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
        List<TransactionData> fundingAfter = readLedger(fundingId);
        TransactionData payment = assertNewPaymentTransaction(fundingBefore, fundingAfter, payee, amount);

        new AccountDetailsPage(driver).openTransactionDetails(payment.getTransactionId());
        TransactionDetailsPage details = new TransactionDetailsPage(driver);
        Assert.assertTrue(details.isTransactionDetailsDisplayed());
        Assert.assertEquals(details.getTransactionId(), payment.getTransactionId());
        Assert.assertEquals(details.getTransactionDate(), payment.getTransactionDate());
        Assert.assertEquals(details.getDescription(), payment.getDescription());
        Assert.assertEquals(details.getTransactionType(), "Debit");
        Assert.assertTrue(details.isCurrencyFormatValid());
        assertAmountEquals(details.getAmount(), amount, "Transaction details amount");
        System.out.println("TC_BP_026 - Minimum payment amount: PASSED");
    }

    @Test(groups = {"bill-pay", "regression", "positive", "boundary"})
    public void verifyExactAvailableBalancePayment() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        PayeeData payee = TestDataGenerator.generateValidPayee();
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        AccountData funding = findAccount(before, fundingId);
        BigDecimal amount = funding.getAvailableAmount().setScale(2);
        Assert.assertTrue(amount.signum() > 0, "Positive available balance required");
        assertAmountEquals(funding.getBalance(), amount, "Initial funding balance equals available balance");
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);

        Assert.assertFalse(fundingBefore.isEmpty(), "Existing funding ledger required");
        Assert.assertFalse(unrelatedBefore.isEmpty(), "Existing unrelated ledger required");
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        assertPaymentConfirmation(billPayPage.payBill(payee, amount, fundingId),
                payee, amount, fundingId);
        accountsOverviewPage.openAccountsOverview();
        List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        assertPaymentBalanceChanges(before, after, totalBefore, totalAfter, fundingId, amount);
        AccountData remaining = findAccount(after, fundingId);
        assertAmountEquals(remaining.getBalance(), BigDecimal.ZERO, "Remaining funding balance");
        assertAmountEquals(remaining.getAvailableAmount(), BigDecimal.ZERO, "Remaining available amount");
        List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
        assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
        List<TransactionData> fundingAfter = readLedger(fundingId);
        TransactionData payment = assertNewPaymentTransaction(fundingBefore, fundingAfter, payee, amount);

        new AccountDetailsPage(driver).openTransactionDetails(payment.getTransactionId());
        TransactionDetailsPage details = new TransactionDetailsPage(driver);
        Assert.assertTrue(details.isTransactionDetailsDisplayed());
        Assert.assertEquals(details.getTransactionId(), payment.getTransactionId());
        Assert.assertEquals(details.getTransactionDate(), payment.getTransactionDate());
        Assert.assertEquals(details.getDescription(), payment.getDescription());
        Assert.assertEquals(details.getTransactionType(), "Debit");
        Assert.assertTrue(details.isCurrencyFormatValid());
        assertAmountEquals(details.getAmount(), amount, "Transaction details amount");
        System.out.println("TC_BP_027 - Exact available balance payment: PASSED");
    }

    @Test(groups = {"bill-pay", "known-defect", "negative", "boundary"})
    public void verifyZeroAmountPaymentRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty());
        Assert.assertFalse(unrelatedBefore.isEmpty());
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(
                TestDataGenerator.generateValidPayee(), "0.00", fundingId);
        SoftAssert checks = new SoftAssert();
        System.out.println("BP-ZERO-001 | Payment outcome: " + outcome);
        checks.assertNotEquals(outcome, PaymentOutcome.SUCCESS, "Zero payment must be rejected");
        checks.assertFalse(billPayPage.isPaymentSuccessful(), "Unexpected payment success");
        if (outcome == PaymentOutcome.SUCCESS) {
            System.out.println(billPayPage.getSuccessMessage());
        } else if (outcome == PaymentOutcome.VALIDATION_ERROR) {
            System.out.println(billPayPage.getVisibleValidationErrors());
        } else {
            System.out.println(billPayPage.getErrorMessage());
        }
        accountsOverviewPage.openAccountsOverview();
        List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        try {
            assertPaymentBalanceChanges(before, after, totalBefore, totalAfter,
                    fundingId, BigDecimal.ZERO);
        } catch (AssertionError e) {
            checks.fail("Balance preservation: " + e.getMessage(), e);
        }
        List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
        List<TransactionData> fundingAfter = readLedger(fundingId);
        HashSet<String> oldIds = ledgerIds(fundingBefore);
        for (TransactionData entry : fundingAfter) {
            if (!oldIds.contains(entry.getTransactionId())) {
                System.out.println("Unexpected transaction ID: " + entry.getTransactionId()
                        + " | Description: " + entry.getDescription()
                        + " | Debit column: " + entry.getDebitAmount()
                        + " | Credit column: " + entry.getCreditAmount());
                new AccountDetailsPage(driver).openTransactionDetails(entry.getTransactionId());
                TransactionDetailsPage details = new TransactionDetailsPage(driver);
                System.out.println("Unexpected transaction type: " + details.getTransactionType()
                        + " | Amount: " + details.getAmount());
                break;
            }
        }
        try {
            assertLedgerUnchanged(fundingBefore, fundingAfter, fundingId);
        } catch (AssertionError e) {
            checks.fail("Funding ledger preservation: " + e.getMessage(), e);
        }
        try {
            assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
        } catch (AssertionError e) {
            checks.fail("Unrelated ledger preservation: " + e.getMessage(), e);
        }
        checks.assertAll();
        System.out.println("TC_BP_028 - Zero payment rejected: PASSED");
    }

    @Test(groups = {"bill-pay", "known-defect", "negative", "boundary"})
    public void verifyNegativeAmountPaymentRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty());
        Assert.assertFalse(unrelatedBefore.isEmpty());
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(
                TestDataGenerator.generateValidPayee(), "-10.00", fundingId);
        SoftAssert checks = new SoftAssert();
        System.out.println("BP-NEG-001 | Payment outcome: " + outcome);
        checks.assertNotEquals(outcome, PaymentOutcome.SUCCESS, "Negative payment must be rejected");
        checks.assertFalse(billPayPage.isPaymentSuccessful(), "Unexpected payment success");
        if (outcome == PaymentOutcome.SUCCESS) {
            System.out.println(billPayPage.getSuccessMessage());
        } else if (outcome == PaymentOutcome.VALIDATION_ERROR) {
            System.out.println(billPayPage.getVisibleValidationErrors());
        } else {
            System.out.println(billPayPage.getErrorMessage());
        }
        accountsOverviewPage.openAccountsOverview();
        List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        checks.assertEquals(after.size(), before.size(), "Account count changed");
        checks.assertEquals(after.stream().map(AccountData::getAccountNumber).collect(java.util.stream.Collectors.toSet()),
                before.stream().map(AccountData::getAccountNumber).collect(java.util.stream.Collectors.toSet()),
                "Account membership changed");
        for (AccountData original : before) {
            AccountData actual = findAccount(after, original.getAccountNumber());
            System.out.println("Account " + original.getAccountNumber() + " balance | Expected: "
                    + original.getBalance() + " | Actual: " + actual.getBalance());
            checks.assertTrue(CurrencyUtils.areAmountsEqual(actual.getBalance(), original.getBalance()),
                    "Balance changed for " + original.getAccountNumber());
            System.out.println("Account " + original.getAccountNumber() + " available amount | Expected: "
                    + original.getAvailableAmount() + " | Actual: " + actual.getAvailableAmount());
            checks.assertTrue(CurrencyUtils.areAmountsEqual(actual.getAvailableAmount(), original.getAvailableAmount()),
                    "Available amount changed for " + original.getAccountNumber());
        }
        System.out.println("Total balance | Expected: " + totalBefore + " | Actual: " + totalAfter);
        checks.assertTrue(CurrencyUtils.areAmountsEqual(totalAfter, totalBefore), "Total balance changed");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(totalAfter, sumBalances(after)), "Displayed total inconsistent");
        List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
        List<TransactionData> fundingAfter = readLedger(fundingId);
        HashSet<String> oldIds = ledgerIds(fundingBefore);
        for (TransactionData entry : fundingAfter) {
            if (!oldIds.contains(entry.getTransactionId())) {
                System.out.println("Unexpected transaction ID: " + entry.getTransactionId()
                        + " | Description: " + entry.getDescription()
                        + " | Debit column: " + entry.getDebitAmount()
                        + " | Credit column: " + entry.getCreditAmount());
                new AccountDetailsPage(driver).openTransactionDetails(entry.getTransactionId());
                TransactionDetailsPage details = new TransactionDetailsPage(driver);
                System.out.println("Unexpected transaction type: " + details.getTransactionType()
                        + " | Amount: " + details.getAmount());
                break;
            }
        }
        try {
            assertLedgerUnchanged(fundingBefore, fundingAfter, fundingId);
        } catch (AssertionError e) {
            checks.fail("Funding ledger preservation: " + e.getMessage(), e);
        }
        try {
            assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
        } catch (AssertionError e) {
            checks.fail("Unrelated ledger preservation: " + e.getMessage(), e);
        }
        checks.assertAll();
        System.out.println("TC_BP_029 - Negative payment rejected: PASSED");
    }

    @Test(groups = {"bill-pay", "known-defect", "negative", "boundary"})
    public void verifyInsufficientFundsPaymentRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty());
        Assert.assertFalse(unrelatedBefore.isEmpty());
        AccountData funding = findAccount(before, fundingId);
        Assert.assertTrue(funding.getAvailableAmount().signum() > 0);
        assertAmountEquals(funding.getBalance(), funding.getAvailableAmount(),
                "Initial funding balance equals available balance");
        BigDecimal amount = funding.getAvailableAmount().setScale(2).add(new BigDecimal("0.01"));
        System.out.println("BP-OD-001 | Submitted amount: " + amount.toPlainString());
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        PaymentOutcome outcome = billPayPage.payBill(
                TestDataGenerator.generateValidPayee(), amount.toPlainString(), fundingId);
        SoftAssert checks = new SoftAssert();
        System.out.println("BP-OD-001 | Payment outcome: " + outcome);
        checks.assertNotEquals(outcome, PaymentOutcome.SUCCESS, "Insufficient funds payment must be rejected");
        checks.assertFalse(billPayPage.isPaymentSuccessful(), "Unexpected payment success");
        if (outcome == PaymentOutcome.SUCCESS) {
            System.out.println(billPayPage.getSuccessMessage());
        } else if (outcome == PaymentOutcome.VALIDATION_ERROR) {
            System.out.println(billPayPage.getVisibleValidationErrors());
        } else {
            System.out.println(billPayPage.getErrorMessage());
        }
        accountsOverviewPage.openAccountsOverview();
        List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        checks.assertEquals(after.size(), before.size(), "Account count changed");
        checks.assertEquals(after.stream().map(AccountData::getAccountNumber).collect(java.util.stream.Collectors.toSet()),
                before.stream().map(AccountData::getAccountNumber).collect(java.util.stream.Collectors.toSet()),
                "Account membership changed");
        for (AccountData original : before) {
            AccountData actual = after.stream().filter(a -> a.getAccountNumber().equals(original.getAccountNumber())).findFirst().orElse(null);
            if (actual == null) {
                checks.fail("Missing account: " + original.getAccountNumber());
                continue;
            }
            System.out.println("Account " + original.getAccountNumber() + " balance | Expected: "
                    + original.getBalance() + " | Actual: " + actual.getBalance());
            checks.assertTrue(CurrencyUtils.areAmountsEqual(actual.getBalance(), original.getBalance()),
                    "Balance changed for " + original.getAccountNumber());
            System.out.println("Account " + original.getAccountNumber() + " available amount | Expected: "
                    + original.getAvailableAmount() + " | Actual: " + actual.getAvailableAmount());
            checks.assertTrue(CurrencyUtils.areAmountsEqual(actual.getAvailableAmount(), original.getAvailableAmount()),
                    "Available amount changed for " + original.getAccountNumber());
        }
        System.out.println("Total balance | Expected: " + totalBefore + " | Actual: " + totalAfter);
        checks.assertTrue(CurrencyUtils.areAmountsEqual(totalAfter, totalBefore), "Total balance changed");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(totalAfter, sumBalances(after)), "Displayed total inconsistent");
        List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
        List<TransactionData> fundingAfter = readLedger(fundingId);
        HashSet<String> oldIds = ledgerIds(fundingBefore);
        for (TransactionData entry : fundingAfter) {
            if (!oldIds.contains(entry.getTransactionId())) {
                System.out.println("Unexpected transaction ID: " + entry.getTransactionId()
                        + " | Description: " + entry.getDescription()
                        + " | Debit column: " + entry.getDebitAmount()
                        + " | Credit column: " + entry.getCreditAmount());
                new AccountDetailsPage(driver).openTransactionDetails(entry.getTransactionId());
                TransactionDetailsPage details = new TransactionDetailsPage(driver);
                System.out.println("Unexpected transaction type: " + details.getTransactionType()
                        + " | Amount: " + details.getAmount());
                break;
            }
        }
        try {
            assertLedgerUnchanged(fundingBefore, fundingAfter, fundingId);
        } catch (AssertionError e) {
            checks.fail("Funding ledger preservation: " + e.getMessage(), e);
        }
        try {
            assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
        } catch (AssertionError e) {
            checks.fail("Unrelated ledger preservation: " + e.getMessage(), e);
        }
        checks.assertAll();
        System.out.println("TC_BP_031 - Insufficient funds payment rejected: PASSED");
    }

    @Test(groups = {"bill-pay", "known-defect", "negative", "boundary"})
    public void verifyExcessPrecisionPaymentRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        String fundingId = customer.getSourceAccountNumber();
        String unrelatedId = customer.getDestinationAccountNumber();
        Assert.assertNotEquals(fundingId, unrelatedId);
        List<AccountData> before = List.copyOf(accountsOverviewPage.getAllAccounts());
        BigDecimal totalBefore = accountsOverviewPage.getDisplayedTotalBalance();
        assertFundingAccountsEqual(before.stream().map(AccountData::getAccountNumber).toList(),
                List.of(fundingId, unrelatedId));
        assertAmountEquals(totalBefore, sumBalances(before), "Initial displayed total");
        List<TransactionData> fundingBefore = readLedger(fundingId);
        List<TransactionData> unrelatedBefore = readLedger(unrelatedId);
        Assert.assertFalse(fundingBefore.isEmpty());
        Assert.assertFalse(unrelatedBefore.isEmpty());
        billPayPage.openBillPayPage();
        assertFundingAccountsEqual(billPayPage.getFundingAccountOptions(),
                List.of(fundingId, unrelatedId));
        String amount = "10.005";
        System.out.println("BP-PREC-001 | Submitted amount: " + amount
                + " | Funding account: " + fundingId + " | Unrelated account: " + unrelatedId);
        PaymentOutcome outcome = billPayPage.payBill(
                TestDataGenerator.generateValidPayee(), amount, fundingId);
        SoftAssert checks = new SoftAssert();
        System.out.println("BP-PREC-001 | Payment outcome: " + outcome);
        checks.assertNotEquals(outcome, PaymentOutcome.SUCCESS, "Excess precision payment must be rejected");
        checks.assertFalse(billPayPage.isPaymentSuccessful(), "Unexpected payment success");
        if (outcome == PaymentOutcome.SUCCESS) {
            System.out.println(billPayPage.getSuccessMessage());
            System.out.println("Displayed confirmation amount: " + billPayPage.getConfirmedAmountText());
        } else if (outcome == PaymentOutcome.VALIDATION_ERROR) {
            System.out.println(billPayPage.getVisibleValidationErrors());
        } else {
            System.out.println(billPayPage.getErrorMessage());
            checks.fail("Generic application error does not establish precision validation");
        }
        AccountsOverviewPage.OverviewOutcome overview = accountsOverviewPage.openAccountsOverviewWithOutcome();
        System.out.println("Post-payment overview outcome: " + overview);
        if (overview == AccountsOverviewPage.OverviewOutcome.ERROR) {
            String message = accountsOverviewPage.getOverviewErrorMessage();
            System.out.println("Post-payment overview error: " + message);
            System.out.println("Post-payment balances and both ledgers: NOT VERIFIED");
            checks.fail("Accounts Overview unavailable after precision submission: " + message);
        } else {
            List<AccountData> after = List.copyOf(accountsOverviewPage.getAllAccounts());
            BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
            try {
                assertPaymentBalanceChanges(before, after, totalBefore, totalAfter,
                        fundingId, BigDecimal.ZERO);
            } catch (AssertionError e) {
                checks.fail("Balance preservation: " + e.getMessage(), e);
            }
            List<TransactionData> unrelatedAfter = readLedger(unrelatedId);
            List<TransactionData> fundingAfter = readLedger(fundingId);
            try {
                assertLedgerUnchanged(fundingBefore, fundingAfter, fundingId);
            } catch (AssertionError e) {
                checks.fail("Funding ledger preservation: " + e.getMessage(), e);
            }
            try {
                assertLedgerUnchanged(unrelatedBefore, unrelatedAfter, unrelatedId);
            } catch (AssertionError e) {
                checks.fail("Unrelated ledger preservation: " + e.getMessage(), e);
            }
        }
        checks.assertAll();
        System.out.println("TC_BP_030 - Excess precision payment rejected: PASSED");
    }

    private void assertFieldError(FieldError field, String expectedMessage) {
        Assert.assertTrue(billPayPage.isFieldErrorDisplayed(field),
                "Missing validation error: " + field);
        Assert.assertEquals(billPayPage.getFieldError(field), expectedMessage,
                "Incorrect validation message: " + field);
        System.out.println(field + " | " + expectedMessage);
    }

    private List<TransactionData> readLedger(String accountId) {
        accountsOverviewPage.openAccountsOverview();
        accountsOverviewPage.openAccountDetails(accountId);
        AccountDetailsPage details = new AccountDetailsPage(driver);
        Assert.assertEquals(details.getAccountNumber(), accountId);
        List<TransactionData> ledger = List.copyOf(details.getAllTransactions());
        ledgerIds(ledger);
        System.out.println("Account " + accountId + " ledger count: " + ledger.size());
        return ledger;
    }

    private HashSet<String> ledgerIds(List<TransactionData> ledger) {
        HashSet<String> ids = new HashSet<>();
        for (TransactionData entry : ledger) {
            Assert.assertTrue(entry.getTransactionId().matches("[0-9]+"),
                    "Transaction ID must be numeric");
            Assert.assertTrue(ids.add(entry.getTransactionId()), "Duplicate transaction ID");
        }
        return ids;
    }

    private void assertExistingTransactionsPreserved(List<TransactionData> before,
            List<TransactionData> after) {
        for (TransactionData original : before) {
            TransactionData current = after.stream()
                    .filter(t -> t.getTransactionId().equals(original.getTransactionId()))
                    .findFirst().orElseThrow(() -> new AssertionError(
                            "Missing transaction: " + original.getTransactionId()));
            Assert.assertEquals(current.getTransactionDate(), original.getTransactionDate());
            Assert.assertEquals(current.getDescription(), original.getDescription());
            assertAmountEquals(current.getDebitAmount(), original.getDebitAmount(),
                    "Existing debit " + original.getTransactionId());
            assertAmountEquals(current.getCreditAmount(), original.getCreditAmount(),
                    "Existing credit " + original.getTransactionId());
        }
    }

    private void assertLedgerUnchanged(List<TransactionData> before,
            List<TransactionData> after, String accountId) {
        Assert.assertEquals(after.size(), before.size(), "Ledger count changed: " + accountId);
        Assert.assertEquals(ledgerIds(after), ledgerIds(before), "Ledger IDs changed: " + accountId);
        assertExistingTransactionsPreserved(before, after);
    }

    private TransactionData assertNewPaymentTransaction(List<TransactionData> before,
            List<TransactionData> after, PayeeData payee, BigDecimal amount) {
        HashSet<String> oldIds = ledgerIds(before);
        ledgerIds(after);
        Assert.assertEquals(after.size(), before.size() + 1, "Expected one new transaction");
        assertExistingTransactionsPreserved(before, after);
        List<TransactionData> newEntries = after.stream()
                .filter(t -> !oldIds.contains(t.getTransactionId())).toList();
        Assert.assertEquals(newEntries.size(), 1, "Expected exactly one new transaction ID");
        TransactionData payment = newEntries.get(0);
        Assert.assertEquals(payment.getDescription(), "Bill Payment to " + payee.getName());
        Assert.assertTrue(payment.isDebitTransaction(), "Payment must be a debit");
        assertAmountEquals(payment.getDebitAmount(), amount, "New payment debit");
        assertAmountEquals(payment.getCreditAmount(), BigDecimal.ZERO, "New payment credit");
        System.out.println("New payment transaction ID: " + payment.getTransactionId());
        return payment;
    }

    private void assertPaymentBalanceChanges(List<AccountData> before,
            List<AccountData> after, BigDecimal totalBefore, BigDecimal totalAfter,
            String fundingId, BigDecimal amount) {
        assertFundingAccountsEqual(after.stream().map(AccountData::getAccountNumber).toList(),
                before.stream().map(AccountData::getAccountNumber).toList());
        for (AccountData original : before) {
            String id = original.getAccountNumber();
            AccountData current = findAccount(after, id);
            BigDecimal deduction = id.equals(fundingId) ? amount : BigDecimal.ZERO;
            assertAmountEquals(current.getBalance(), original.getBalance().subtract(deduction),
                    "Account " + id + " balance");
            assertAmountEquals(current.getAvailableAmount(),
                    original.getAvailableAmount().subtract(deduction),
                    "Account " + id + " available amount");
        }
        assertAmountEquals(totalAfter, totalBefore.subtract(amount), "Total balance deduction");
        assertAmountEquals(totalAfter, sumBalances(after), "Final displayed total");
    }

    private AccountData findAccount(List<AccountData> accounts, String accountId) {
        return accounts.stream().filter(account -> accountId.equals(account.getAccountNumber()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing account: " + accountId));
    }

    private BigDecimal sumBalances(List<AccountData> accounts) {
        return accounts.stream().map(AccountData::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void assertAmountEquals(BigDecimal actual, BigDecimal expected, String label) {
        System.out.println(label + " | Expected: " + expected + " | Actual: " + actual);
        Assert.assertTrue(CurrencyUtils.areAmountsEqual(actual, expected),
                label + " mismatch: expected " + expected + ", actual " + actual);
    }

    // ==========================================
    // PAYMENT CONFIRMATION ASSERTION HELPER
    // ==========================================

    private void assertPaymentConfirmation(
            PaymentOutcome outcome,
            PayeeData payee,
            BigDecimal expectedAmount,
            String expectedFundingAccount) {

        Assert.assertEquals(outcome, PaymentOutcome.SUCCESS,
                "Bill payment must complete successfully");
        Assert.assertTrue(billPayPage.isPaymentSuccessful(),
                "Payment success container must be displayed");
        Assert.assertFalse(billPayPage.isBillPayFormDisplayed(),
                "Payment form must be hidden after success");
        Assert.assertFalse(billPayPage.isErrorDisplayed(),
                "Application error must not be displayed");
        Assert.assertEquals(billPayPage.getSuccessHeading(),
                "Bill Payment Complete", "Payment confirmation heading is incorrect");
        Assert.assertEquals(billPayPage.getConfirmedPayeeName(),
                payee.getName(), "Confirmed payee name mismatch");
        Assert.assertTrue(CurrencyUtils.areAmountsEqual(
                billPayPage.getConfirmedAmount(), expectedAmount),
                "Confirmed payment amount mismatch");
        Assert.assertEquals(billPayPage.getConfirmedFundingAccount(),
                expectedFundingAccount, "Confirmed funding account mismatch");

        String expectedMessage = "Bill Payment to " + payee.getName()
                + " in the amount of $" + expectedAmount.toPlainString()
                + " from account " + expectedFundingAccount + " was successful.";

        Assert.assertEquals(billPayPage.getSuccessMessage(), expectedMessage,
                "Payment confirmation message mismatch");
        Assert.assertEquals(billPayPage.getActivityInstruction(),
                "See Account Activity for more details.",
                "Account activity instruction mismatch");

        System.out.println("Payment confirmation: " + billPayPage.getSuccessMessage());
    }

    // ==========================================
    // CUSTOMER PROVISIONING HELPER
    // ==========================================

    private void provisionCustomerAndOpenBillPay() {

        CustomerProvisioningUtils
                .provisionNewCustomer(driver);

        billPayPage.openBillPayPage();
    }

    // ==========================================
    // FUNDING ACCOUNT ASSERTION HELPER
    // ==========================================

    private void assertFundingAccountsEqual(
            List<String> actualAccounts,
            List<String> expectedAccounts) {

        Assert.assertFalse(
                actualAccounts.isEmpty(),
                "Funding account dropdown must not be empty"
        );

        Assert.assertEquals(
                actualAccounts.size(),
                expectedAccounts.size(),
                "Funding account count mismatch"
        );

        Assert.assertEquals(
                new HashSet<>(actualAccounts).size(),
                actualAccounts.size(),
                "Funding account dropdown contains duplicates"
        );

        Assert.assertEquals(
                new HashSet<>(expectedAccounts).size(),
                expectedAccounts.size(),
                "Expected account list contains duplicates"
        );

        Assert.assertTrue(
                actualAccounts.stream()
                        .allMatch(id -> id.matches("[0-9]+")),
                "All funding account IDs must be numeric"
        );

        Assert.assertEquals(
                new HashSet<>(actualAccounts),
                new HashSet<>(expectedAccounts),
                "Funding accounts must match customer accounts"
        );
    }

    // ==========================================
    // PAYEE DATA ASSERTION HELPER
    // ==========================================

    private void assertPayeeDetailsEqual(
            PayeeData actual,
            PayeeData expected) {

        Assert.assertNotNull(
                actual,
                "Actual payee data must not be null"
        );

        Assert.assertNotNull(
                expected,
                "Expected payee data must not be null"
        );

        Assert.assertEquals(
                actual.getName(),
                expected.getName(),
                "Payee name mismatch"
        );

        Assert.assertEquals(
                actual.getAddress(),
                expected.getAddress(),
                "Payee address mismatch"
        );

        Assert.assertEquals(
                actual.getCity(),
                expected.getCity(),
                "Payee city mismatch"
        );

        Assert.assertEquals(
                actual.getState(),
                expected.getState(),
                "Payee state mismatch"
        );

        Assert.assertEquals(
                actual.getZipCode(),
                expected.getZipCode(),
                "Payee ZIP code mismatch"
        );

        Assert.assertEquals(
                actual.getPhoneNumber(),
                expected.getPhoneNumber(),
                "Payee phone number mismatch"
        );

        Assert.assertEquals(
                actual.getAccountNumber(),
                expected.getAccountNumber(),
                "Payee account number mismatch"
        );

        Assert.assertEquals(
                actual.getVerifyAccountNumber(),
                expected.getVerifyAccountNumber(),
                "Payee account confirmation mismatch"
        );
    }
}
