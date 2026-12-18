
package com.parabank.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.config.ConfigReader;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");

    private final By loginButton = By.cssSelector(
        "input[type='submit'][value='Log In']"
    );
    
    private final By errorMessage = By.cssSelector("p.error");
    
    private final By loginHeading =
            By.cssSelector("#leftPanel h2");

    // Constructor
    public LoginPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
            driver,
            Duration.ofSeconds(
                ConfigReader.getIntProperty("explicitWait")
            )
        );
    }

    // Page actions
    public void enterUsername(String username) {

        wait.until(
            ExpectedConditions.visibilityOfElementLocated(usernameField)
        ).clear();

        driver.findElement(usernameField).sendKeys(username);
    }

    public void enterPassword(String password) {

        wait.until(
            ExpectedConditions.visibilityOfElementLocated(passwordField)
        ).clear();

        driver.findElement(passwordField).sendKeys(password);
    }

    public void clickLogin() {

        wait.until(
            ExpectedConditions.elementToBeClickable(loginButton)
        ).click();
    }

    public void login(String username, String password) {

        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }
    
    public String getErrorMessage() {

        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                errorMessage
            )
        ).getText();
    }
    

public String getLoginHeading() {

    return wait.until(
        ExpectedConditions.visibilityOfElementLocated(
            loginHeading
        )
    ).getText();
}

public boolean isLoginFormDisplayed() {

    return wait.until(
        ExpectedConditions.visibilityOfElementLocated(
            usernameField
        )
    ).isDisplayed()

    && wait.until(
        ExpectedConditions.visibilityOfElementLocated(
            passwordField
        )
    ).isDisplayed()

    && wait.until(
        ExpectedConditions.visibilityOfElementLocated(
            loginButton
        )
    ).isDisplayed();
}

}
