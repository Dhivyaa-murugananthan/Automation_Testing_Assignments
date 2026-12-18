package com.parabank.tests.ui;

import java.net.URI;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.config.ConfigReader;
import com.parabank.pages.LoginPage;
import com.parabank.utils.EnvironmentValidator;

public class BrowserSmokeTest extends BaseTest {

    @Test(groups = {
            "smoke",
            "regression",
            "environment",
            "credential-independent"
    })
    public void verifyApplicationLaunch() {

        // Detect known environment blockers
        EnvironmentValidator.validateApplicationAvailability(driver);

        // Retrieve expected and actual application URLs
        String environment = ConfigReader.getEnvironment();
        String expectedUrl = ConfigReader.getBaseUrl();
        String actualUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();

        URI expectedUri = URI.create(expectedUrl);
        URI actualUri = URI.create(actualUrl);

        System.out.println(
                "[SMOKE] Active environment: " + environment
        );

        System.out.println(
                "[SMOKE] Expected URL: " + expectedUrl
        );

        System.out.println(
                "[SMOKE] Actual URL: " + actualUrl
        );

        System.out.println(
                "[SMOKE] Page title: " + pageTitle
        );

        // Verify URL scheme
        Assert.assertEquals(
                actualUri.getScheme(),
                expectedUri.getScheme(),
                "Application URL scheme mismatch"
        );

        // Verify environment host
        Assert.assertEquals(
                actualUri.getHost(),
                expectedUri.getHost(),
                "Application host mismatch"
        );

        // Verify effective application port
        Assert.assertEquals(
                getEffectivePort(actualUri),
                getEffectivePort(expectedUri),
                "Application port mismatch"
        );

        // Verify application path
        Assert.assertEquals(
                actualUri.getPath(),
                expectedUri.getPath(),
                "Application path mismatch"
        );

        // Verify application title
        Assert.assertTrue(
                pageTitle.contains("ParaBank"),
                "Unexpected application page title: " + pageTitle
        );

        // Verify login page readiness
        LoginPage loginPage = new LoginPage(driver);

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Customer login form is not displayed"
        );

        System.out.println(
                "[SMOKE] URL scheme verified: "
                        + actualUri.getScheme()
        );

        System.out.println(
                "[SMOKE] Host verified: "
                        + actualUri.getHost()
        );

        System.out.println(
                "[SMOKE] Port verified: "
                        + getEffectivePort(actualUri)
        );

        System.out.println(
                "[SMOKE] Application path verified: "
                        + actualUri.getPath()
        );

        System.out.println(
                "[SMOKE] Customer login form displayed"
        );

        System.out.println(
                "TC_SMOKE_001 - Application launch : PASSED"
        );
    }

    private int getEffectivePort(URI uri) {

        if (uri.getPort() != -1) {
            return uri.getPort();
        }

        if ("https".equalsIgnoreCase(uri.getScheme())) {
            return 443;
        }

        if ("http".equalsIgnoreCase(uri.getScheme())) {
            return 80;
        }

        throw new IllegalArgumentException(
                "Unsupported URL scheme: " + uri.getScheme()
        );
    }
}