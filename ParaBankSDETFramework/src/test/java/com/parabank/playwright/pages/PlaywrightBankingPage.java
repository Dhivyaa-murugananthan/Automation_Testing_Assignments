package com.parabank.playwright.pages;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import com.parabank.utils.CurrencyUtils;

public class PlaywrightBankingPage {

    private final Page page;

    public PlaywrightBankingPage(Page page) {

        this.page = page;
    }

    public void openAccountsOverview() {

        clickLink("Accounts Overview");

        assertThat(page.locator("#showOverview h1.title"))
                .hasText("Accounts Overview");

        assertThat(page.locator("#accountTable"))
                .isVisible();

        assertThat(page.locator("#accountTable tbody a").first())
                .isVisible();

        assertThat(totalBalanceLocator())
                .hasText(Pattern.compile(
                        ".*\\d+\\.\\d{2}.*"));
    }

    public String getFirstAccountNumber() {

        Locator firstAccount =
                page.locator("#accountTable tbody a").first();

        assertThat(firstAccount).isVisible();

        return firstAccount.innerText().trim();
    }

    public List<String> getAllAccountNumbers() {

        Locator accounts =
                page.locator("#accountTable tbody a");

        assertThat(accounts.first()).isVisible();

        List<String> accountNumbers = new ArrayList<>();

        for (String account : accounts.allTextContents()) {

            accountNumbers.add(account.trim());
        }

        return accountNumbers;
    }

    public BigDecimal getAccountBalance(String accountNumber) {

        Locator accountRow = page.locator(
                "#accountTable tbody tr")
            .filter(new Locator.FilterOptions()
                .setHas(page.getByRole(
                    AriaRole.LINK,
                    new Page.GetByRoleOptions()
                        .setName(accountNumber)
                        .setExact(true))));

        Locator balance = accountRow.locator("td").nth(1);

        assertThat(balance).isVisible();

        return CurrencyUtils.parseCurrency(
                balance.innerText().trim());
    }

    public BigDecimal getTotalBalance() {

        assertThat(totalBalanceLocator()).isVisible();

        return CurrencyUtils.parseCurrency(
                totalBalanceLocator().innerText().trim());
    }

    public String createSavingsAccount(String fundingAccount) {

        clickLink("Open New Account");

        assertThat(page.locator("#openAccountForm h1.title"))
                .hasText("Open New Account");

        page.locator("#type").selectOption(
                new SelectOption().setLabel("SAVINGS"));

        assertThat(page.locator(
                "#fromAccountId option[value='"
                + fundingAccount + "']"))
                .hasCount(1);

        page.locator("#fromAccountId")
                .selectOption(fundingAccount);

        page.locator("input[value='Open New Account']")
                .click();

        assertThat(page.locator("#openAccountResult h1.title"))
                .hasText("Account Opened!");

        assertThat(page.locator("#newAccountId"))
                .hasText(Pattern.compile("\\d+"));

        return page.locator("#newAccountId")
                .innerText().trim();
    }

    public void transferFunds(
            String sourceAccount,
            String destinationAccount,
            BigDecimal amount) {

        clickLink("Transfer Funds");

        assertThat(page.locator("#showForm h1.title"))
                .hasText("Transfer Funds");

        assertThat(page.locator(
                "#fromAccountId option[value='"
                + sourceAccount + "']"))
                .hasCount(1);

        assertThat(page.locator(
                "#toAccountId option[value='"
                + destinationAccount + "']"))
                .hasCount(1);

        page.locator("#amount")
                .fill(amount.toPlainString());

        page.locator("#fromAccountId")
                .selectOption(sourceAccount);

        page.locator("#toAccountId")
                .selectOption(destinationAccount);

        page.locator("input[value='Transfer']").click();

        assertThat(page.locator("#showResult h1.title"))
                .hasText("Transfer Complete!");

        assertThat(page.locator("#amountResult"))
                .hasText("$" + amount.toPlainString());

        assertThat(page.locator("#fromAccountIdResult"))
                .hasText(sourceAccount);

        assertThat(page.locator("#toAccountIdResult"))
                .hasText(destinationAccount);
    }

    public void openAccountDetails(String accountNumber) {

        openAccountsOverview();

        clickLink(accountNumber);

        assertThat(page.locator("#accountId"))
                .hasText(accountNumber);
    }

    public String getAccountType() {

        assertThat(page.locator("#accountType"))
                .hasText(Pattern.compile(".+"));

        return page.locator("#accountType")
                .innerText().trim();
    }

    public void assertTransactionDisplayed(
            String description,
            BigDecimal amount,
            boolean debit) {

        assertThat(page.locator("#transactionTable"))
                .isVisible();

        String expectedAmount =
                "$" + amount.toPlainString();

        int amountColumn = debit ? 3 : 4;
        int oppositeColumn = debit ? 4 : 3;

        Locator descriptionLink = page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions()
                    .setName(description)
                    .setExact(true));

        Locator descriptionRows = page.locator(
                "#transactionTable tbody tr")
            .filter(new Locator.FilterOptions()
                .setHas(descriptionLink));

        assertThat(descriptionRows.first()).isVisible();

        // Exact text matching without Java-specific regex.
        Locator amountCell = page.locator(
                "td:nth-child(" + amountColumn + ")")
            .and(page.getByText(
                expectedAmount,
                new Page.GetByTextOptions()
                    .setExact(true)));

        Locator transaction = descriptionRows.filter(
                new Locator.FilterOptions()
                    .setHas(amountCell));

        // Diagnostic output for matching description rows.
        System.out.println(
                "[PLAYWRIGHT] Account details URL: "
                + page.url());

        System.out.println(
                "[PLAYWRIGHT] Expected description: "
                + description);

        System.out.println(
                "[PLAYWRIGHT] Expected amount: "
                + expectedAmount);

        System.out.println(
                "[PLAYWRIGHT] Matching description rows: "
                + descriptionRows.count());

        for (String row : descriptionRows.allInnerTexts()) {

            System.out.println(
                    "[PLAYWRIGHT] Transaction row: " + row);
        }

        assertThat(transaction).hasCount(1);

        assertThat(transaction).isVisible();

        assertThat(transaction.locator(
                "td:nth-child(" + amountColumn + ")"))
                .hasText(expectedAmount);

        assertThat(transaction.locator(
                "td:nth-child(" + oppositeColumn + ")"))
                .hasText("");

        Locator transactionLink =
                transaction.locator("td:nth-child(2) a");

        assertThat(transactionLink).isVisible();

        assertThat(transactionLink).hasText(description);

        assertThat(transactionLink).hasAttribute(
                "href",
                Pattern.compile(
                    ".*transaction\\.htm\\?id=\\d+$"));

        System.out.println(
                "[PLAYWRIGHT] Verified "
                + (debit ? "Debit" : "Credit")
                + " | Description: " + description
                + " | Amount: " + expectedAmount);

        System.out.println(
                "[PLAYWRIGHT] Transaction link: "
                + transactionLink.getAttribute("href"));
    }

    private Locator totalBalanceLocator() {

        return page.locator(
                "//table[@id='accountTable']/tbody/tr"
                + "[td[1][normalize-space()='Total']]/td[2]");
    }

    private void clickLink(String name) {

        page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions()
                    .setName(name)
                    .setExact(true))
            .click();
    }
}