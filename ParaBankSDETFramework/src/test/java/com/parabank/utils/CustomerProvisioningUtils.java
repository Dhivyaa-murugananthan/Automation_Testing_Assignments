
package com.parabank.utils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.openqa.selenium.WebDriver;

import com.parabank.config.ConfigReader;
import com.parabank.models.AccountData;
import com.parabank.models.CustomerData;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.OpenNewAccountPage;
import com.parabank.pages.RegistrationPage;

public final class CustomerProvisioningUtils {

    private static final String REGISTRATION_SUCCESS_MESSAGE =
            "Your account was created successfully. "
            + "You are now logged in.";

    private CustomerProvisioningUtils() {

    }

    // ==================================================
    // TWO-ACCOUNT PROVISIONING RESULT
    // ==================================================

    public record ProvisionedCustomer(
            CustomerData customer,
            AccountData sourceAccount,
            AccountData destinationAccount) {

        public ProvisionedCustomer {

            Objects.requireNonNull(
                    customer,
                    "Customer must not be null");

            Objects.requireNonNull(
                    sourceAccount,
                    "Source account must not be null");

            Objects.requireNonNull(
                    destinationAccount,
                    "Destination account must not be null");

            if (sourceAccount.getAccountNumber().equals(
                    destinationAccount.getAccountNumber())) {

                throw new IllegalArgumentException(
                        "Source and destination accounts "
                        + "must be different");
            }
        }

        public String getSourceAccountNumber() {

            return sourceAccount.getAccountNumber();
        }

        public String getDestinationAccountNumber() {

            return destinationAccount.getAccountNumber();
        }

        public BigDecimal getSourceBalance() {

            return sourceAccount.getBalance();
        }

        public BigDecimal getDestinationBalance() {

            return destinationAccount.getBalance();
        }

        public BigDecimal getTotalBalance() {

            return sourceAccount.getBalance()
                    .add(destinationAccount.getBalance());
        }

        // Avoid including customer credentials
        // in the default record representation.

        @Override
        public String toString() {

            return "ProvisionedCustomer{"
                    + "sourceAccount="
                    + getSourceAccountNumber()
                    + ", destinationAccount="
                    + getDestinationAccountNumber()
                    + "}";
        }
    }

    // ==================================================
    // EXISTING SINGLE-CUSTOMER PROVISIONING
    // ==================================================

    public static CustomerData provisionNewCustomer(
            WebDriver driver) {

        Objects.requireNonNull(
                driver,
                "WebDriver must not be null");

        EnvironmentValidator.validateApplicationAvailability(
                driver);

        CustomerData customer =
                TestDataGenerator.generateValidCustomer();

        RegistrationPage registrationPage =
                new RegistrationPage(
                        driver,
                        ConfigReader.getIntProperty(
                                "explicitWait"));

        AccountsOverviewPage accountsOverviewPage =
                new AccountsOverviewPage(driver);

        registrationPage.openRegistrationPage();

        registrationPage.register(customer);

        validateRegistration(
                registrationPage,
                customer);

        accountsOverviewPage.openAccountsOverview();

        List<AccountData> initialAccounts =
                accountsOverviewPage.getAllAccounts();

        validateInitialAccounts(initialAccounts);

        return customer;
    }

    // ==================================================
    // NEW TWO-ACCOUNT CUSTOMER PROVISIONING
    // ==================================================

