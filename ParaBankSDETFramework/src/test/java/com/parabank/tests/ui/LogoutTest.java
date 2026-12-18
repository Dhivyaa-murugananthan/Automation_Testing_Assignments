
package com.parabank.tests.ui;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.config.CredentialProvider;
import com.parabank.pages.LoginPage;
import com.parabank.pages.AccountsOverviewPage;

public class LogoutTest extends BaseTest {

    // Reusable authentication precondition
    private AccountsOverviewPage loginSuccessfully() {

        CredentialProvider credentials =
                new CredentialProvider();

        String validUsername =
                credentials.getUsername();

        String validPassword =
                credentials.getPassword();

        LoginPage loginPage = new LoginPage(driver);

        loginPage.login(validUsername, validPassword);

        AccountsOverviewPage overviewPage =
                new AccountsOverviewPage(driver);

        Assert.assertEquals(
                overviewPage.getPageHeading(),
                "Accounts Overview",
                "Login precondition failed"
        );

        Assert.assertFalse(
                overviewPage.getFirstAccountNumber().isBlank(),
                "Account information did not load"
        );

        return overviewPage;
    }

    // TC_LOGOUT_001 - Successful logout
    @Test(groups = {
            "logout",
            "positive",
            "smoke",
            "regression",
            "credential-dependent"
    })
    public void verifySuccessfulLogout() {

        AccountsOverviewPage overviewPage =
                loginSuccessfully();

        overviewPage.logout();

        LoginPage loginPage = new LoginPage(driver);

        Assert.assertEquals(
                loginPage.getLoginHeading(),
                "Customer Login",
                "Customer Login heading is not displayed"
        );

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Login form is not displayed after logout"
        );

        System.out.println(
                "TC_LOGOUT_001 - Successful logout : PASSED"
        );
    }

    // TC_LOGOUT_002 - Direct access after logout
    @Test(groups = {
            "logout",
            "security",
            "negative",
            "regression",
            "credential-dependent"
    })
    public void verifyDirectAccessAfterLogout() {

        AccountsOverviewPage overviewPage =
                loginSuccessfully();

        String protectedUrl = driver.getCurrentUrl();

        overviewPage.logout();

        driver.navigate().to(protectedUrl);

        LoginPage loginPage = new LoginPage(driver);

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Login form is not displayed"
        );

        Assert.assertFalse(
                overviewPage.isAccountInformationVisible(),
                "Protected account information is accessible"
        );

        System.out.println(
                "TC_LOGOUT_002 - Direct access blocked : PASSED"
        );
    }

    // TC_LOGOUT_003 - Known defect retest
    // BUG_PB_001
    @Test(groups = {
            "logout",
            "security",
            "negative",
            "known-defect",
            "defect-retest",
            "credential-dependent"
    })
    public void verifyBrowserBackAfterLogout() {

        AccountsOverviewPage overviewPage =
                loginSuccessfully();

        overviewPage.logout();

        LoginPage loginPage = new LoginPage(driver);

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Logout precondition failed"
        );

        driver.navigate().back();

        Assert.assertFalse(
                overviewPage.isAccountInformationVisible(),
                "BUG_PB_001: Account information remains "
                + "visible after browser Back"
        );

        System.out.println(
                "TC_LOGOUT_003 - Browser Back validation : PASSED"
        );
    }

    // TC_LOGOUT_004 - Refresh after browser Back
    @Test(groups = {
            "logout",
            "security",
            "negative",
            "regression",
            "credential-dependent"
    })
    public void verifyRefreshAfterBrowserBack() {

        AccountsOverviewPage overviewPage =
                loginSuccessfully();

        overviewPage.logout();

        driver.navigate().back();

        driver.navigate().refresh();

        LoginPage loginPage = new LoginPage(driver);

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Login form is not displayed after refresh"
        );

        Assert.assertFalse(
                overviewPage.isAccountInformationVisible(),
                "Account information remains accessible "
                + "after refresh"
        );

        System.out.println(
                "TC_LOGOUT_004 - Refresh validation : PASSED"
        );
    }

    // TC_LOGOUT_005 - Re-login after logout
    @Test(groups = {
            "logout",
            "positive",
            "regression",
            "credential-dependent"
    })
    public void verifyReloginAfterLogout() {

        AccountsOverviewPage overviewPage =
                loginSuccessfully();

        overviewPage.logout();

        LoginPage loginPage = new LoginPage(driver);

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Logout precondition failed"
        );

        loginSuccessfully();

        System.out.println(
                "TC_LOGOUT_005 - Re-login : PASSED"
        );
    }
}
