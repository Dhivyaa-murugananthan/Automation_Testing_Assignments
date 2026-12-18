
package com.parabank.models;

import java.math.BigDecimal;
import java.util.Objects;

public final class AccountData {

    // Account information
    private final String accountNumber;
    private final BigDecimal balance;
    private final BigDecimal availableAmount;

    // Constructor
    public AccountData(
            String accountNumber,
            BigDecimal balance,
            BigDecimal availableAmount) {

        if (accountNumber == null
                || accountNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Account number must not be empty"
            );
        }

        this.accountNumber = accountNumber.strip();

        this.balance = Objects.requireNonNull(
                balance,
                "Account balance must not be null"
        );

        this.availableAmount = Objects.requireNonNull(
                availableAmount,
                "Available amount must not be null"
        );
    }

    // Retrieve account number
    public String getAccountNumber() {

        return accountNumber;
    }

    // Retrieve account balance
    public BigDecimal getBalance() {

        return balance;
    }

    // Retrieve available amount
    public BigDecimal getAvailableAmount() {

        return availableAmount;
    }
}
