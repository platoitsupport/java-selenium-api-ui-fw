package com.platoit.qa.api;

import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthApi extends BaseApiClient {

    private static final String AUTH_ENDPOINT = "/api/auth/login";
    private static volatile String cachedToken;

    public Response login(String username, String password) {
        return given()
                .spec(baseRequestSpec())
                .body(Map.of("username", username, "password", password))
                .when()
                .post(AUTH_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    public String createToken(String username, String password) {
        Response response = login(username, password);
        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Admin login failed with status " + response.statusCode() + ": " + response.asString()
            );
        }
        String token = response.cookie("token");
        if (token == null || token.isBlank()) {
            token = response.jsonPath().getString("token");
        }
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Auth token missing in response: " + response.asString());
        }
        return token;
    }

    public String createDefaultAdminToken() {
        if (cachedToken == null || cachedToken.isBlank()) {
            synchronized (AuthApi.class) {
                if (cachedToken == null || cachedToken.isBlank()) {
                    String username = System.getProperty("admin.username", "admin");
                    String password = System.getProperty("admin.password", "password");
                    cachedToken = createToken(username, password);
                }
            }
        }
        return cachedToken;
    }

    public static void clearCachedToken() {
        cachedToken = null;
    }
}