
package com.parabank.utils;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import com.parabank.models.CustomerData;
import com.parabank.models.PayeeData;

public final class TestDataGenerator {

    private TestDataGenerator() {
    }

    // ==========================================
    // Common test data generation
    // ==========================================

    public static String generateUniqueId() {

        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);
    }

    public static String generateUniqueUsername() {

        return "sdet_" + generateUniqueId();
    }

    public static String generatePassword() {

        return "Qa@" + generateUniqueId() + "9";
    }

    // ==========================================
    // Customer test data generation
    // ==========================================

    public static CustomerData generateValidCustomer() {

        String username = generateUniqueUsername();
        String password = generatePassword();

        return new CustomerData(
                "Test",
                "Customer",
                "1234 street",
                "Chennai",
                "Tamil Nadu",
                "600001",
                "8000000000",
                "123",
                username,
                password,
                password
        );
    }

    public static CustomerData generateEmptyCustomer() {

        return new CustomerData(
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                ""
        );
    }

    // ==========================================
    // Payee test data generation
    // ==========================================

    public static String generatePayeeAccountNumber() {

        return String.valueOf(
                ThreadLocalRandom.current()
                        .nextInt(100000, 1000000)
        );
    }

    public static PayeeData generateValidPayee() {

        String accountNumber =
                generatePayeeAccountNumber();

        return new PayeeData(
                "Electricity Board",
                "123 street",
                "Chennai",
                "Tamil Nadu",
                "641048",
                "8000000000",
                accountNumber,
                accountNumber
        );
    }

    public static PayeeData generateEmptyPayee() {

        return new PayeeData(
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                ""
        );
    }
}
