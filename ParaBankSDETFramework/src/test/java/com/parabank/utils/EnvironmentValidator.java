
package com.parabank.utils;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.parabank.exceptions.EnvironmentBlockerException;
import java.util.Optional;

public final class EnvironmentValidator {

    private static final By BODY_LOCATOR =
            By.tagName("body");

    private static final String CLOUDFLARE_TITLE =
            "just a moment";

    private static final String SECURITY_VERIFICATION =
            "performing security verification";

    private static final String BOT_VERIFICATION =
            "verifies you are not a bot";

    private EnvironmentValidator() {
    }

    // ==========================================
    // Detect Cloudflare security verification
    // ==========================================

    public static boolean isCloudflareChallenge(
            WebDriver driver) {

        String title = driver.getTitle()
                .toLowerCase(Locale.ROOT);

        // Avoid unnecessary DOM inspection
        // on normal application pages
        if (!title.contains(CLOUDFLARE_TITLE)) {

            return false;
        }

        // Inspect the current document again if
        // navigation invalidates the body element
        WebDriverWait inspectionWait =
                new WebDriverWait(
                        driver,
                        Duration.ofSeconds(2)
                );

        inspectionWait.ignoring(
                StaleElementReferenceException.class
        );

        inspectionWait.withMessage(
                "Unable to inspect the security verification page"
        );

        return inspectionWait.until(currentDriver -> {

            String currentTitle =
                    currentDriver.getTitle()
                            .toLowerCase(Locale.ROOT);

            if (!currentTitle.contains(CLOUDFLARE_TITLE)) {

                return Optional.of(false);
            }

            String bodyText = currentDriver
                    .findElements(BODY_LOCATOR)
                    .stream()
                    .findFirst()
                    .map(element -> element.getText())
                    .orElse("")
                    .toLowerCase(Locale.ROOT);

            if (bodyText.isBlank()) {

                return null;
            }

            boolean challengeDetected =
                    bodyText.contains(SECURITY_VERIFICATION)
                    || bodyText.contains(BOT_VERIFICATION);

            return Optional.of(challengeDetected);

        }).orElseThrow();
    }

    // ==========================================
    // Validate application availability
    // ==========================================

    public static void validateApplicationAvailability(
            WebDriver driver) {

        if (isCloudflareChallenge(driver)) {

            throw new EnvironmentBlockerException(
                    "Cloudflare security verification detected. "
                    + "Application response could not be validated. "
                    + "Current URL: "
                    + driver.getCurrentUrl()
            );
        }
    }
}