    public static ProvisionedCustomer
            provisionCustomerWithTwoAccounts(
                    WebDriver driver) {

        Objects.requireNonNull(
                driver,
                "WebDriver must not be null");

        // Step 1: Register a fresh customer.

        CustomerData customer =
                provisionNewCustomer(driver);

        AccountsOverviewPage accountsOverviewPage =
                new AccountsOverviewPage(driver);

        OpenNewAccountPage openNewAccountPage =
                new OpenNewAccountPage(driver);

        // Step 2: Capture the initial account.

        List<AccountData> accountsBefore =
                accountsOverviewPage.getAllAccounts();

        if (accountsBefore.size() != 1) {

            throw new IllegalStateException(
                    "Two-account provisioning requires "
                    + "exactly one initial account. Found: "
                    + accountsBefore.size());
        }

        AccountData initialAccount =
                accountsBefore.get(0);

        String sourceAccountNumber =
                initialAccount.getAccountNumber();

        BigDecimal totalBefore =
                accountsOverviewPage.calculateTotalBalance();

        validateAmount(
                totalBefore,
                accountsOverviewPage.getDisplayedTotalBalance(),
                "Initial total balance mismatch");

        // Step 3: Open the new account form.

        openNewAccountPage.openNewAccountPage();

        BigDecimal minimumDeposit =
                openNewAccountPage.getMinimumDepositAmount();

        if (minimumDeposit.compareTo(
                BigDecimal.ZERO) <= 0) {

            throw new IllegalStateException(
                    "Invalid minimum deposit amount: "
                    + minimumDeposit);
        }

        // Step 4: Validate funding eligibility.

        if (initialAccount.getBalance()
                .compareTo(minimumDeposit) < 0

                || initialAccount.getAvailableAmount()
                .compareTo(minimumDeposit) < 0) {

            throw new IllegalStateException(
                    "Initial account has insufficient "
                    + "funds for second-account provisioning");
        }

        if (!openNewAccountPage.getFundingAccountOptions()
                .contains(sourceAccountNumber)) {

            throw new IllegalStateException(
                    "Initial account is unavailable "
                    + "in the funding account dropdown");
        }

        // Step 5: Create a SAVINGS account.

        String destinationAccountNumber =
                openNewAccountPage.createAccount(
                        "SAVINGS",
                        sourceAccountNumber);

        if (!openNewAccountPage
                .isAccountOpenedSuccessfully()) {

            throw new IllegalStateException(
                    "Second account creation failed");
        }

        if (destinationAccountNumber == null

                || !destinationAccountNumber.matches("\\d+")

                || sourceAccountNumber.equals(
                        destinationAccountNumber)) {

            throw new IllegalStateException(
                    "Invalid second account number: "
                    + destinationAccountNumber);
        }

        // Step 6: Capture updated account information.

        accountsOverviewPage.openAccountsOverview();

        List<AccountData> accountsAfter =
                accountsOverviewPage.getAllAccounts();

        if (accountsAfter.size() != 2) {

            throw new IllegalStateException(
                    "Expected exactly two bank accounts. "
                    + "Actual count: "
                    + accountsAfter.size());
        }

        AccountData sourceAccount =
                findAccountByNumber(
                        accountsAfter,
                        sourceAccountNumber);

        AccountData destinationAccount =
                findAccountByNumber(
                        accountsAfter,
                        destinationAccountNumber);

        // Step 7: Validate provisioning balances.

        BigDecimal expectedSourceBalance =
                initialAccount.getBalance()
                        .subtract(minimumDeposit);

        BigDecimal expectedSourceAvailable =
                initialAccount.getAvailableAmount()
                        .subtract(minimumDeposit);

        validateAmount(
                expectedSourceBalance,
                sourceAccount.getBalance(),
                "Source account balance mismatch");

        validateAmount(
                expectedSourceAvailable,
                sourceAccount.getAvailableAmount(),
                "Source available amount mismatch");

        validateAmount(
                minimumDeposit,
                destinationAccount.getBalance(),
                "Destination account balance mismatch");

        validateAmount(
                minimumDeposit,
                destinationAccount.getAvailableAmount(),
                "Destination available amount mismatch");

        BigDecimal totalAfter =
                sourceAccount.getBalance()
                        .add(destinationAccount.getBalance());

        validateAmount(
                totalBefore,
                totalAfter,
                "Total balance changed during provisioning");

        validateAmount(
                totalAfter,
                accountsOverviewPage.getDisplayedTotalBalance(),
                "Displayed total balance mismatch");

        // Step 8: Return the provisioning result.

        return new ProvisionedCustomer(
                customer,
                sourceAccount,
                destinationAccount);
    }

    // ==================================================
    // REGISTRATION VALIDATION
    // ==================================================

    private static void validateRegistration(
            RegistrationPage registrationPage,
            CustomerData customer) {

        String actualSuccessMessage =
                registrationPage.getSuccessMessage();

        if (!REGISTRATION_SUCCESS_MESSAGE.equals(
                actualSuccessMessage)) {

            throw new IllegalStateException(
                    "Customer provisioning failed. "
                    + "Unexpected registration message: "
                    + actualSuccessMessage);
        }

        String expectedHeading =
                "Welcome " + customer.getUsername();

        String actualHeading =
                registrationPage.getPageHeading();

        if (!expectedHeading.equals(actualHeading)) {

            throw new IllegalStateException(
                    "Customer provisioning failed. "
                    + "Unexpected registration heading: "
                    + actualHeading);
        }

        if (!registrationPage.isAccountServicesDisplayed()) {

            throw new IllegalStateException(
                    "Customer provisioning failed. "
                    + "Authenticated Account Services "
                    + "menu is not displayed");
        }

        if (registrationPage.isRegistrationFormDisplayed()) {

            throw new IllegalStateException(
                    "Customer provisioning failed. "
                    + "Registration form remains visible "
                    + "after successful registration");
        }
    }

    // ==================================================
    // INITIAL ACCOUNT VALIDATION
    // ==================================================

    private static void validateInitialAccounts(
            List<AccountData> accounts) {

        if (accounts == null || accounts.isEmpty()) {

            throw new IllegalStateException(
                    "Customer provisioning failed. "
                    + "No initial bank accounts are available");
        }

        for (AccountData account : accounts) {

            String accountNumber =
                    account.getAccountNumber();

            if (!accountNumber.matches("\\d+")) {

                throw new IllegalStateException(
                        "Customer provisioning failed. "
                        + "Invalid initial account number: "
                        + accountNumber);
            }
        }
    }

    // ==================================================
    // ACCOUNT LOOKUP
    // ==================================================

    private static AccountData findAccountByNumber(
            List<AccountData> accounts,
            String accountNumber) {

        return accounts.stream()

                .filter(account ->
                        account.getAccountNumber()
                                .equals(accountNumber))

                .findFirst()

                .orElseThrow(() ->
                        new IllegalStateException(
                                "Account not found: "
                                + accountNumber));
    }

    // ==================================================
    // MONETARY VALIDATION
    // ==================================================

    private static void validateAmount(
            BigDecimal expected,
            BigDecimal actual,
            String message) {

        if (!CurrencyUtils.areAmountsEqual(
                expected,
                actual)) {

            throw new IllegalStateException(
                    message
                    + " | Expected: " + expected
                    + " | Actual: " + actual);
        }
    }
}
