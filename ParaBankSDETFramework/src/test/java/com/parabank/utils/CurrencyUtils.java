
package com.parabank.utils;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class CurrencyUtils {

    // Supported USD currency format
    private static final Pattern CURRENCY_PATTERN =
            Pattern.compile(
                "(?:-?\\$|\\$-)"
                + "(?:\\d{1,3}(?:,\\d{3})+|\\d+)"
                + "\\.\\d{2}"
            );

    // Prevent utility class instantiation
    private CurrencyUtils() {
    }

    // Validate currency format
    public static boolean isValidCurrencyFormat(
            String currencyText) {

        if (currencyText == null
                || currencyText.isBlank()) {

            return false;
        }

        return CURRENCY_PATTERN
                .matcher(currencyText.strip())
                .matches();
    }

    // Convert formatted currency into BigDecimal
    public static BigDecimal parseCurrency(
            String currencyText) {

        if (!isValidCurrencyFormat(currencyText)) {

            throw new IllegalArgumentException(
                    "Invalid currency value: "
                    + currencyText
            );
        }

        String normalizedValue = currencyText
                .strip()
                .replace("$", "")
                .replace(",", "");

        return new BigDecimal(normalizedValue);
    }

    // Compare two monetary values numerically
    public static boolean areAmountsEqual(
            BigDecimal expectedAmount,
            BigDecimal actualAmount) {

        if (expectedAmount == null
                || actualAmount == null) {

            throw new IllegalArgumentException(
                    "Monetary amounts must not be null"
            );
        }

        return expectedAmount.compareTo(actualAmount) == 0;
    }
}
