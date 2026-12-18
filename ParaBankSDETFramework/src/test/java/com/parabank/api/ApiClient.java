package com.parabank.api;

import com.parabank.config.ConfigReader;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.JsonConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import io.restassured.specification.RequestSpecification;

public final class ApiClient {

    private ApiClient() {
    }

    public static RequestSpecification getRequestSpecification() {

        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.getApiBaseUrl())
                .setAccept(ContentType.JSON)
                .setConfig(
                    RestAssuredConfig.config()
                        .jsonConfig(
                            JsonConfig.jsonConfig()
                                .numberReturnType(
                                    NumberReturnType.BIG_DECIMAL)))
                .build();
    }

    public static RequestSpecification request() {

        return RestAssured.given()
                .spec(getRequestSpecification());
    }
}