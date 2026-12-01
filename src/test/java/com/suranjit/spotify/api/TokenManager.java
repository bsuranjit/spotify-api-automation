package com.suranjit.spotify.api;

import com.suranjit.spotify.utils.ConfigLoader;
import io.restassured.response.Response;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static com.suranjit.spotify.api.Route.API;
import static com.suranjit.spotify.api.Route.TOKEN;
import static com.suranjit.spotify.api.SpecBuilder.getAccountRequestSpec;
import static com.suranjit.spotify.api.SpecBuilder.getAccountResponseSpec;
import static io.restassured.RestAssured.given;

/**
 * Keeps one shared OAuth2 access token for the whole test run
 * and renews it automatically shortly before it expires.
 */
public final class TokenManager {

    // Renew the token 5 minutes before Spotify says it expires.
    private static final long EXPIRY_BUFFER_SECONDS = 300;

    private static String accessToken;
    private static Instant expiryTime;

    private TokenManager() {
    }

    // synchronized: when tests run in parallel, only one thread can renew the token at a time.
    // The other threads wait, then reuse the fresh token instead of requesting their own.
    public static synchronized String getToken() {
        if (accessToken == null || Instant.now().isAfter(expiryTime)) {
            Response response = renewToken();
            accessToken = response.path("access_token");
            int expiresInSeconds = response.path("expires_in");
            expiryTime = Instant.now().plusSeconds(expiresInSeconds - EXPIRY_BUFFER_SECONDS);
        }
        return accessToken;
    }

    private static Response renewToken() {
        ConfigLoader config = ConfigLoader.getInstance();

        Map<String, String> formParams = new HashMap<>();
        formParams.put("client_id", config.getClientId());
        formParams.put("client_secret", config.getClientSecret());
        formParams.put("refresh_token", config.getRefreshToken());
        formParams.put("grant_type", config.getGrantType());

        Response response = given(getAccountRequestSpec())
                .formParams(formParams)
                .when()
                .post(API + TOKEN)
                .then()
                .spec(getAccountResponseSpec())
                .extract()
                .response();

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Token renewal failed. Status: " + response.statusCode()
                    + ", body: " + response.asString()
                    + ". Check CLIENT_ID, CLIENT_SECRET and REFRESH_TOKEN.");
        }
        return response;
    }
}