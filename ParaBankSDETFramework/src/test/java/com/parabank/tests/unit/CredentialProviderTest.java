
package com.parabank.tests.unit;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.parabank.config.CredentialProvider;

@Test(groups = {"unit", "configuration", "credentials", "regression"})
public class CredentialProviderTest {

    private static final String LOCAL_USERNAME_KEY =
            "PARABANK_LOCAL_USERNAME";

    private static final String LOCAL_PASSWORD_KEY =
            "PARABANK_LOCAL_PASSWORD";

    private static final String PUBLIC_USERNAME_KEY =
            "PARABANK_PUBLIC_USERNAME";

    private static final String PUBLIC_PASSWORD_KEY =
            "PARABANK_PUBLIC_PASSWORD";

    // Simulated credentials for unit testing only
    private static final String LOCAL_USERNAME =
            "mock_local_user";

    private static final String LOCAL_PASSWORD =
            "mock_local_password";

    private static final String PUBLIC_USERNAME =
            "mock_public_user";

    private static final String PUBLIC_PASSWORD =
            "mock_public_password";

    private CredentialProvider createProvider(
            String environment,
            Map<String, String> variables) {

        return new CredentialProvider(
                environment,
                variables::get
        );
    }

    private Map<String, String> createCompleteEnvironment() {

        return Map.of(
                LOCAL_USERNAME_KEY, LOCAL_USERNAME,
                LOCAL_PASSWORD_KEY, LOCAL_PASSWORD,
                PUBLIC_USERNAME_KEY, PUBLIC_USERNAME,
                PUBLIC_PASSWORD_KEY, PUBLIC_PASSWORD
        );
    }

    private void assertMissingCredential(
            IllegalStateException exception,
            String variableName,
            String environment) {

        Assert.assertTrue(
                exception.getMessage().contains(variableName),
                "Exception must identify the missing variable"
        );

        Assert.assertTrue(
                exception.getMessage().contains(
                        "(environment: " + environment + ")"
                ),
                "Exception must identify the active environment"
        );
    }

    // TC_CRED_001
    @Test(groups = {"positive"})
    public void verifyLocalUsernameResolution() {

        CredentialProvider provider = createProvider(
                "local",
                createCompleteEnvironment()
        );

        Assert.assertEquals(
                provider.getUsernameVariableName(),
                LOCAL_USERNAME_KEY
        );

        Assert.assertEquals(
                provider.getUsername(),
                LOCAL_USERNAME
        );
    }

    // TC_CRED_002
    @Test(groups = {"positive"})
    public void verifyLocalPasswordResolution() {

        CredentialProvider provider = createProvider(
                "local",
                createCompleteEnvironment()
        );

        Assert.assertEquals(
                provider.getPasswordVariableName(),
                LOCAL_PASSWORD_KEY
        );

        Assert.assertTrue(
                LOCAL_PASSWORD.equals(provider.getPassword()),
                "Incorrect local password resolution"
        );
    }

    // TC_CRED_003
    @Test(groups = {"positive"})
    public void verifyPublicUsernameResolution() {

        CredentialProvider provider = createProvider(
                "public",
                createCompleteEnvironment()
        );

        Assert.assertEquals(
                provider.getUsernameVariableName(),
                PUBLIC_USERNAME_KEY
        );

        Assert.assertEquals(
                provider.getUsername(),
                PUBLIC_USERNAME
        );
    }

    // TC_CRED_004
    @Test(groups = {"positive"})
    public void verifyPublicPasswordResolution() {

        CredentialProvider provider = createProvider(
                "public",
                createCompleteEnvironment()
        );

        Assert.assertEquals(
                provider.getPasswordVariableName(),
                PUBLIC_PASSWORD_KEY
        );

        Assert.assertTrue(
                PUBLIC_PASSWORD.equals(provider.getPassword()),
                "Incorrect public password resolution"
        );
    }

    // TC_CRED_005
    @Test(groups = {"negative"})
    public void verifyMissingUsernameRejected() {

        CredentialProvider provider = createProvider(
                "local",
                Map.of(LOCAL_PASSWORD_KEY, LOCAL_PASSWORD)
        );

        IllegalStateException exception =
                Assert.expectThrows(
                        IllegalStateException.class,
                        provider::getUsername
                );

        assertMissingCredential(
                exception,
                LOCAL_USERNAME_KEY,
                "local"
        );

        Assert.assertFalse(provider.isUsernameConfigured());
        Assert.assertTrue(provider.isPasswordConfigured());
    }

    // TC_CRED_006
    @Test(groups = {"negative"})
    public void verifyMissingPasswordRejected() {

        CredentialProvider provider = createProvider(
                "local",
                Map.of(LOCAL_USERNAME_KEY, LOCAL_USERNAME)
        );

        IllegalStateException exception =
                Assert.expectThrows(
                        IllegalStateException.class,
                        provider::getPassword
                );

        assertMissingCredential(
                exception,
                LOCAL_PASSWORD_KEY,
                "local"
        );

        Assert.assertTrue(provider.isUsernameConfigured());
        Assert.assertFalse(provider.isPasswordConfigured());
    }

