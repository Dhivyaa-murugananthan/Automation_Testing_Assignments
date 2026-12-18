package com.parabank.tests.ui;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.parabank.base.BaseTest;
import com.parabank.models.CustomerData;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.UpdateContactInfoPage;
import com.parabank.pages.UpdateContactInfoPage.UpdateOutcome;
import com.parabank.utils.CustomerProvisioningUtils;

public class UpdateContactInfoTest extends BaseTest {

    private UpdateContactInfoPage profilePage;
    private AccountsOverviewPage overviewPage;

    private CustomerData customer;

    private static final String UPDATED_ADDRESS =
            "45 Avinashi Road";

    private static final String UPDATED_CITY =
            "Coimbatore";

    private static final String UPDATED_STATE =
            "Tamil Nadu";

    private static final String UPDATED_ZIP_CODE =
            "641018";

    private static final String UPDATED_PHONE_NUMBER =
            "9000000001";

    @BeforeMethod(alwaysRun = true)
    public void initializePages() {

        customer = CustomerProvisioningUtils
                .provisionNewCustomer(driver);

        overviewPage = new AccountsOverviewPage(driver);

        profilePage = new UpdateContactInfoPage(driver);

        profilePage.openUpdateContactInfoPage();
    }

    @Test(
        description = "TC_UC_001 - Verify existing customer profile",
        groups = {
            "update-contact",
            "regression",
            "positive",
            "credential-independent"
        }
    )
    public void verifyExistingCustomerProfile() {

        Assert.assertEquals(
                profilePage.getPageHeading(),
                "Update Profile");

        Assert.assertTrue(
                profilePage.areProfileControlsDisplayed(),
                "Profile controls are missing");

        Assert.assertTrue(
                profilePage.isUpdateButtonEnabled(),
                "Update Profile button is disabled");

        Assert.assertEquals(
                profilePage.getFirstName(),
                customer.getFirstName());

        Assert.assertEquals(
                profilePage.getLastName(),
                customer.getLastName());

        Assert.assertEquals(
                profilePage.getAddress(),
                customer.getAddress());

        Assert.assertEquals(
                profilePage.getCity(),
                customer.getCity());

        Assert.assertEquals(
                profilePage.getState(),
                customer.getState());

        Assert.assertEquals(
                profilePage.getZipCode(),
                customer.getZipCode());

        Assert.assertEquals(
                profilePage.getPhoneNumber(),
                customer.getPhoneNumber());

        System.out.println(
                "All seven profile fields match registration data");

        System.out.println(
                "TC_UC_001 - Existing customer profile: PASSED");
    }

    @Test(
        description = "TC_UC_002 - Verify contact information update",
        groups = {
            "update-contact",
            "regression",
            "positive",
            "credential-independent"
        }
    )
    public void verifyContactInformationUpdate() {

        updateProfileAndAssertSuccess();

        // Reopen the profile to retrieve saved information.

        profilePage.openUpdateContactInfoPage();

        assertUpdatedProfile();

        System.out.println(
                "TC_UC_002 - Contact information update: PASSED");
    }

    @Test(
        description = "TC_UC_003 - Verify profile persistence after relogin",
        groups = {
            "update-contact",
            "regression",
            "positive",
            "persistence",
            "credential-independent"
        }
    )
    public void verifyProfilePersistenceAfterRelogin() {

        updateProfileAndAssertSuccess();

        overviewPage.logout();

        LoginPage loginPage = new LoginPage(driver);

        Assert.assertTrue(
                loginPage.isLoginFormDisplayed(),
                "Login form must appear after logout");

        loginPage.login(
                customer.getUsername(),
                customer.getPassword());

        Assert.assertEquals(
                overviewPage.getPageHeading(),
                "Accounts Overview",
                "Customer could not log in after profile update");

        profilePage.openUpdateContactInfoPage();

        assertUpdatedProfile();

        System.out.println(
                "Updated profile retained after logout and login");

        System.out.println(
                "TC_UC_003 - Profile persistence: PASSED");
    }

    private void updateProfileAndAssertSuccess() {

        Assert.assertNotEquals(
                customer.getAddress(),
                UPDATED_ADDRESS,
                "Updated address must differ from original");

        Assert.assertNotEquals(
                customer.getPhoneNumber(),
                UPDATED_PHONE_NUMBER,
                "Updated phone must differ from original");

        UpdateOutcome outcome =
                profilePage.updateContactDetails(
                        UPDATED_ADDRESS,
                        UPDATED_CITY,
                        UPDATED_STATE,
                        UPDATED_ZIP_CODE,
                        UPDATED_PHONE_NUMBER);

        Assert.assertEquals(
                outcome,
                UpdateOutcome.SUCCESS,
                "Contact information update failed");

        Assert.assertTrue(
                profilePage.isProfileUpdatedSuccessfully());

        Assert.assertFalse(
                profilePage.isErrorDisplayed());

        Assert.assertEquals(
                profilePage.getSuccessHeading(),
                "Profile Updated");

        Assert.assertEquals(
                profilePage.getSuccessMessage(),
                "Your updated address and phone number "
                + "have been added to the system.");

        System.out.println(
                "Profile update confirmation verified");
    }

    private void assertUpdatedProfile() {

        // Customer identity must remain unchanged.

        Assert.assertEquals(
                profilePage.getFirstName(),
                customer.getFirstName(),
                "First name changed unexpectedly");

        Assert.assertEquals(
                profilePage.getLastName(),
                customer.getLastName(),
                "Last name changed unexpectedly");

        // Verify saved contact information.

        Assert.assertEquals(
                profilePage.getAddress(),
                UPDATED_ADDRESS,
                "Updated address was not saved");

        Assert.assertEquals(
                profilePage.getCity(),
                UPDATED_CITY,
                "Updated city was not saved");

        Assert.assertEquals(
                profilePage.getState(),
                UPDATED_STATE,
                "State is incorrect");

        Assert.assertEquals(
                profilePage.getZipCode(),
                UPDATED_ZIP_CODE,
                "Updated zip code was not saved");

        Assert.assertEquals(
                profilePage.getPhoneNumber(),
                UPDATED_PHONE_NUMBER,
                "Updated phone number was not saved");

        System.out.println(
                "Updated address: " + profilePage.getAddress());

        System.out.println(
                "Updated city: " + profilePage.getCity());

        System.out.println(
                "Updated state: " + profilePage.getState());

        System.out.println(
                "Updated zip code: " + profilePage.getZipCode());

        System.out.println(
                "Updated phone: " + profilePage.getPhoneNumber());
    }
}