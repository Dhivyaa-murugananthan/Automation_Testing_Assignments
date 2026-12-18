
package com.parabank.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.parabank.config.ConfigReader;
import com.parabank.driver.DriverFactory;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {

        // Initialize browser
        DriverFactory.initDriver();

        // Get WebDriver instance
        driver = DriverFactory.getDriver();

        // Navigate to application
        driver.get(ConfigReader.getProperty("baseUrl"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        // Close browser
        DriverFactory.quitDriver();
    }
    
    public WebDriver getDriverForReporting() {

        return driver;
    }
    
}
