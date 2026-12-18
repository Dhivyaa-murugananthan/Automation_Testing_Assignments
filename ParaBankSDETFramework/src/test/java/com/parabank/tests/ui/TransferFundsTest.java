package com.parabank.tests.ui;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.parabank.base.BaseTest;
import com.parabank.models.AccountData;
import com.parabank.models.TransactionData;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.utils.CurrencyUtils;
import com.parabank.utils.CustomerProvisioningUtils;
import com.parabank.utils.CustomerProvisioningUtils.ProvisionedCustomer;
public class TransferFundsTest extends BaseTest {
    private AccountsOverviewPage accountsOverviewPage;
    private AccountDetailsPage accountDetailsPage;
    private TransferFundsPage transferFundsPage;
    // ==================================================
    // PAGE INITIALIZATION
    // ==================================================
    @BeforeMethod(alwaysRun = true)
    public void initializePages() {
        accountsOverviewPage =
                new AccountsOverviewPage(driver);
        accountDetailsPage =
                new AccountDetailsPage(driver);
        transferFundsPage =
                new TransferFundsPage(driver);
    }
    // ==================================================
    // DYNAMIC TWO-ACCOUNT PROVISIONING VALIDATION
    // ==================================================
    @Test(groups = {"transfer", "regression", "smoke"}, description =
            "Validate dynamic customer and two-account provisioning")
    public void verifyTwoAccountProvisioning() {
        System.out.println(
                "\n==========================================");
        System.out.println(
                "TRANSFER FUNDS - PROVISIONING VALIDATION");
        System.out.println(
                "==========================================");
        // Step 1: Provision a fresh customer
        // with two bank accounts.
        ProvisionedCustomer provisionedCustomer =
                CustomerProvisioningUtils
                        .provisionCustomerWithTwoAccounts(driver);
        Assert.assertNotNull(
                provisionedCustomer,
                "Provisioned customer must not be null");
        Assert.assertNotNull(
                provisionedCustomer.customer(),
                "Customer information must be available");
        System.out.println(
                "Customer provisioned: "
                + provisionedCustomer.customer().getUsername());
        // Step 2: Retrieve source and destination accounts.
        AccountData sourceAccount =
                provisionedCustomer.sourceAccount();
        AccountData destinationAccount =
                provisionedCustomer.destinationAccount();
        String sourceAccountNumber =
                provisionedCustomer.getSourceAccountNumber();
        String destinationAccountNumber =
                provisionedCustomer.getDestinationAccountNumber();
        Assert.assertTrue(
                sourceAccountNumber.matches("\\d+"),
                "Source account number must be numeric");
        Assert.assertTrue(
                destinationAccountNumber.matches("\\d+"),
                "Destination account number must be numeric");
        Assert.assertNotEquals(
                sourceAccountNumber,
                destinationAccountNumber,
                "Source and destination accounts must be different");
        System.out.println(
                "Source account: " + sourceAccountNumber);
        System.out.println(
                "Destination account: " + destinationAccountNumber);
        // Step 3: Validate Accounts Overview.
        Assert.assertEquals(
                accountsOverviewPage.getPageHeading(),
                "Accounts Overview",
                "Incorrect Accounts Overview heading");
        Assert.assertTrue(
                accountsOverviewPage.isAccountTableDisplayed(),
                "Account table must be displayed");
        List<AccountData> currentAccounts =
                accountsOverviewPage.getAllAccounts();
        Assert.assertEquals(
                currentAccounts.size(),
                2,
                "Exactly two accounts must be available");
        List<String> currentAccountNumbers =
                accountsOverviewPage.getAllAccountNumbers();
        Set<String> expectedAccountNumbers =
                Set.of(
                        sourceAccountNumber,
                        destinationAccountNumber);
        Assert.assertEquals(
                new HashSet<>(currentAccountNumbers),
                expectedAccountNumbers,
                "Provisioned accounts do not match overview accounts");
        Assert.assertEquals(
                new HashSet<>(currentAccountNumbers).size(),
                currentAccountNumbers.size(),
                "Duplicate account numbers detected");
        System.out.println(
                "Account count: " + currentAccounts.size());
        System.out.println(
                "Account membership validation: PASSED");
        // Step 4: Validate initial monetary values.
        Assert.assertTrue(
                sourceAccount.getBalance()
                        .compareTo(BigDecimal.ZERO) > 0,
                "Source account must have a positive balance");
        Assert.assertTrue(
                sourceAccount.getAvailableAmount()
                        .compareTo(BigDecimal.ZERO) > 0,
                "Source account must have available funds");
        Assert.assertTrue(
                destinationAccount.getBalance()
                        .compareTo(BigDecimal.ZERO) > 0,
                "Destination account must have a positive balance");
        Assert.assertTrue(
                destinationAccount.getAvailableAmount()
                        .compareTo(BigDecimal.ZERO) > 0,
                "Destination account must have available funds");
        System.out.println(
                "Source balance: "
                + sourceAccount.getBalance());
        System.out.println(
                "Source available amount: "
                + sourceAccount.getAvailableAmount());
        System.out.println(
                "Destination balance: "
                + destinationAccount.getBalance());
        System.out.println(
                "Destination available amount: "
                + destinationAccount.getAvailableAmount());
        // Step 5: Validate total balance reconciliation.
        BigDecimal expectedTotal =
                provisionedCustomer.getTotalBalance();
        BigDecimal calculatedTotal =
                accountsOverviewPage.calculateTotalBalance();
        BigDecimal displayedTotal =
                accountsOverviewPage.getDisplayedTotalBalance();
        assertAmountEquals(
                calculatedTotal,
                expectedTotal,
                "Calculated total balance");
        assertAmountEquals(
                displayedTotal,
                expectedTotal,
                "Displayed total balance");
        BigDecimal discrepancy =
                displayedTotal.subtract(calculatedTotal);
        assertAmountEquals(
                discrepancy,
                BigDecimal.ZERO,
                "Balance discrepancy");
        // Step 6: Validate source account details.
        accountsOverviewPage.openAccountDetails(
                sourceAccountNumber);
        Assert.assertEquals(
                accountDetailsPage.getPageHeading(),
                "Account Details",
                "Incorrect source account details heading");
        Assert.assertEquals(
                accountDetailsPage.getAccountNumber(),
                sourceAccountNumber,
                "Source account number mismatch");
        String sourceAccountType =
                accountDetailsPage.getAccountType();
        Assert.assertTrue(
                Set.of("CHECKING", "SAVINGS")
                        .contains(sourceAccountType),
                "Unexpected source account type");
        assertAmountEquals(
                accountDetailsPage.getBalance(),
                sourceAccount.getBalance(),
                "Source account details balance");
        assertAmountEquals(
                accountDetailsPage.getAvailableBalance(),
                sourceAccount.getAvailableAmount(),
                "Source account details available amount");
        System.out.println(
                "Source account type: " + sourceAccountType);
        // Step 7: Validate destination account details.
        accountsOverviewPage.openAccountsOverview();
        accountsOverviewPage.openAccountDetails(
                destinationAccountNumber);
        Assert.assertEquals(
                accountDetailsPage.getPageHeading(),
                "Account Details",
                "Incorrect destination account details heading");
        Assert.assertEquals(
                accountDetailsPage.getAccountNumber(),
                destinationAccountNumber,
                "Destination account number mismatch");
        Assert.assertEquals(
                accountDetailsPage.getAccountType(),
                "SAVINGS",
                "Destination account must be SAVINGS");
        assertAmountEquals(
                accountDetailsPage.getBalance(),
                destinationAccount.getBalance(),
                "Destination account details balance");
        assertAmountEquals(
                accountDetailsPage.getAvailableBalance(),
                destinationAccount.getAvailableAmount(),
                "Destination account details available amount");
        System.out.println(
                "Destination account type: "
                + accountDetailsPage.getAccountType());
        // Step 8: Return to Accounts Overview.
        accountsOverviewPage.openAccountsOverview();
        Assert.assertEquals(
                accountsOverviewPage.getAccountCount(),
                2,
                "Account count changed unexpectedly");
        assertAmountEquals(
                accountsOverviewPage.getDisplayedTotalBalance(),
                expectedTotal,
                "Final displayed total balance");
        System.out.println(
                "Two-account provisioning validation: PASSED");
        System.out.println(
                "==========================================\n");
    }

