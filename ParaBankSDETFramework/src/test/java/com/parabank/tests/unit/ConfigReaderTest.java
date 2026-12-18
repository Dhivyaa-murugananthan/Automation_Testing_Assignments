
package com.parabank.tests.unit;

import java.util.Locale;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.parabank.config.ConfigReader;

public class ConfigReaderTest {

    private static final String LOCAL_UI_URL =
            "http://localhost:8080/parabank/index.htm";

    private static final String LOCAL_API_URL =
            "http://localhost:8080/parabank/services/bank";

    private static final String PUBLIC_UI_URL =
            "https://parabank.parasoft.com/parabank/index.htm";

    private static final String PUBLIC_API_URL =
            "https://parabank.parasoft.com/parabank/services/bank";

    private static final Set<String> SUPPORTED_ENVIRONMENTS =
            Set.of("local", "public");

    private String getExpectedEnvironment() {

        return System.getProperty("env", "local")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    // TC_CFG_001
    @Test(
        groups = {"unit", "configuration", "regression", "positive"},
        description = "Verify the active environment configuration"
    )
    public void verifyActiveEnvironment() {

        String actualEnvironment =
                ConfigReader.getEnvironment();

        String expectedEnvironment =
                getExpectedEnvironment();

        Assert.assertTrue(
                SUPPORTED_ENVIRONMENTS.contains(actualEnvironment),
                "Active environment is not supported"
        );

        Assert.assertEquals(
                actualEnvironment,
                expectedEnvironment,
                "Active environment does not match expected environment"
        );

        System.out.println(
                "[CONFIG TEST] Active environment: "
                        + actualEnvironment
        );
    }

    // TC_CFG_002
    @Test(
        groups = {"unit", "configuration", "regression", "positive"},
        description = "Verify environment-specific UI base URL"
    )
    public void verifyUiBaseUrl() {

        String expectedUrl =
                "local".equals(getExpectedEnvironment())
                        ? LOCAL_UI_URL
                        : PUBLIC_UI_URL;

        String actualUrl = ConfigReader.getBaseUrl();

        Assert.assertEquals(
                actualUrl,
                expectedUrl,
                "UI base URL does not match the selected environment"
        );

        System.out.println(
                "[CONFIG TEST] UI Base URL: " + actualUrl
        );
    }

    // TC_CFG_003
    @Test(
        groups = {"unit", "configuration", "regression", "positive"},
        description = "Verify environment-specific API base URL"
    )
    public void verifyApiBaseUrl() {

        String expectedUrl =
                "local".equals(getExpectedEnvironment())
                        ? LOCAL_API_URL
                        : PUBLIC_API_URL;

        String actualUrl = ConfigReader.getApiBaseUrl();

        Assert.assertEquals(
                actualUrl,
                expectedUrl,
                "API base URL does not match the selected environment"
        );

        System.out.println(
                "[CONFIG TEST] API Base URL: " + actualUrl
        );
    }

    // TC_CFG_004
    @Test(
        groups = {"unit", "configuration", "regression", "positive"},
        description = "Verify browser configuration"
    )
    public void verifyBrowserConfiguration() {

        String browser = ConfigReader.getProperty("browser");

        Assert.assertEquals(
                browser,
                "chrome",
                "Browser configuration does not match expected value"
        );

        System.out.println(
                "[CONFIG TEST] Browser: " + browser
        );
    }

    // TC_CFG_005
    @Test(
        groups = {"unit", "configuration", "regression", "positive"},
        description = "Verify explicit wait configuration"
    )
    public void verifyExplicitWait() {

        int explicitWait =
                ConfigReader.getIntProperty("explicitWait");

        Assert.assertEquals(
                explicitWait,
                10,
                "Explicit wait does not match expected value"
        );

        Assert.assertTrue(
                explicitWait > 0,
                "Explicit wait must be greater than zero"
        );

        System.out.println(
                "[CONFIG TEST] Explicit wait: "
                        + explicitWait + " seconds"
        );
    }

    // TC_CFG_006
    @Test(
        groups = {"unit", "configuration", "regression", "positive"},
        description = "Verify implicit wait configuration"
    )
    public void verifyImplicitWait() {

        int implicitWait =
                ConfigReader.getIntProperty("implicitWait");

        Assert.assertEquals(
                implicitWait,
                0,
                "Implicit wait does not match expected value"
        );

        Assert.assertTrue(
                implicitWait >= 0,
                "Implicit wait must not be negative"
        );

        System.out.println(
                "[CONFIG TEST] Implicit wait: "
                        + implicitWait + " seconds"
        );
    }

    // TC_CFG_007
    @Test(
        groups = {"unit", "configuration", "regression", "positive"},
        description = "Verify environment helper methods"
    )
    public void verifyEnvironmentHelperMethods() {

        String expectedEnvironment =
                getExpectedEnvironment();

        boolean expectedLocal =
                "local".equals(expectedEnvironment);

        boolean expectedPublic =
                "public".equals(expectedEnvironment);

        Assert.assertEquals(
                ConfigReader.isLocalEnvironment(),
                expectedLocal,
                "Local environment helper returned incorrect result"
        );

        Assert.assertEquals(
                ConfigReader.isPublicEnvironment(),
                expectedPublic,
                "Public environment helper returned incorrect result"
        );

        Assert.assertNotEquals(
                ConfigReader.isLocalEnvironment(),
                ConfigReader.isPublicEnvironment(),
                "Exactly one environment must be active"
        );

        System.out.println(
                "[CONFIG TEST] Local environment: "
                        + ConfigReader.isLocalEnvironment()
        );

        System.out.println(
                "[CONFIG TEST] Public environment: "
                        + ConfigReader.isPublicEnvironment()
        );
    }

    // TC_CFG_008
    @Test(
        groups = {"unit", "configuration", "regression"},
        description = "Verify backward-compatible property access"
    )
    public void verifyBackwardCompatiblePropertyAccess() {

        Assert.assertEquals(
                ConfigReader.getProperty("baseUrl"),
                ConfigReader.getBaseUrl(),
                "Legacy baseUrl access is inconsistent"
        );

        Assert.assertEquals(
                ConfigReader.getProperty("apiBaseUrl"),
                ConfigReader.getApiBaseUrl(),
                "API base URL access is inconsistent"
        );

        Assert.assertEquals(
                ConfigReader.getProperty("environment"),
                ConfigReader.getEnvironment(),
                "Environment property access is inconsistent"
        );

        Assert.assertEquals(
                ConfigReader.getProperty("explicitWait"),
                "10",
                "Explicit wait string value is incorrect"
        );

        Assert.assertEquals(
                ConfigReader.getProperty("implicitWait"),
                "0",
                "Implicit wait string value is incorrect"
        );

        System.out.println(
                "[CONFIG TEST] Backward-compatible access verified"
        );
    }

    // TC_CFG_009
    @Test(
        groups = {"unit", "configuration", "regression", "negative"},
        description = "Verify missing configuration property handling"
    )
    public void verifyMissingProperty() {

        IllegalStateException exception =
                Assert.expectThrows(
                        IllegalStateException.class,
                        () -> ConfigReader.getProperty(
                                "nonExistentProperty"
                        )
                );

        Assert.assertTrue(
                exception.getMessage().contains(
                        "Missing configuration property: nonExistentProperty"
                ),
                "Missing property exception message is incorrect"
        );

        System.out.println(
                "[CONFIG TEST] Expected exception: "
                        + exception.getMessage()
        );
    }

    // TC_CFG_010
    @Test(
        groups = {"unit", "configuration", "regression", "negative"},
        description = "Verify empty and blank property key handling"
    )
    public void verifyEmptyPropertyKey() {

        for (String key : new String[]{"", "   "}) {

            IllegalArgumentException exception =
                    Assert.expectThrows(
                            IllegalArgumentException.class,
                            () -> ConfigReader.getProperty(key)
                    );

            Assert.assertEquals(
                    exception.getMessage(),
                    "Configuration key must not be empty",
                    "Empty property key exception message is incorrect"
            );
        }

        System.out.println(
                "[CONFIG TEST] Empty and blank property keys rejected"
        );
    }

    // TC_CFG_011
    @Test(
        groups = {"unit", "configuration", "regression", "negative"},
        description = "Verify null property key handling"
    )
    public void verifyNullPropertyKey() {

        IllegalArgumentException exception =
                Assert.expectThrows(
                        IllegalArgumentException.class,
                        () -> ConfigReader.getProperty(null)
                );

        Assert.assertEquals(
                exception.getMessage(),
                "Configuration key must not be empty",
                "Null property key exception message is incorrect"
        );

        System.out.println(
                "[CONFIG TEST] Expected exception: "
                        + exception.getMessage()
        );
    }

    // TC_CFG_012
    @Test(
        groups = {"unit", "configuration", "regression", "negative"},
        description = "Verify non-integer configuration property handling"
    )
    public void verifyNonIntegerProperty() {

        IllegalArgumentException exception =
                Assert.expectThrows(
                        IllegalArgumentException.class,
                        () -> ConfigReader.getIntProperty("browser")
                );

        Assert.assertTrue(
                exception.getMessage().contains(
                        "Configuration property must be an integer: browser"
                ),
                "Non-integer property exception message is incorrect"
        );

        Assert.assertTrue(
                exception.getCause() instanceof NumberFormatException,
                "Original NumberFormatException cause was not preserved"
        );

        System.out.println(
                "[CONFIG TEST] Expected exception: "
                        + exception.getMessage()
        );
    }
}
