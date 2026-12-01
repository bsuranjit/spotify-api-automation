package com.suranjit.spotify.api;

import io.restassured.response.Response;

import java.util.Set;
import java.util.function.Supplier;

import static com.suranjit.spotify.api.SpecBuilder.getRequestSpec;
import static com.suranjit.spotify.api.SpecBuilder.getResponseSpec;
import static io.restassured.RestAssured.given;

/**
 * Generic HTTP methods. Every API call in the framework goes through this class.
 * Temporary server errors (5xx gateway errors and 429) are retried automatically.
 */
public final class RestResource {

    private static final int MAX_RETRIES = 2;
    private static final long BASE_WAIT_MILLIS = 1000;
    private static final Set<Integer> RETRYABLE_CODES = Set.of(429, 502, 503, 504);

    private RestResource() {
    }

    public static Response post(String path, String token, Object body) {
        return sendWithRetry(() -> given(getRequestSpec())
                .auth().oauth2(token)
                .body(body)
                .when()
                .post(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response());
    }

    // For negative tests: sends the request without any Authorization header.
    public static Response postWithoutToken(String path, Object body) {
        return sendWithRetry(() -> given(getRequestSpec())
                .body(body)
                .when()
                .post(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response());
    }

    public static Response get(String path, String token) {
        return sendWithRetry(() -> given(getRequestSpec())
                .auth().oauth2(token)
                .when()
                .get(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response());
    }

    public static Response put(String path, String token, Object body) {
        return sendWithRetry(() -> given(getRequestSpec())
                .auth().oauth2(token)
                .body(body)
                .when()
                .put(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response());
    }

    public static Response delete(String path, String token) {
        return sendWithRetry(() -> given(getRequestSpec())
                .auth().oauth2(token)
                .when()
                .delete(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response());
    }

    // Some Spotify DELETE endpoints (like removing items) need a JSON body.
    public static Response delete(String path, String token, Object body) {
        return sendWithRetry(() -> given(getRequestSpec())
                .auth().oauth2(token)
                .body(body)
                .when()
                .delete(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response());
    }

    // Sends the request; if the answer is a temporary server error, waits and tries again.
    private static Response sendWithRetry(Supplier<Response> request) {
        Response response = request.get();
        for (int attempt = 1; attempt <= MAX_RETRIES && RETRYABLE_CODES.contains(response.statusCode()); attempt++) {
            System.out.println("Got " + response.statusCode() + " - retrying (" + attempt + "/" + MAX_RETRIES + ")");
            sleep(BASE_WAIT_MILLIS * attempt);   // 1s, then 2s
            response = request.get();
        }
        return response;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // keep the interrupt signal for the caller
        }
    }
}