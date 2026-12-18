package com.parabank.playwright.base;

import java.nio.file.Path;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.parabank.config.ConfigReader;

public class PlaywrightBaseTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeMethod(alwaysRun = true)
    public void setUpPlaywright() {

        playwright = Playwright.create();

        boolean headless = Boolean.parseBoolean(
                System.getProperty("headless", "false"));

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                    .setHeadless(headless));

        context = browser.newContext(
                new Browser.NewContextOptions()
                    .setViewportSize(1440, 900));

        page = context.newPage();

        page.setDefaultTimeout(
                ConfigReader.getIntProperty("explicitWait")
                    * 1000.0);

        page.navigate(ConfigReader.getBaseUrl());

        System.out.println("[PLAYWRIGHT] Browser initialized");
        System.out.println("[PLAYWRIGHT] URL: " + page.url());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownPlaywright(ITestResult result) {

        try {

            if (page != null
                    && !page.isClosed()
                    && result.getStatus() == ITestResult.FAILURE) {

                Path screenshotPath = Path.of(
                        "target",
                        "playwright-screenshots",
                        result.getName()
                            + "_"
                            + System.currentTimeMillis()
                            + ".png");

                page.screenshot(
                        new Page.ScreenshotOptions()
                            .setPath(screenshotPath)
                            .setFullPage(true));

                System.out.println(
                        "[PLAYWRIGHT] Failure screenshot: "
                        + screenshotPath);
            }

        } catch (Exception e) {

            System.err.println(
                    "[PLAYWRIGHT] Screenshot failed: "
                    + e.getMessage());

        } finally {

            try {

                if (context != null) {
                    context.close();
                }

            } finally {

                try {

                    if (browser != null) {
                        browser.close();
                    }

                } finally {

                    if (playwright != null) {
                        playwright.close();
                    }

                    System.out.println(
                            "[PLAYWRIGHT] Browser resources closed");
                }
            }
        }
    }
    public Page getPageForReporting() {

        return page;
    }
}