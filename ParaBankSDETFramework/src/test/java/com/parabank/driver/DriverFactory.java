package com.parabank.driver;

import java.util.Locale;

import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.parabank.config.ConfigReader;

public final class DriverFactory {

    private static final ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();

    private DriverFactory() {
        // Prevent utility class instantiation
    }

    public static void initDriver() {

        // Prevent overwriting an existing driver
        if (driver.get() != null) {

            throw new IllegalStateException(
                "WebDriver already exists for thread: "
                + Thread.currentThread().threadId()
            );
        }

        String browser = ConfigReader.getProperty("browser");

        if (browser == null || browser.isBlank()) {

            throw new IllegalArgumentException(
                "Browser configuration is missing"
            );
        }

        browser = browser.trim().toLowerCase(Locale.ROOT);

        System.out.println(
            "[DRIVER] Initializing browser: " + browser
        );

        System.out.println(
            "[DRIVER] Thread ID: "
            + Thread.currentThread().threadId()
        );

        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        System.out.println("[DRIVER] Headless: " + headless);

        try {

            switch (browser) {

            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new", "--window-size=1440,900");
                }
                driver.set(new ChromeDriver(chromeOptions));
                break;

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless");
                }
                driver.set(new FirefoxDriver(firefoxOptions));
                break;

            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) {
                    edgeOptions.addArguments("--headless=new", "--window-size=1440,900");
                }
                driver.set(new EdgeDriver(edgeOptions));
                break;

            default:
                throw new IllegalArgumentException(
                    "Unsupported browser: " + browser
                );
            }

            if (headless) {
                getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(1440, 900));
            } else {
                getDriver().manage().window().maximize();
            }

            System.out.println(
                "[DRIVER] Session started: "
                + getSessionId(getDriver())
            );

        } catch (RuntimeException initializationException) {

            System.err.println(
                "[DRIVER] Browser initialization failed: "
                + initializationException.getMessage()
            );

            try {

                quitDriver();

            } catch (RuntimeException cleanupException) {

                initializationException.addSuppressed(
                    cleanupException
                );
            }

            throw initializationException;
        }
    }

    public static WebDriver getDriver() {

        return driver.get();
    }

    public static void quitDriver() {

        WebDriver currentDriver = driver.get();

        if (currentDriver == null) {

            driver.remove();

            return;
        }

        String sessionId = getSessionId(currentDriver);

        try {

            System.out.println(
                "[DRIVER] Closing session: " + sessionId
            );

            currentDriver.quit();

            System.out.println(
                "[DRIVER] Session closed: " + sessionId
            );

        } catch (NoSuchSessionException exception) {

            System.err.println(
                "[DRIVER] Session already unavailable: "
                + sessionId
            );

        } catch (RuntimeException exception) {

            System.err.println(
                "[DRIVER] Browser cleanup failed: "
                + exception.getMessage()
            );

            throw exception;

        } finally {

            driver.remove();

            System.out.println(
                "[DRIVER] ThreadLocal reference cleared"
            );
        }
    }

    private static String getSessionId(WebDriver currentDriver) {

        if (currentDriver instanceof RemoteWebDriver) {

            RemoteWebDriver remoteDriver =
                    (RemoteWebDriver) currentDriver;

            return String.valueOf(remoteDriver.getSessionId());
        }

        return "Unavailable";
    }
}