    // TC_CRED_007
    @Test(groups = {"negative"})
    public void verifyBlankUsernameRejected() {

        for (String blankValue : new String[]{"", "   "}) {

            CredentialProvider provider = createProvider(
                    "local",
                    Map.of(
                            LOCAL_USERNAME_KEY, blankValue,
                            LOCAL_PASSWORD_KEY, LOCAL_PASSWORD
                    )
            );

            IllegalStateException exception =
                    Assert.expectThrows(
                            IllegalStateException.class,
                            provider::getUsername
                    );

            assertMissingCredential(
                    exception,
                    LOCAL_USERNAME_KEY,
                    "local"
            );

            Assert.assertFalse(provider.isUsernameConfigured());
        }
    }

    // TC_CRED_008
    @Test(groups = {"negative"})
    public void verifyBlankPasswordRejected() {

        for (String blankValue : new String[]{"", "   "}) {

            CredentialProvider provider = createProvider(
                    "local",
                    Map.of(
                            LOCAL_USERNAME_KEY, LOCAL_USERNAME,
                            LOCAL_PASSWORD_KEY, blankValue
                    )
            );

            IllegalStateException exception =
                    Assert.expectThrows(
                            IllegalStateException.class,
                            provider::getPassword
                    );

            assertMissingCredential(
                    exception,
                    LOCAL_PASSWORD_KEY,
                    "local"
            );

            Assert.assertFalse(provider.isPasswordConfigured());
        }
    }

    // TC_CRED_009
    @Test(groups = {"negative"})
    public void verifyCrossEnvironmentFallbackPrevented() {

        CredentialProvider localProvider = createProvider(
                "local",
                Map.of(
                        PUBLIC_USERNAME_KEY, PUBLIC_USERNAME,
                        PUBLIC_PASSWORD_KEY, PUBLIC_PASSWORD
                )
        );

        assertMissingCredential(
                Assert.expectThrows(
                        IllegalStateException.class,
                        localProvider::getUsername
                ),
                LOCAL_USERNAME_KEY,
                "local"
        );

        assertMissingCredential(
                Assert.expectThrows(
                        IllegalStateException.class,
                        localProvider::getPassword
                ),
                LOCAL_PASSWORD_KEY,
                "local"
        );

        CredentialProvider publicProvider = createProvider(
                "public",
                Map.of(
                        LOCAL_USERNAME_KEY, LOCAL_USERNAME,
                        LOCAL_PASSWORD_KEY, LOCAL_PASSWORD
                )
        );

        assertMissingCredential(
                Assert.expectThrows(
                        IllegalStateException.class,
                        publicProvider::getUsername
                ),
                PUBLIC_USERNAME_KEY,
                "public"
        );

        assertMissingCredential(
                Assert.expectThrows(
                        IllegalStateException.class,
                        publicProvider::getPassword
                ),
                PUBLIC_PASSWORD_KEY,
                "public"
        );

        Assert.assertFalse(
                localProvider.areCredentialsConfigured()
        );

        Assert.assertFalse(
                publicProvider.areCredentialsConfigured()
        );
    }

    // TC_CRED_010
    @Test(groups = {"negative"})
    public void verifyLegacyCredentialFallbackPrevented() {

        Map<String, String> legacyVariables = Map.of(
                "PARABANK_USERNAME", "mock_legacy_user",
                "PARABANK_PASSWORD", "mock_legacy_password"
        );

        for (String environment : new String[]{"local", "public"}) {

            CredentialProvider provider = createProvider(
                    environment,
                    legacyVariables
            );

            assertMissingCredential(
                    Assert.expectThrows(
                            IllegalStateException.class,
                            provider::getUsername
                    ),
                    provider.getUsernameVariableName(),
                    environment
            );

            assertMissingCredential(
                    Assert.expectThrows(
                            IllegalStateException.class,
                            provider::getPassword
                    ),
                    provider.getPasswordVariableName(),
                    environment
            );

            Assert.assertFalse(
                    provider.areCredentialsConfigured()
            );
        }
    }

    // TC_CRED_011
    @Test(groups = {"negative"})
    public void verifyUnsupportedEnvironmentRejected() {

        IllegalArgumentException exception =
                Assert.expectThrows(
                        IllegalArgumentException.class,
                        () -> createProvider(
                                "invalid",
                                Map.of()
                        )
                );

        Assert.assertEquals(
                exception.getMessage(),
                "Unsupported credential environment: invalid"
        );
    }

    // TC_CRED_012
    @Test(groups = {"negative"})
    public void verifyNullEnvironmentRejected() {

        IllegalArgumentException exception =
                Assert.expectThrows(
                        IllegalArgumentException.class,
                        () -> createProvider(
                                null,
                                Map.of()
                        )
                );

        Assert.assertEquals(
                exception.getMessage(),
                "Credential environment must not be empty"
        );
    }

