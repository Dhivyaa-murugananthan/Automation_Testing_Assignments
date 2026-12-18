
package com.parabank.reporting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.parabank.config.ConfigReader;

public final class ExtentReportManager {

    private static ExtentReports extentReports;

    private static final Path REPORT_DIRECTORY =
            Path.of("target", "extent-reports");

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getReport() {

        if (extentReports == null) {

            try {

                Files.createDirectories(REPORT_DIRECTORY);

            } catch (IOException e) {

                throw new IllegalStateException(
                        "Unable to create report directory", e);
            }

            Path reportPath = REPORT_DIRECTORY.resolve(
                    "ParaBankExtentReport.html");

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(
                            reportPath.toString());

            sparkReporter.config().setDocumentTitle(
                    "ParaBank SDET Automation Report");

            sparkReporter.config().setReportName(
                    "ParaBank Full Stack Banking Automation");

            sparkReporter.config().setTheme(Theme.STANDARD);

            sparkReporter.config().setEncoding("UTF-8");

            extentReports = new ExtentReports();

            extentReports.attachReporter(sparkReporter);

            extentReports.setSystemInfo(
                    "Application", "ParaBank");

            extentReports.setSystemInfo(
                    "Environment",
                    ConfigReader.getEnvironment());

            extentReports.setSystemInfo(
                    "UI Base URL",
                    ConfigReader.getBaseUrl());

            extentReports.setSystemInfo(
                    "API Base URL",
                    ConfigReader.getApiBaseUrl());

            extentReports.setSystemInfo(
                    "Configured Selenium Browser",
                    ConfigReader.getProperty("browser"));

            extentReports.setSystemInfo(
                    "Playwright Browser", "Chromium");

            extentReports.setSystemInfo(
                    "Java Version",
                    System.getProperty("java.version"));

            extentReports.setSystemInfo(
                    "Operating System",
                    System.getProperty("os.name"));

            extentReports.setSystemInfo(
                    "Automation Technologies",
                    "Selenium, Playwright, REST Assured, JDBC");

            extentReports.setSystemInfo(
                    "Test Framework", "TestNG");

            extentReports.setSystemInfo(
                    "Automation Engineer",
                    "Dhivyaa Murugananthan");
        }

        return extentReports;
    }

    public static synchronized void flushReport() {

        if (extentReports != null) {

            extentReports.flush();
        }
    }
}
