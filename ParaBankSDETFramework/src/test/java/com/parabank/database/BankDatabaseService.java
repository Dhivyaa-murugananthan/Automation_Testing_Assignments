package com.parabank.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BankDatabaseService {

    public record CustomerRecord(
            long id,
            String firstName,
            String lastName,
            String address,
            String city,
            String state,
            String zipCode,
            String phoneNumber,
            String username) {
    }

    public record AccountRecord(
            long id,
            long customerId,
            int type,
            BigDecimal balance) {
    }

    public record TransactionRecord(
            long id,
            long accountId,
            int type,
            LocalDate date,
            BigDecimal amount,
            String description) {
    }

    public CustomerRecord getCustomerByUsername(
            String username) throws SQLException {

        String sql = """
                SELECT id, first_name, last_name,
                       address, city, state, zip_code,
                       phone_number, username
                FROM Customer
                WHERE username = ?
                """;

        try (Connection connection =
                    DatabaseConnection.getConnection();

             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result =
                        statement.executeQuery()) {

                if (!result.next()) {

                    throw new SQLException(
                            "Customer not found: "
                            + username);
                }

                CustomerRecord customer =
                        new CustomerRecord(
                            result.getLong("id"),
                            result.getString("first_name"),
                            result.getString("last_name"),
                            result.getString("address"),
                            result.getString("city"),
                            result.getString("state"),
                            result.getString("zip_code"),
                            result.getString("phone_number"),
                            result.getString("username"));

                if (result.next()) {

                    throw new SQLException(
                            "Duplicate customer username: "
                            + username);
                }

                return customer;
            }
        }
    }

    public AccountRecord getAccount(
            long accountId) throws SQLException {

        String sql = """
                SELECT id, customer_id, type, balance
                FROM Account
                WHERE id = ?
                """;

        try (Connection connection =
                    DatabaseConnection.getConnection();

             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setLong(1, accountId);

            try (ResultSet result =
                        statement.executeQuery()) {

                if (!result.next()) {

                    throw new SQLException(
                            "Account not found: "
                            + accountId);
                }

                return mapAccount(result);
            }
        }
    }

    public List<AccountRecord> getCustomerAccounts(
            long customerId) throws SQLException {

        String sql = """
                SELECT id, customer_id, type, balance
                FROM Account
                WHERE customer_id = ?
                ORDER BY id
                """;

        List<AccountRecord> accounts =
                new ArrayList<>();

        try (Connection connection =
                    DatabaseConnection.getConnection();

             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setLong(1, customerId);

            try (ResultSet result =
                        statement.executeQuery()) {

                while (result.next()) {

                    accounts.add(mapAccount(result));
                }
            }
        }

        return List.copyOf(accounts);
    }

    public List<TransactionRecord> getAccountTransactions(
            long accountId) throws SQLException {

        String sql = """
                SELECT id, account_id, type, date,
                       amount, description
                FROM Transaction
                WHERE account_id = ?
                ORDER BY id
                """;

        List<TransactionRecord> transactions =
                new ArrayList<>();

        try (Connection connection =
                    DatabaseConnection.getConnection();

             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setLong(1, accountId);

            try (ResultSet result =
                        statement.executeQuery()) {

                while (result.next()) {

                    transactions.add(
                        new TransactionRecord(
                            result.getLong("id"),
                            result.getLong("account_id"),
                            result.getInt("type"),
                            result.getObject(
                                "date", LocalDate.class),
                            result.getBigDecimal("amount"),
                            result.getString("description")));
                }
            }
        }

        return List.copyOf(transactions);
    }

    private AccountRecord mapAccount(
            ResultSet result) throws SQLException {

        return new AccountRecord(
                result.getLong("id"),
                result.getLong("customer_id"),
                result.getInt("type"),
                result.getBigDecimal("balance"));
    }
}