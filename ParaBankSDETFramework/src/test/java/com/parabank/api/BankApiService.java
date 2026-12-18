package com.parabank.api;

import java.math.BigDecimal;

import io.restassured.response.Response;

public class BankApiService {

    public Response getCustomer(long customerId) {

        return ApiClient.request()
                .pathParam("customerId", customerId)
                .when()
                .get("/customers/{customerId}");
    }

    public Response getCustomerAccounts(long customerId) {

        return ApiClient.request()
                .pathParam("customerId", customerId)
                .when()
                .get("/customers/{customerId}/accounts");
    }

    public Response getAccount(long accountId) {

        return ApiClient.request()
                .pathParam("accountId", accountId)
                .when()
                .get("/accounts/{accountId}");
    }

    public Response getAccountTransactions(long accountId) {

        return ApiClient.request()
                .pathParam("accountId", accountId)
                .when()
                .get("/accounts/{accountId}/transactions");
    }

    public Response createAccount(
            long customerId,
            int accountType,
            long fromAccountId) {

        return ApiClient.request()
                .queryParam("customerId", customerId)
                .queryParam("newAccountType", accountType)
                .queryParam("fromAccountId", fromAccountId)
                .when()
                .post("/createAccount");
    }

    public Response transferFunds(
            long fromAccountId,
            long toAccountId,
            BigDecimal amount) {

        return ApiClient.request()
                .queryParam("fromAccountId", fromAccountId)
                .queryParam("toAccountId", toAccountId)
                .queryParam("amount", amount.toPlainString())
                .when()
                .post("/transfer");
    }
}