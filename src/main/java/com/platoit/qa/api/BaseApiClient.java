package com.platoit.qa.api;

import com.platoit.qa.config.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public abstract class BaseApiClient {

    protected RequestSpecification baseRequestSpec() {
        RestAssured.baseURI = ConfigManager.getApiBaseUrl();
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getApiBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }

    protected RequestSpecification authenticatedRequestSpec(String token) {
        RequestSpecification spec = baseRequestSpec();
        if (token != null && !token.isBlank()) {
            spec.cookie("token", token);
        }
        return spec;
    }
}