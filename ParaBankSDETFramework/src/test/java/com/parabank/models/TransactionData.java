
package com.parabank.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class TransactionData {

    private final String transactionId;
    private final LocalDate transactionDate;
    private final String description;
    private final BigDecimal debitAmount;
    private final BigDecimal creditAmount;

    // ==========================================
    // Constructor
    // ==========================================

    public TransactionData(
            String transactionId,
            LocalDate transactionDate,
            String description,
            BigDecimal debitAmount,
            BigDecimal creditAmount) {

        if (transactionId == null
                || transactionId.isBlank()) {

            throw new IllegalArgumentException(
                    "Transaction ID must not be empty"
            );
        }

        if (description == null
                || description.isBlank()) {

            throw new IllegalArgumentException(
                    "Transaction description must not be empty"
            );
        }

        this.transactionId = transactionId.strip();

        this.transactionDate =
                Objects.requireNonNull(
                        transactionDate,
                        "Transaction date must not be null"
                );

        this.description = description.strip();

        this.debitAmount =
                Objects.requireNonNull(
                        debitAmount,
                        "Debit amount must not be null"
                );

        this.creditAmount =
                Objects.requireNonNull(
                        creditAmount,
                        "Credit amount must not be null"
                );
    }

    // ==========================================
    // Getter methods
    // ==========================================

    public String getTransactionId() {

        return transactionId;
    }

    public LocalDate getTransactionDate() {

        return transactionDate;
    }

    public String getDescription() {

        return description;
    }

    public BigDecimal getDebitAmount() {

        return debitAmount;
    }

    public BigDecimal getCreditAmount() {

        return creditAmount;
    }

    // ==========================================
    // Transaction classification methods
    // ==========================================

    public boolean isDebitTransaction() {

        return debitAmount.compareTo(BigDecimal.ZERO) > 0
                && creditAmount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isCreditTransaction() {

        return creditAmount.compareTo(BigDecimal.ZERO) > 0
                && debitAmount.compareTo(BigDecimal.ZERO) == 0;
    }
}
