package com.parabank.tests.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.parabank.api.BankApiService;
import com.parabank.base.BaseTest;
import com.parabank.models.AccountData;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.utils.CustomerProvisioningUtils;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class UiApiIntegrationTest extends BaseTest {

    @Test(
        description = "TC_API_008 - Verify UI and API consistency",
        groups = {
            "api", "integration", "regression",
            "positive", "financial",
            "credential-independent"
        }
    )
    public void verifyUiApiAccountConsistency() {

        CustomerProvisioningUtils
                .provisionCustomerWithTwoAccounts(driver);

        AccountsOverviewPage overviewPage =
                new AccountsOverviewPage(driver);

        BankApiService bankApi =
                new BankApiService();

        List<AccountData> uiAccounts =
                overviewPage.getAllAccounts();

        Assert.assertFalse(
                uiAccounts.isEmpty(),
                "No accounts displayed in UI");

        BigDecimal uiTotal =
                overviewPage.getDisplayedTotalBalance();

        long firstAccountId = Long.parseLong(
                uiAccounts.get(0).getAccountNumber());

        Response firstAccountResponse =
                bankApi.getAccount(firstAccountId);

        firstAccountResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        long customerId = firstAccountResponse.jsonPath()
                .getLong("customerId");

        Response accountsResponse =
                bankApi.getCustomerAccounts(customerId);

        accountsResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        List<Map<String, Object>> apiAccounts =
                accountsResponse.jsonPath().getList("$");

        Assert.assertEquals(
                apiAccounts.size(),
                uiAccounts.size(),
                "UI and API account count mismatch");

        BigDecimal apiTotal = BigDecimal.ZERO;

        for (AccountData uiAccount : uiAccounts) {

            long accountId = Long.parseLong(
                    uiAccount.getAccountNumber());

            Map<String, Object> apiAccount =
                    apiAccounts.stream()
                        .filter(account ->
                            ((Number) account.get("id"))
                                .longValue() == accountId)
                        .findFirst()
                        .orElseThrow(() -> new AssertionError(
                            "Account missing in API: " + accountId));

            BigDecimal apiBalance = new BigDecimal(
                    apiAccount.get("balance").toString());

            assertAmountEquals(
                    uiAccount.getBalance(),
                    apiBalance,
                    "UI and API balance mismatch for " + accountId);

            apiTotal = apiTotal.add(apiBalance);

            overviewPage.openAccountDetails(
                    uiAccount.getAccountNumber());

            AccountDetailsPage detailsPage =
                    new AccountDetailsPage(driver);

            Assert.assertEquals(
                    detailsPage.getAccountNumber(),
                    String.valueOf(accountId));

            Assert.assertEquals(
                    detailsPage.getAccountType(),
                    apiAccount.get("type").toString());

            assertAmountEquals(
                    detailsPage.getBalance(),
                    apiBalance,
                    "Account details balance mismatch");

            System.out.println(
                    "Account: " + accountId
                    + " | UI balance: " + uiAccount.getBalance()
                    + " | API balance: " + apiBalance);

            overviewPage.openAccountsOverview();
        }

        assertAmountEquals(
                uiTotal,
                apiTotal,
                "UI and API total balance mismatch");

        System.out.println("UI total: " + uiTotal);
        System.out.println("API total: " + apiTotal);

        System.out.println(
                "TC_API_008 - UI and API consistency: PASSED");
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