    // TC_CRED_013
    @Test(groups = {"negative"})
    public void verifyBlankEnvironmentRejected() {

        for (String environment : new String[]{"", "   "}) {

            IllegalArgumentException exception =
                    Assert.expectThrows(
                            IllegalArgumentException.class,
                            () -> createProvider(
                                    environment,
                                    Map.of()
                            )
                    );

            Assert.assertEquals(
                    exception.getMessage(),
                    "Credential environment must not be empty"
            );
        }
    }

    // TC_CRED_014
    @Test(groups = {"negative"})
    public void verifyNullEnvironmentReaderRejected() {

        NullPointerException exception =
                Assert.expectThrows(
                        NullPointerException.class,
                        () -> new CredentialProvider(
                                "local",
                                null
                        )
                );

        Assert.assertEquals(
                exception.getMessage(),
                "Environment reader must not be null"
        );
    }

    // TC_CRED_015
    @Test(groups = {"positive"})
    public void verifyEnvironmentNormalization() {

        CredentialProvider localProvider = createProvider(
                "  LOCAL  ",
                createCompleteEnvironment()
        );

        CredentialProvider publicProvider = createProvider(
                "  PuBLiC  ",
                createCompleteEnvironment()
        );

        Assert.assertEquals(
                localProvider.getEnvironment(),
                "local"
        );

        Assert.assertEquals(
                publicProvider.getEnvironment(),
                "public"
        );

        Assert.assertEquals(
                localProvider.getUsernameVariableName(),
                LOCAL_USERNAME_KEY
        );

        Assert.assertEquals(
                publicProvider.getPasswordVariableName(),
                PUBLIC_PASSWORD_KEY
        );
    }

    // TC_CRED_016
    @Test(groups = {"positive"})
    public void verifyCredentialConfigurationStatus() {

        CredentialProvider completeProvider = createProvider(
                "local",
                createCompleteEnvironment()
        );

        Assert.assertTrue(
                completeProvider.isUsernameConfigured()
        );

        Assert.assertTrue(
                completeProvider.isPasswordConfigured()
        );

        Assert.assertTrue(
                completeProvider.areCredentialsConfigured()
        );

        CredentialProvider emptyProvider = createProvider(
                "local",
                Map.of()
        );

        Assert.assertFalse(
                emptyProvider.isUsernameConfigured()
        );

        Assert.assertFalse(
                emptyProvider.isPasswordConfigured()
        );

        Assert.assertFalse(
                emptyProvider.areCredentialsConfigured()
        );

        CredentialProvider partialProvider = createProvider(
                "local",
                Map.of(LOCAL_USERNAME_KEY, LOCAL_USERNAME)
        );

        Assert.assertTrue(
                partialProvider.isUsernameConfigured()
        );

        Assert.assertFalse(
                partialProvider.isPasswordConfigured()
        );

        Assert.assertFalse(
                partialProvider.areCredentialsConfigured()
        );
    }

    // TC_CRED_017
    @Test(groups = {"positive"})
    public void verifyCombinedCredentialValidation() {

        CredentialProvider completeProvider = createProvider(
                "local",
                createCompleteEnvironment()
        );

        completeProvider.validateCredentials();

        CredentialProvider missingUsernameProvider =
                createProvider(
                        "local",
                        Map.of(
                                LOCAL_PASSWORD_KEY,
                                LOCAL_PASSWORD
                        )
                );

        assertMissingCredential(
                Assert.expectThrows(
                        IllegalStateException.class,
                        missingUsernameProvider::validateCredentials
                ),
                LOCAL_USERNAME_KEY,
                "local"
        );

        CredentialProvider missingPasswordProvider =
                createProvider(
                        "local",
                        Map.of(
                                LOCAL_USERNAME_KEY,
                                LOCAL_USERNAME
                        )
                );

        assertMissingCredential(
                Assert.expectThrows(
                        IllegalStateException.class,
                        missingPasswordProvider::validateCredentials
                ),
                LOCAL_PASSWORD_KEY,
                "local"
        );
    }

    // TC_CRED_018
    @Test(groups = {"positive"})
    public void verifyCredentialValuePreservation() {

        String usernameWithSpaces = " mock_user ";
        String passwordWithSpaces = " mock_password ";

        CredentialProvider provider = createProvider(
                "local",
                Map.of(
                        LOCAL_USERNAME_KEY, usernameWithSpaces,
                        LOCAL_PASSWORD_KEY, passwordWithSpaces
                )
        );

        Assert.assertTrue(
                usernameWithSpaces.equals(provider.getUsername()),
                "Username value must not be modified"
        );

        Assert.assertTrue(
                passwordWithSpaces.equals(provider.getPassword()),
                "Password value must not be modified"
        );

        Assert.assertTrue(
                provider.areCredentialsConfigured()
        );
    }
}