    // ==================================================
    // READ-ONLY TRANSFER FORM VALIDATION
    // ==================================================

    private ProvisionedCustomer openProvisionedTransferForm() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        Assert.assertNotNull(customer, "Provisioning failed");
        transferFundsPage.openTransferFundsPage();
        return customer;
    }

    @Test(groups = {"transfer", "regression", "smoke"}, description = "TC_TF_001, TC_TF_002: Navigation and heading")
    public void verifyTransferFundsPageNavigation() {
        openProvisionedTransferForm();
        Assert.assertTrue(java.net.URI.create(driver.getCurrentUrl())
                .getPath().endsWith("/transfer.htm"), "Incorrect transfer URL");
        Assert.assertEquals(transferFundsPage.getPageHeading(), "Transfer Funds");
    }

    @Test(groups = {"transfer", "regression"}, description = "TC_TF_003, TC_TF_004: Form controls")
    public void verifyTransferFormControls() {
        openProvisionedTransferForm();
        Assert.assertTrue(transferFundsPage.isTransferFormDisplayed(), "Form missing");
        Assert.assertTrue(transferFundsPage.isAmountFieldDisplayed(), "Amount field missing");
        Assert.assertTrue(transferFundsPage.isFromAccountDropdownDisplayed(), "Source dropdown missing");
        Assert.assertTrue(transferFundsPage.isToAccountDropdownDisplayed(), "Destination dropdown missing");
        Assert.assertTrue(transferFundsPage.isTransferButtonDisplayed(), "Transfer button missing");
        Assert.assertTrue(transferFundsPage.isTransferButtonEnabled(), "Transfer button disabled");
    }

    @Test(groups = {"transfer", "regression"}, description = "TC_TF_005: Default amount")
    public void verifyDefaultAmount() {
        openProvisionedTransferForm();
        Assert.assertEquals(transferFundsPage.getEnteredAmount(), "", "Amount must initially be empty");
    }

    @Test(groups = {"transfer", "regression"}, description = "TC_TF_006, TC_TF_007: Default account selections")
    public void verifyDefaultAccountSelections() {
        openProvisionedTransferForm();
        Assert.assertEquals(transferFundsPage.getSelectedFromAccount(),
                transferFundsPage.getFromAccountOptions().get(0), "Incorrect default source");
        Assert.assertEquals(transferFundsPage.getSelectedToAccount(),
                transferFundsPage.getToAccountOptions().get(0), "Incorrect default destination");
    }

    @Test(groups = {"transfer", "regression"}, description = "TC_TF_008: Source account options")
    public void verifySourceAccountOptions() {
        ProvisionedCustomer customer = openProvisionedTransferForm();
        assertAccountOptions(transferFundsPage.getFromAccountOptions(), customer, "Source");
    }

    @Test(groups = {"transfer", "regression"}, description = "TC_TF_009: Destination account options")
    public void verifyDestinationAccountOptions() {
        ProvisionedCustomer customer = openProvisionedTransferForm();
        assertAccountOptions(transferFundsPage.getToAccountOptions(), customer, "Destination");
    }

    @Test(groups = {"transfer", "regression"}, description = "TC_TF_010: Account selection")
    public void verifyAccountSelection() {
        ProvisionedCustomer customer = openProvisionedTransferForm();
        String source = customer.getSourceAccountNumber();
        String destination = customer.getDestinationAccountNumber();
        transferFundsPage.selectFromAccount(source);
        transferFundsPage.selectToAccount(destination);
        Assert.assertEquals(transferFundsPage.getSelectedFromAccount(), source);
        Assert.assertEquals(transferFundsPage.getSelectedToAccount(), destination);
        transferFundsPage.selectFromAccount(destination);
        transferFundsPage.selectToAccount(source);
        Assert.assertEquals(transferFundsPage.getSelectedFromAccount(), destination);
        Assert.assertEquals(transferFundsPage.getSelectedToAccount(), source);
    }

    @Test(groups = {"transfer", "regression"}, description = "TC_TF_011: Amount entry and clearing")
    public void verifyAmountEntryAndClearing() {
        openProvisionedTransferForm();
        BigDecimal amount = new BigDecimal("25.50");
        transferFundsPage.enterAmount(amount);
        assertAmountEquals(new BigDecimal(transferFundsPage.getEnteredAmount()),
                amount, "Entered amount");
        transferFundsPage.clearAmount();
        Assert.assertEquals(transferFundsPage.getEnteredAmount(), "", "Amount not cleared");
    }

    @Test(groups = {"transfer", "regression", "smoke", "positive"}, description = "TC_TF_012: Valid transfer and balance reconciliation")
    public void verifyValidFundsTransfer() {
        executeValidTransfer(false);
    }

    @Test(groups = {"transfer", "regression", "positive"}, description = "TC_TF_013: Debit and credit ledger reconciliation")
    public void verifyTransferTransactionHistory() {
        executeValidTransfer(true);
    }

    private void executeValidTransfer(boolean validateLedger) {
        ProvisionedCustomer customer = CustomerProvisioningUtils.provisionCustomerWithTwoAccounts(driver);
        executeTransfer(customer, customer.sourceAccount(),
                customer.destinationAccount(), new BigDecimal("50.00"), validateLedger);
    }

    @Test(groups = {"transfer", "regression", "positive"}, description = "TC_TF_014: Bidirectional transfer and ledger reconciliation")
    public void verifyBidirectionalFundsTransfer() {
        ProvisionedCustomer customer = CustomerProvisioningUtils.provisionCustomerWithTwoAccounts(driver);
        AccountData originalSource = customer.sourceAccount();
        AccountData originalDestination = customer.destinationAccount();
        BigDecimal amount = new BigDecimal("50.00");
        System.out.println("FORWARD TRANSFER");
        executeTransfer(customer, originalSource, originalDestination, amount, true);
        accountsOverviewPage.openAccountsOverview();
        AccountData reverseSource = findAccount(originalDestination.getAccountNumber());
        AccountData reverseDestination = findAccount(originalSource.getAccountNumber());
        System.out.println("REVERSE TRANSFER");
        executeTransfer(customer, reverseSource, reverseDestination, amount, true);
        accountsOverviewPage.openAccountsOverview();
        assertAmountEquals(findAccount(originalSource.getAccountNumber()).getBalance(),
                originalSource.getBalance(), "Original source balance restored");
        assertAmountEquals(findAccount(originalDestination.getAccountNumber()).getBalance(),
                originalDestination.getBalance(), "Original destination balance restored");
        assertAmountEquals(accountsOverviewPage.getDisplayedTotalBalance(),
                customer.getTotalBalance(), "Final total balance");
        System.out.println("Bidirectional funds transfer validation: PASSED");
    }

    @Test(groups = {"transfer", "regression", "positive", "boundary"}, description = "TC_TF_015: One-cent transfer and ledger reconciliation")
    public void verifyMinimumAmountTransfer() {
        ProvisionedCustomer customer = CustomerProvisioningUtils.provisionCustomerWithTwoAccounts(driver);
        BigDecimal amount = new BigDecimal("0.01");
        System.out.println("MINIMUM POSITIVE CENT TRANSFER");
        executeTransfer(customer, customer.sourceAccount(),
                customer.destinationAccount(), amount, true);
        System.out.println("Minimum amount transfer validation: PASSED");
    }

    @Test(groups = {"transfer", "regression", "positive", "boundary"}, description = "TC_TF_016: Exact available balance transfer and ledger reconciliation")
    public void verifyExactAvailableBalanceTransfer() {
        ProvisionedCustomer customer = CustomerProvisioningUtils.provisionCustomerWithTwoAccounts(driver);
        AccountData source = customer.sourceAccount();
        AccountData destination = customer.destinationAccount();
        BigDecimal amount = source.getAvailableAmount();

        Assert.assertTrue(amount.compareTo(BigDecimal.ZERO) > 0,
                "Source available balance must be positive");
        assertAmountEquals(source.getBalance(), amount,
                "Initial source balance equals available amount");
        System.out.println("EXACT AVAILABLE BALANCE TRANSFER");
        executeTransfer(customer, source, destination, amount, true);

        accountsOverviewPage.openAccountsOverview();
        AccountData sourceAfter = findAccount(source.getAccountNumber());
        AccountData destinationAfter = findAccount(destination.getAccountNumber());
        assertAmountEquals(sourceAfter.getBalance(), BigDecimal.ZERO,
                "Source closing balance");
        assertAmountEquals(sourceAfter.getAvailableAmount(), BigDecimal.ZERO,
                "Source closing available amount");
        assertAmountEquals(destinationAfter.getBalance(), destination.getBalance().add(amount),
                "Destination closing balance");
        assertAmountEquals(accountsOverviewPage.getDisplayedTotalBalance(), customer.getTotalBalance(),
                "Final total balance");
        System.out.println("Exact available balance transfer validation: PASSED");
    }

    @Test(groups = {"transfer", "regression", "negative"}, description = "TC_TF_017: Blank amount rejection without financial changes")
    public void verifyBlankAmountRejected() {
        verifyRejectedTransfer("");
    }

    @Test(groups = {"transfer", "regression", "negative"}, description = "TC_TF_018: Nonnumeric amount rejection without financial changes")
    public void verifyNonNumericAmountRejected() {
        verifyRejectedTransfer("abc");
    }

    @Test(groups = {"transfer", "known-defect", "negative", "boundary"}, description = "TC_TF_019: Zero amount must be rejected")
    public void verifyZeroAmountRejected() {
        verifyNonPositiveTransferRejected("0.00");
    }

    @Test(groups = {"transfer", "known-defect", "negative"}, description = "TC_TF_020: Negative amount must be rejected")
    public void verifyNegativeAmountRejected() {
        verifyNonPositiveTransferRejected("-10.00");
    }

    private void verifyNonPositiveTransferRejected(String amount) {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        AccountData source = customer.sourceAccount();
        AccountData destination = customer.destinationAccount();
        String from = source.getAccountNumber();
        String to = destination.getAccountNumber();
        List<TransactionData> sourceBefore = readLedger(from);
        List<TransactionData> destinationBefore = readLedger(to);
        transferFundsPage.openTransferFundsPage();
        assertAccountOptions(transferFundsPage.getFromAccountOptions(), customer, "Source");
        assertAccountOptions(transferFundsPage.getToAccountOptions(), customer, "Destination");
        System.out.println("Nonpositive transfer input: [" + amount + "]");
        TransferFundsPage.TransferOutcome outcome = transferFundsPage.transferFunds(amount, from, to);
        System.out.println("Transfer outcome: " + outcome);
        System.out.println("Response message: " + (outcome == TransferFundsPage.TransferOutcome.ERROR
                ? transferFundsPage.getErrorMessage() : transferFundsPage.getSuccessMessage()));
        accountsOverviewPage.openAccountsOverview();
        AccountData sourceAfter = findAccount(from);
        AccountData destinationAfter = findAccount(to);
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        BigDecimal calculatedTotal = accountsOverviewPage.calculateTotalBalance();
        Set<String> accountIds = new HashSet<>(accountsOverviewPage.getAllAccountNumbers());
        int accountCount = accountsOverviewPage.getAccountCount();
        List<TransactionData> sourceAfterLedger = readLedger(from);
        List<TransactionData> destinationAfterLedger = readLedger(to);
        for (AccountData[] pair : List.of(new AccountData[]{source, sourceAfter},
                new AccountData[]{destination, destinationAfter})) {
            System.out.println("Account " + pair[0].getAccountNumber() + " | Balance before: "
                    + pair[0].getBalance() + " | After: " + pair[1].getBalance()
                    + " | Available before: " + pair[0].getAvailableAmount()
                    + " | After: " + pair[1].getAvailableAmount());
        }
        System.out.println("Total before: " + customer.getTotalBalance() + " | After: " + totalAfter);
        printLedgerEvidence("Source", sourceBefore, sourceAfterLedger);
        printLedgerEvidence("Destination", destinationBefore, destinationAfterLedger);
        org.testng.asserts.SoftAssert checks = new org.testng.asserts.SoftAssert();
        checks.assertEquals(outcome, TransferFundsPage.TransferOutcome.ERROR,
                "Nonpositive transfer must be rejected (assumed business rule)");
        checks.assertEquals(accountCount, 2, "Account count unchanged");
        checks.assertEquals(accountIds, Set.of(from, to), "Account membership unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(source.getBalance(), sourceAfter.getBalance()), "Source balance unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(destination.getBalance(), destinationAfter.getBalance()), "Destination balance unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(source.getAvailableAmount(), sourceAfter.getAvailableAmount()), "Source available amount unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(destination.getAvailableAmount(), destinationAfter.getAvailableAmount()), "Destination available amount unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(customer.getTotalBalance(), totalAfter), "Displayed total unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(customer.getTotalBalance(), calculatedTotal), "Calculated total unchanged");
        try { assertLedgerUnchanged(sourceBefore, sourceAfterLedger, "Source"); }
        catch (AssertionError e) { checks.fail(e.getMessage()); }
        try { assertLedgerUnchanged(destinationBefore, destinationAfterLedger, "Destination"); }
        catch (AssertionError e) { checks.fail(e.getMessage()); }
        checks.assertAll();
    }

    @Test(groups = {"transfer", "known-defect", "negative", "boundary"}, description = "TC_TF_023: Insufficient funds must be rejected")
    public void verifyInsufficientFundsRejected() {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        AccountData source = customer.sourceAccount();
        AccountData destination = customer.destinationAccount();
        Assert.assertTrue(source.getAvailableAmount().signum() > 0, "Positive available balance required");
        String amount = source.getAvailableAmount().add(new BigDecimal("0.01")).toPlainString();
        System.out.println("Available balance: " + source.getAvailableAmount());
        String from = source.getAccountNumber();
        String to = destination.getAccountNumber();
        List<TransactionData> sourceBefore = readLedger(from);
        List<TransactionData> destinationBefore = readLedger(to);
        transferFundsPage.openTransferFundsPage();
        assertAccountOptions(transferFundsPage.getFromAccountOptions(), customer, "Source");
        assertAccountOptions(transferFundsPage.getToAccountOptions(), customer, "Destination");
        System.out.println("Insufficient funds transfer input: [" + amount + "]");
        TransferFundsPage.TransferOutcome outcome = transferFundsPage.transferFunds(amount, from, to);
        System.out.println("Transfer outcome: " + outcome);
        System.out.println("Response message: " + (outcome == TransferFundsPage.TransferOutcome.ERROR
                ? transferFundsPage.getErrorMessage() : transferFundsPage.getSuccessMessage()));
        AccountsOverviewPage.OverviewOutcome overview = accountsOverviewPage.openAccountsOverviewWithOutcome();
        if (overview == AccountsOverviewPage.OverviewOutcome.ERROR) {
            Assert.fail("Post-transfer Accounts Overview unavailable: " + accountsOverviewPage.getOverviewErrorMessage()
                    + "; transfer outcome: " + outcome + "; balances and ledgers unverified");
        }
        AccountData sourceAfter = findAccount(from);
        AccountData destinationAfter = findAccount(to);
        BigDecimal totalAfter = accountsOverviewPage.getDisplayedTotalBalance();
        BigDecimal calculatedTotal = accountsOverviewPage.calculateTotalBalance();
        Set<String> accountIds = new HashSet<>(accountsOverviewPage.getAllAccountNumbers());
        int accountCount = accountsOverviewPage.getAccountCount();
        List<TransactionData> sourceAfterLedger = readLedger(from);
        List<TransactionData> destinationAfterLedger = readLedger(to);
        for (AccountData[] pair : List.of(new AccountData[]{source, sourceAfter},
                new AccountData[]{destination, destinationAfter})) {
            System.out.println("Account " + pair[0].getAccountNumber() + " | Balance before: "
                    + pair[0].getBalance() + " | After: " + pair[1].getBalance()
                    + " | Available before: " + pair[0].getAvailableAmount()
                    + " | After: " + pair[1].getAvailableAmount());
        }
        System.out.println("Total before: " + customer.getTotalBalance() + " | After: " + totalAfter);
        printLedgerEvidence("Source", sourceBefore, sourceAfterLedger);
        printLedgerEvidence("Destination", destinationBefore, destinationAfterLedger);
        org.testng.asserts.SoftAssert checks = new org.testng.asserts.SoftAssert();
        checks.assertEquals(outcome, TransferFundsPage.TransferOutcome.ERROR,
                "Insufficient funds transfer must be rejected (assumed no-overdraft business rule)");
        checks.assertEquals(accountCount, 2, "Account count unchanged");
        checks.assertEquals(accountIds, Set.of(from, to), "Account membership unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(source.getBalance(), sourceAfter.getBalance()), "Source balance unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(destination.getBalance(), destinationAfter.getBalance()), "Destination balance unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(source.getAvailableAmount(), sourceAfter.getAvailableAmount()), "Source available amount unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(destination.getAvailableAmount(), destinationAfter.getAvailableAmount()), "Destination available amount unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(customer.getTotalBalance(), totalAfter), "Displayed total unchanged");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(customer.getTotalBalance(), calculatedTotal), "Calculated total unchanged");
        try { assertLedgerUnchanged(sourceBefore, sourceAfterLedger, "Source"); }
        catch (AssertionError e) { checks.fail(e.getMessage()); }
        try { assertLedgerUnchanged(destinationBefore, destinationAfterLedger, "Destination"); }
        catch (AssertionError e) { checks.fail(e.getMessage()); }
        checks.assertAll();
    }

    private void printLedgerEvidence(String label, List<TransactionData> before, List<TransactionData> after) {
        System.out.println(label + " ledger count | Before: " + before.size() + " | After: " + after.size());
        for (TransactionData entry : after) {
            System.out.println(label + " ledger entry: " + entry.getTransactionId() + " | "
                    + entry.getTransactionDate() + " | " + entry.getDescription()
                    + " | Debit: " + entry.getDebitAmount() + " | Credit: " + entry.getCreditAmount());
        }
    }

    private void verifyRejectedTransfer(String amount) {
        ProvisionedCustomer customer = CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);
        AccountData source = customer.sourceAccount();
        AccountData destination = customer.destinationAccount();
        String from = source.getAccountNumber();
        String to = destination.getAccountNumber();
        List<TransactionData> sourceBefore = readLedger(from);
        List<TransactionData> destinationBefore = readLedger(to);

        transferFundsPage.openTransferFundsPage();
        assertAccountOptions(transferFundsPage.getFromAccountOptions(), customer, "Source");
        assertAccountOptions(transferFundsPage.getToAccountOptions(), customer, "Destination");
        System.out.println("Invalid transfer input: [" + amount + "]");
        TransferFundsPage.TransferOutcome outcome =
                transferFundsPage.transferFunds(amount, from, to);
        System.out.println("Transfer outcome: " + outcome);
        String heading = outcome == TransferFundsPage.TransferOutcome.ERROR
                ? transferFundsPage.getErrorHeading() : transferFundsPage.getSuccessHeading();
        String message = outcome == TransferFundsPage.TransferOutcome.ERROR
                ? transferFundsPage.getErrorMessage() : transferFundsPage.getSuccessMessage();
        System.out.println("Response heading: " + heading);
        System.out.println("Response message: " + message);

        accountsOverviewPage.openAccountsOverview();
        Assert.assertEquals(accountsOverviewPage.getAccountCount(), 2);
        Assert.assertEquals(new HashSet<>(accountsOverviewPage.getAllAccountNumbers()),
                Set.of(from, to), "Account membership changed");
        for (AccountData before : List.of(source, destination)) {
            AccountData after = findAccount(before.getAccountNumber());
            assertAmountEquals(after.getBalance(), before.getBalance(),
                    "Unchanged balance " + before.getAccountNumber());
            assertAmountEquals(after.getAvailableAmount(), before.getAvailableAmount(),
                    "Unchanged available amount " + before.getAccountNumber());
        }
        assertAmountEquals(accountsOverviewPage.calculateTotalBalance(),
                customer.getTotalBalance(), "Unchanged calculated total");
        assertAmountEquals(accountsOverviewPage.getDisplayedTotalBalance(),
                customer.getTotalBalance(), "Unchanged displayed total");
        assertLedgerUnchanged(sourceBefore, readLedger(from), "Source");
        assertLedgerUnchanged(destinationBefore, readLedger(to), "Destination");
        Assert.assertEquals(outcome, TransferFundsPage.TransferOutcome.ERROR,
                "Invalid amount must be rejected");
        Assert.assertEquals(heading, "Error!");
        Assert.assertFalse(message.isBlank(), "Error message must be displayed");
        System.out.println("Invalid transfer rejection and unchanged state: PASSED");
    }

    private void assertLedgerUnchanged(List<TransactionData> before,
            List<TransactionData> after, String label) {
        Assert.assertEquals(after.size(), before.size(), label + " unchanged ledger count");
        Set<String> beforeIds = new HashSet<>();
        Set<String> afterIds = new HashSet<>();
        for (TransactionData entry : before) {
            Assert.assertTrue(beforeIds.add(entry.getTransactionId()), label + " duplicate initial ID");
        }
        for (TransactionData entry : after) {
            Assert.assertTrue(afterIds.add(entry.getTransactionId()), label + " duplicate final ID");
        }
        Assert.assertEquals(afterIds, beforeIds, label + " unchanged transaction IDs");
        for (TransactionData old : before) {
            TransactionData current = after.stream()
                    .filter(t -> t.getTransactionId().equals(old.getTransactionId()))
                    .findFirst().orElseThrow();
            Assert.assertEquals(current.getTransactionDate(), old.getTransactionDate());
            Assert.assertEquals(current.getDescription(), old.getDescription());
            assertAmountEquals(current.getDebitAmount(), old.getDebitAmount(), label + " unchanged debit");
            assertAmountEquals(current.getCreditAmount(), old.getCreditAmount(), label + " unchanged credit");
        }
        System.out.println(label + " ledger unchanged: PASSED");
    }

    @Test(groups = {"transfer", "regression", "positive", "persistence"}, description = "TC_TF_024: Transfer balances and ledgers persist after re-login")
    public void verifyTransferPersistenceAfterRelogin() {
        ProvisionedCustomer customer = CustomerProvisioningUtils.provisionCustomerWithTwoAccounts(driver);
        String from = customer.getSourceAccountNumber();
        String to = customer.getDestinationAccountNumber();
        BigDecimal amount = new BigDecimal("50.00");
        executeTransfer(customer, customer.sourceAccount(), customer.destinationAccount(), amount, true);

        accountsOverviewPage.openAccountsOverview();
        AccountData sourceBefore = findAccount(from);
        AccountData destinationBefore = findAccount(to);
        List<TransactionData> sourceLedger = readLedger(from);
        List<TransactionData> destinationLedger = readLedger(to);

        com.parabank.pages.LoginPage loginPage = new com.parabank.pages.LoginPage(driver);
        accountsOverviewPage.logout();
        Assert.assertTrue(loginPage.isLoginFormDisplayed(), "Login form must appear after logout");
        System.out.println("Logout completed; re-authenticating the same customer");
        loginPage.login(customer.customer().getUsername(), customer.customer().getPassword());
        accountsOverviewPage.openAccountsOverview();
        Assert.assertEquals(accountsOverviewPage.getAccountCount(), 2, "Account count after re-login");
        Assert.assertEquals(new HashSet<>(accountsOverviewPage.getAllAccountNumbers()),
                Set.of(from, to), "Account membership after re-login");
        AccountData sourceAfter = findAccount(from);
        AccountData destinationAfter = findAccount(to);
        assertAmountEquals(sourceAfter.getBalance(), sourceBefore.getBalance(), "Persisted source balance");
        assertAmountEquals(destinationAfter.getBalance(), destinationBefore.getBalance(), "Persisted destination balance");
        assertAmountEquals(sourceAfter.getAvailableAmount(), sourceBefore.getAvailableAmount(), "Persisted source available amount");
        assertAmountEquals(destinationAfter.getAvailableAmount(), destinationBefore.getAvailableAmount(), "Persisted destination available amount");
        assertAmountEquals(accountsOverviewPage.getDisplayedTotalBalance(), customer.getTotalBalance(), "Persisted displayed total");
        assertAmountEquals(accountsOverviewPage.calculateTotalBalance(), customer.getTotalBalance(), "Persisted calculated total");
        List<TransactionData> sourceAfterLedger = readLedger(from);
        assertAmountEquals(accountDetailsPage.getBalance(), sourceBefore.getBalance(), "Persisted source details balance");
        assertAmountEquals(accountDetailsPage.getAvailableBalance(), sourceBefore.getAvailableAmount(), "Persisted source details available amount");
        assertLedgerUnchanged(sourceLedger, sourceAfterLedger, "Source after re-login");
        List<TransactionData> destinationAfterLedger = readLedger(to);
        assertAmountEquals(accountDetailsPage.getBalance(), destinationBefore.getBalance(), "Persisted destination details balance");
        assertAmountEquals(accountDetailsPage.getAvailableBalance(), destinationBefore.getAvailableAmount(), "Persisted destination details available amount");
        assertLedgerUnchanged(destinationLedger, destinationAfterLedger, "Destination after re-login");
        System.out.println("Transfer persistence after re-login: PASSED");
    }

    private AccountData findAccount(String accountNumber) {
        return accountsOverviewPage.getAllAccounts().stream()
                .filter(a -> accountNumber.equals(a.getAccountNumber()))
                .findFirst().orElseThrow();
    }

    private void executeTransfer(ProvisionedCustomer customer, AccountData source,
            AccountData destination, BigDecimal amount, boolean validateLedger) {
        String from = source.getAccountNumber();
        String to = destination.getAccountNumber();
        BigDecimal totalBefore = source.getBalance().add(destination.getBalance());

        Assert.assertNotEquals(from, to, "Accounts must be distinct");
        Assert.assertTrue(source.getAvailableAmount().compareTo(amount) >= 0,
                "Insufficient available funds for test prerequisite");
        Assert.assertTrue(source.getBalance().compareTo(amount) >= 0,
                "Insufficient balance for test prerequisite");
        List<TransactionData> sourceBefore = List.of();
        List<TransactionData> destinationBefore = List.of();
        if (validateLedger) {
            sourceBefore = readLedger(from);
            destinationBefore = readLedger(to);
        }
        transferFundsPage.openTransferFundsPage();
        assertAccountOptions(transferFundsPage.getFromAccountOptions(), customer, "Source");
        assertAccountOptions(transferFundsPage.getToAccountOptions(), customer, "Destination");

        System.out.println("Transfer amount: " + amount);
        System.out.println("Source account: " + from + " | Before: " + source.getBalance());
        System.out.println("Destination account: " + to + " | Before: " + destination.getBalance());

        TransferFundsPage.TransferOutcome outcome =
                transferFundsPage.transferFunds(amount, from, to);
        Assert.assertEquals(outcome, TransferFundsPage.TransferOutcome.SUCCESS,
                "Transfer did not complete successfully");
        Assert.assertTrue(transferFundsPage.isTransferSuccessful(), "Success panel not displayed");
        Assert.assertEquals(transferFundsPage.getSuccessHeading(), "Transfer Complete!");
        assertAmountEquals(transferFundsPage.getTransferredAmount(), amount, "Confirmed transfer amount");
        Assert.assertEquals(transferFundsPage.getResultFromAccount(), from, "Confirmed source account");
        Assert.assertEquals(transferFundsPage.getResultToAccount(), to, "Confirmed destination account");
        System.out.println("Transfer confirmation: " + transferFundsPage.getSuccessMessage());

        accountsOverviewPage.openAccountsOverview();
        List<AccountData> accounts = accountsOverviewPage.getAllAccounts();
        Assert.assertEquals(accounts.size(), 2, "Account count changed");
        Assert.assertEquals(new HashSet<>(accountsOverviewPage.getAllAccountNumbers()),
                Set.of(from, to), "Account membership changed");
        AccountData sourceAfter = accounts.stream()
                .filter(a -> from.equals(a.getAccountNumber())).findFirst().orElseThrow();
        AccountData destinationAfter = accounts.stream()
                .filter(a -> to.equals(a.getAccountNumber())).findFirst().orElseThrow();
        BigDecimal expectedSource = source.getBalance().subtract(amount);
        BigDecimal expectedDestination = destination.getBalance().add(amount);
        assertAmountEquals(sourceAfter.getBalance(), expectedSource, "Source balance after transfer");
        assertAmountEquals(destinationAfter.getBalance(), expectedDestination, "Destination balance after transfer");
        assertAmountEquals(accountsOverviewPage.calculateTotalBalance(), totalBefore, "Calculated total after transfer");
        assertAmountEquals(accountsOverviewPage.getDisplayedTotalBalance(), totalBefore, "Displayed total after transfer");

        accountsOverviewPage.openAccountDetails(from);
        Assert.assertEquals(accountDetailsPage.getAccountNumber(), from);
        assertAmountEquals(accountDetailsPage.getBalance(), expectedSource, "Source details balance");
        assertAmountEquals(accountDetailsPage.getAvailableBalance(), sourceAfter.getAvailableAmount(), "Source available amount consistency");
        accountsOverviewPage.openAccountsOverview();
        accountsOverviewPage.openAccountDetails(to);
        Assert.assertEquals(accountDetailsPage.getAccountNumber(), to);
        assertAmountEquals(accountDetailsPage.getBalance(), expectedDestination, "Destination details balance");
        assertAmountEquals(accountDetailsPage.getAvailableBalance(), destinationAfter.getAvailableAmount(), "Destination available amount consistency");
        if (validateLedger) {
            TransactionData debit = assertLedgerChange(sourceBefore, readLedger(from), amount, true);
            TransactionData credit = assertLedgerChange(destinationBefore, readLedger(to), amount, false);
            Assert.assertNotEquals(debit.getTransactionId(), credit.getTransactionId(), "Ledger IDs must be distinct");
            Assert.assertEquals(debit.getTransactionDate(), credit.getTransactionDate(), "Transfer dates differ");
            System.out.println("Transfer transaction history validation: PASSED");
        }
        System.out.println("Valid funds transfer validation: PASSED");
    }

    private List<TransactionData> readLedger(String accountNumber) {
        accountsOverviewPage.openAccountsOverview();
        accountsOverviewPage.openAccountDetails(accountNumber);
        Assert.assertEquals(accountDetailsPage.getAccountNumber(), accountNumber);
        List<TransactionData> transactions = List.copyOf(accountDetailsPage.getAllTransactions());
        System.out.println("Account " + accountNumber + " | Ledger count: " + transactions.size());
        return transactions;
    }

    private TransactionData assertLedgerChange(List<TransactionData> before,
            List<TransactionData> after, BigDecimal amount, boolean debit) {
        String label = debit ? "Source" : "Destination";
        Set<String> beforeIds = new HashSet<>();
        Set<String> afterIds = new HashSet<>();
        for (TransactionData entry : before) {
            Assert.assertTrue(beforeIds.add(entry.getTransactionId()), label + " duplicate initial ID");
        }
        for (TransactionData entry : after) {
            Assert.assertTrue(afterIds.add(entry.getTransactionId()), label + " duplicate final ID");
        }
        Assert.assertEquals(after.size(), before.size() + 1, label + " ledger count");
        Assert.assertTrue(afterIds.containsAll(beforeIds), label + " prior transaction missing");
        for (TransactionData old : before) {
            TransactionData current = after.stream()
                    .filter(t -> t.getTransactionId().equals(old.getTransactionId()))
                    .findFirst().orElseThrow();
            Assert.assertEquals(current.getTransactionDate(), old.getTransactionDate());
            Assert.assertEquals(current.getDescription(), old.getDescription());
            assertAmountEquals(current.getDebitAmount(), old.getDebitAmount(), label + " retained debit");
            assertAmountEquals(current.getCreditAmount(), old.getCreditAmount(), label + " retained credit");
        }
        List<TransactionData> added = after.stream()
                .filter(t -> !beforeIds.contains(t.getTransactionId())).toList();
        Assert.assertEquals(added.size(), 1, label + " new transaction count");
        TransactionData entry = added.get(0);
        Assert.assertTrue(entry.getTransactionId().matches("\\d+"), "Invalid transaction ID");
        Assert.assertEquals(entry.getDescription(), debit ? "Funds Transfer Sent" : "Funds Transfer Received");
        assertAmountEquals(entry.getDebitAmount(), debit ? amount : BigDecimal.ZERO, label + " new debit");
        assertAmountEquals(entry.getCreditAmount(), debit ? BigDecimal.ZERO : amount, label + " new credit");
        Assert.assertTrue(debit ? entry.isDebitTransaction() : entry.isCreditTransaction(), label + " transaction direction");
        System.out.println(label + " new transaction: " + entry.getTransactionId()
                + " | " + entry.getTransactionDate() + " | " + entry.getDescription());
        return entry;
    }

    private void assertAccountOptions(List<String> options,
            ProvisionedCustomer customer, String label) {
        Set<String> expected = Set.of(customer.getSourceAccountNumber(),
                customer.getDestinationAccountNumber());
        Assert.assertEquals(options.size(), expected.size(), label + " option count mismatch");
        Assert.assertEquals(new HashSet<>(options).size(), options.size(), label + " duplicate options");
        Assert.assertEquals(new HashSet<>(options), expected, label + " account membership mismatch");
        System.out.println(label + " account options: " + options);
    }

    // ==================================================
    // MONETARY ASSERTION HELPER
    // ==================================================
    private void assertAmountEquals(
            BigDecimal actual,
            BigDecimal expected,
            String message) {
        System.out.println(
                message
                + " | Expected: " + expected
                + " | Actual: " + actual);
        Assert.assertTrue(
                CurrencyUtils.areAmountsEqual(
                        expected,
                        actual),
                message
                + " | Expected: " + expected
                + " | Actual: " + actual);
    }

    @Test(groups = {"transfer", "known-defect", "negative", "boundary"}, description = "TC_TF_021: Excess decimal precision handled safely")
    public void verifyExcessDecimalPrecision() {
        verifyBoundaryTransfer("10.005", false);
    }

    @Test(groups = {"transfer", "known-defect", "negative"}, description = "TC_TF_022: Same-account transfer must be rejected")
    public void verifySameAccountTransferRejected() {
        verifyBoundaryTransfer("50.00", true);
    }

    private void verifyBoundaryTransfer(String input, boolean sameAccount) {
        ProvisionedCustomer customer = CustomerProvisioningUtils.provisionCustomerWithTwoAccounts(driver);
        AccountData source = customer.sourceAccount();
        AccountData destination = customer.destinationAccount();
        String from = source.getAccountNumber();
        String other = destination.getAccountNumber();
        String to = sameAccount ? from : other;
        List<TransactionData> sourceBefore = readLedger(from);
        List<TransactionData> destinationBefore = readLedger(other);
        transferFundsPage.openTransferFundsPage();
        assertAccountOptions(transferFundsPage.getFromAccountOptions(), customer, "Source");
        assertAccountOptions(transferFundsPage.getToAccountOptions(), customer, "Destination");
        System.out.println("Boundary transfer: " + input + " | From: " + from + " | To: " + to);
        TransferFundsPage.TransferOutcome outcome = transferFundsPage.transferFunds(input, from, to);
        boolean accepted = outcome == TransferFundsPage.TransferOutcome.SUCCESS;
        System.out.println("Transfer outcome: " + outcome);
        System.out.println("Response: " + (accepted ? transferFundsPage.getSuccessMessage() : transferFundsPage.getErrorMessage()));
        org.testng.asserts.SoftAssert checks = new org.testng.asserts.SoftAssert();
        BigDecimal applied = BigDecimal.ZERO;
        if (sameAccount) {
            checks.assertEquals(outcome, TransferFundsPage.TransferOutcome.ERROR,
                    "Same-account transfer must be rejected (assumed business rule)");
        } else if (accepted) {
            applied = transferFundsPage.getTransferredAmount();
            BigDecimal rounded = new BigDecimal(input).setScale(2, java.math.RoundingMode.HALF_UP);
            checks.assertTrue(CurrencyUtils.areAmountsEqual(rounded, applied),
                    "Confirmed amount must match proposed HALF_UP rounding policy");
            checks.assertEquals(transferFundsPage.getResultFromAccount(), from);
            checks.assertEquals(transferFundsPage.getResultToAccount(), to);
        }
        AccountsOverviewPage.OverviewOutcome overview = accountsOverviewPage.openAccountsOverviewWithOutcome();
        if (overview == AccountsOverviewPage.OverviewOutcome.ERROR) {
            String message = accountsOverviewPage.getOverviewErrorMessage();
            System.out.println("Post-transfer Accounts Overview error: " + message);
            checks.fail("Accounts Overview unavailable after transfer: " + message
                    + "; post-transfer balances and ledgers could not be verified");
            checks.assertAll();
            return;
        }
        checks.assertEquals(accountsOverviewPage.getAccountCount(), 2);
        checks.assertEquals(new HashSet<>(accountsOverviewPage.getAllAccountNumbers()), Set.of(from, other));
        AccountData sourceAfter = findAccount(from);
        AccountData destinationAfter = findAccount(other);
        BigDecimal movement = sameAccount ? BigDecimal.ZERO : applied;
        for (AccountData[] pair : List.of(new AccountData[]{source, sourceAfter},
                new AccountData[]{destination, destinationAfter})) {
            System.out.println("Account " + pair[0].getAccountNumber() + " | Before: "
                    + pair[0].getBalance() + " | After: " + pair[1].getBalance());
        }
        checks.assertTrue(CurrencyUtils.areAmountsEqual(source.getBalance().subtract(movement), sourceAfter.getBalance()), "Source balance");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(destination.getBalance().add(movement), destinationAfter.getBalance()), "Destination balance");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(source.getAvailableAmount().subtract(movement), sourceAfter.getAvailableAmount()), "Source available amount");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(destination.getAvailableAmount().add(movement), destinationAfter.getAvailableAmount()), "Destination available amount");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(customer.getTotalBalance(), accountsOverviewPage.getDisplayedTotalBalance()), "Displayed total conserved");
        checks.assertTrue(CurrencyUtils.areAmountsEqual(customer.getTotalBalance(), accountsOverviewPage.calculateTotalBalance()), "Calculated total conserved");
        List<TransactionData> sourceAfterLedger = readLedger(from);
        List<TransactionData> destinationAfterLedger = readLedger(other);
        printLedgerEvidence("Source", sourceBefore, sourceAfterLedger);
        printLedgerEvidence("Destination", destinationBefore, destinationAfterLedger);
        if (sameAccount || !accepted) {
            try { assertLedgerUnchanged(sourceBefore, sourceAfterLedger, "Source"); }
            catch (AssertionError e) { checks.fail(e.getMessage()); }
            try { assertLedgerUnchanged(destinationBefore, destinationAfterLedger, "Destination"); }
            catch (AssertionError e) { checks.fail(e.getMessage()); }
        } else {
            try {
                TransactionData debit = assertLedgerChange(sourceBefore, sourceAfterLedger, applied, true);
                TransactionData credit = assertLedgerChange(destinationBefore, destinationAfterLedger, applied, false);
                checks.assertNotEquals(debit.getTransactionId(), credit.getTransactionId());
                checks.assertEquals(debit.getTransactionDate(), credit.getTransactionDate());
            } catch (AssertionError e) { checks.fail(e.getMessage()); }
        }
        checks.assertAll();
    }
}
