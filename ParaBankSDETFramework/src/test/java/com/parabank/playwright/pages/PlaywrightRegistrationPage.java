package com.parabank.playwright.pages;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.parabank.models.CustomerData;

public class PlaywrightRegistrationPage {

    private final Page page;

    public PlaywrightRegistrationPage(Page page) {

        this.page = page;
    }

    public void openRegistrationPage() {

        page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions()
                    .setName("Register")
                    .setExact(true))
            .click();

        assertThat(page.locator("#rightPanel h1.title"))
                .hasText("Signing up is easy!");
    }

    public void fillRegistrationForm(CustomerData customer) {

        page.locator("[id='customer.firstName']")
                .fill(customer.getFirstName());

        page.locator("[id='customer.lastName']")
                .fill(customer.getLastName());

        page.locator("[id='customer.address.street']")
                .fill(customer.getAddress());

        page.locator("[id='customer.address.city']")
                .fill(customer.getCity());

        page.locator("[id='customer.address.state']")
                .fill(customer.getState());

        page.locator("[id='customer.address.zipCode']")
                .fill(customer.getZipCode());

        page.locator("[id='customer.phoneNumber']")
                .fill(customer.getPhoneNumber());

        page.locator("[id='customer.ssn']")
                .fill(customer.getSsn());

        page.locator("[id='customer.username']")
                .fill(customer.getUsername());

        page.locator("[id='customer.password']")
                .fill(customer.getPassword());

        page.locator("#repeatedPassword")
                .fill(customer.getConfirmPassword());
    }

    public void register(CustomerData customer) {

        openRegistrationPage();

        fillRegistrationForm(customer);

        page.locator("input[value='Register']").click();

        assertThat(page.locator("#rightPanel h1.title"))
                .hasText("Welcome " + customer.getUsername());

        assertThat(page.locator("#rightPanel h1.title + p"))
                .hasText(
                    "Your account was created successfully. "
                    + "You are now logged in.");
    }

    public String getWelcomeHeading() {

        return page.locator("#rightPanel h1.title")
                .innerText().trim();
    }

    public String getSuccessMessage() {

        return page.locator("#rightPanel h1.title + p")
                .innerText().trim();
    }
}