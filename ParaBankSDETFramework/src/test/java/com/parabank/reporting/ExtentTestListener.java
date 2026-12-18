
package com.parabank.reporting;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import org.testng.IExecutionListener;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;

import com.microsoft.playwright.Page;

import com.parabank.base.BaseTest;
import com.parabank.playwright.base.PlaywrightBaseTest;

public class ExtentTestListener implements
        ITestListener,
        IExecutionListener,
        IInvokedMethodListener {

    private static final Logger LOGGER =
            LogManager.getLogger(ExtentTestListener.class);

    private static final String REPORT_TEST =
            "extentTest";

    @Override
    public void onExecutionStart() {

        ExtentReportManager.getReport();

        LOGGER.info(
                "========== AUTOMATION EXECUTION STARTED ==========");
    }

    @Override
    public void onTestStart(ITestResult result) {

        getOrCreateTest(result);

        LOGGER.info("TEST STARTED: {}", getTestName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        ExtentTest test = getOrCreateTest(result);

        test.pass("Test executed successfully.");

        test.info("Execution duration: "
                + getDuration(result) + " ms");

        LOGGER.info("TEST PASSED: {} | Duration: {} ms",
                getTestName(result),
                getDuration(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTest test = getOrCreateTest(result);

        Throwable throwable = result.getThrowable();

        if (throwable != null) {

            test.fail(throwable);

        } else {

            test.fail("Test failed.");
        }

        test.info("Execution duration: "
                + getDuration(result) + " ms");

        LOGGER.error(
                "TEST FAILED: " + getTestName(result),
                throwable);
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        ExtentTest test = getOrCreateTest(result);

        Throwable throwable = result.getThrowable();

        if (throwable != null) {

            test.skip(throwable);

        } else {

            test.skip("Test execution skipped.");
        }

        LOGGER.warn("TEST SKIPPED: {}", getTestName(result));
    }

    @Override
    public void afterInvocation(
            IInvokedMethod method,
            ITestResult result) {

        if (method.isTestMethod()
                && result.getStatus() == ITestResult.FAILURE) {

            captureFailureScreenshot(result);
        }

        if (method.isConfigurationMethod()
                && result.getStatus() == ITestResult.FAILURE) {

            ExtentTest configurationTest =
                    ExtentReportManager.getReport()
                        .createTest(
                            "Configuration failure: "
                            + getTestName(result));

            configurationTest.assignCategory(
                    "configuration");

            if (result.getThrowable() != null) {

                configurationTest.fail(
                        result.getThrowable());

            } else {

                configurationTest.fail(
                        "Configuration method failed.");
            }

            LOGGER.error(
                    "CONFIGURATION FAILED: "
                    + getTestName(result),
                    result.getThrowable());
        }
    }

    private void captureFailureScreenshot(
            ITestResult result) {

        try {

            byte[] screenshot = null;

            String technology = "";

            Object instance = result.getInstance();

            if (instance instanceof BaseTest seleniumTest) {

                WebDriver driver =
                        seleniumTest.getDriverForReporting();

                if (driver instanceof TakesScreenshot camera) {

                    screenshot = camera.getScreenshotAs(
                            OutputType.BYTES);

                    technology = "selenium";
                }

            } else if (instance instanceof
                    PlaywrightBaseTest playwrightTest) {

                Page page =
                        playwrightTest.getPageForReporting();

                if (page != null && !page.isClosed()) {

                    screenshot = page.screenshot(
                            new Page.ScreenshotOptions()
                                .setFullPage(true));

                    technology = "playwright";
                }
            }

            if (screenshot == null) {

                return;
            }

            Path directory =
                    Path.of("target", "screenshots");

            Files.createDirectories(directory);

            String fileName =
                    technology + "_"
                    + result.getMethod().getMethodName()
                    + "_"
                    + UUID.randomUUID()
                    + ".png";

            Path screenshotPath =
                    directory.resolve(fileName);

            Files.write(screenshotPath, screenshot);

            String base64Screenshot =
                    Base64.getEncoder()
                        .encodeToString(screenshot);

            getOrCreateTest(result).info(
                    "Failure screenshot",
                    MediaEntityBuilder
                        .createScreenCaptureFromBase64String(
                                base64Screenshot)
                        .build());

            LOGGER.info(
                    "Screenshot saved: {}",
                    screenshotPath.toAbsolutePath());

        } catch (Exception e) {

            LOGGER.warn(
                    "Unable to capture failure screenshot: {}",
                    getTestName(result), e);
        }
    }

    private ExtentTest getOrCreateTest(
            ITestResult result) {

        Object existing =
                result.getAttribute(REPORT_TEST);

        if (existing instanceof ExtentTest test) {

            return test;
        }

        String description =
                result.getMethod().getDescription();

        ExtentTest test =
                ExtentReportManager.getReport()
                    .createTest(
                        getTestName(result),
                        description == null
                            ? ""
                            : description);

        String[] groups =
                result.getMethod().getGroups();

        if (groups.length > 0) {

            test.assignCategory(groups);
        }

        result.setAttribute(REPORT_TEST, test);

        return test;
    }

    private String getTestName(ITestResult result) {

        return result.getTestClass()
                    .getRealClass()
                    .getSimpleName()
                + "."
                + result.getMethod().getMethodName();
    }

    private long getDuration(ITestResult result) {

        return Math.max(
                0L,
                result.getEndMillis()
                    - result.getStartMillis());
    }

    @Override
    public void onExecutionFinish() {

        ExtentReportManager.flushReport();

        LOGGER.info(
                "Extent report generated: "
                + "target/extent-reports/ParaBankExtentReport.html");

        LOGGER.info(
                "========== AUTOMATION EXECUTION COMPLETED ==========");
    }
}
