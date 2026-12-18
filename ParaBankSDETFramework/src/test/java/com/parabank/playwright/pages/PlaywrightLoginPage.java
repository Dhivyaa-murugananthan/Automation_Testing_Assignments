package com.parabank.playwright.pages;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class PlaywrightLoginPage {

    private final Page page;

    public PlaywrightLoginPage(Page page) {

        this.page = page;
    }

    public void login(String username, String password) {

        assertLoginFormDisplayed();

        page.locator("input[name='username']")
                .fill(username);

        page.locator("input[name='password']")
                .fill(password);

        page.locator("input[value='Log In']").click();

        assertThat(page.locator("#showOverview h1.title"))
                .hasText("Accounts Overview");

        assertThat(page.locator("#accountTable"))
                .isVisible();
    }

    public void logout() {

        page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions()
                    .setName("Log Out")
                    .setExact(true))
            .click();

        assertLoginFormDisplayed();
    }

    public void assertLoginFormDisplayed() {

        assertThat(page.locator("input[name='username']"))
                .isVisible();

        assertThat(page.locator("input[name='password']"))
                .isVisible();

        assertThat(page.locator("input[value='Log In']"))
                .isVisible();
    }

    public void assertLoggedIn() {

        assertThat(
                page.getByRole(
                    AriaRole.LINK,
                    new Page.GetByRoleOptions()
                        .setName("Log Out")
                        .setExact(true)))
                .isVisible();
    }

    public String getDashboardHeading() {

        return page.locator("#showOverview h1.title")
                .innerText().trim();
    }
}