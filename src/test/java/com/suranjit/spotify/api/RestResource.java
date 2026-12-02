package com.suranjit.spotify.api;

import io.restassured.response.Response;

import java.util.Set;
import java.util.function.Supplier;

import static com.suranjit.spotify.api.SpecBuilder.getRequestSpec;
import static com.suranjit.spotify.api.SpecBuilder.getResponseSpec;
import static io.restassured.RestAssured.given;

/**
 * Generic HTTP methods. Every API call in the framework goes through this class.
 * Rate limiting (429) and temporary gateway errors (502, 503, 504) are retried automatically.
 * All other client errors (400, 401, 403, 404) are returned immediately, because they are real test results.
 */
public final class RestResource {

    private static final int MAX_RETRIES = 2;
    private static final long BASE_WAIT_MILLIS = 1000;
    private static final long MAX_RETRY_AFTER_SECONDS = 30;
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

    // Sends the request; if the answer is retryable, waits and tries again (up to MAX_RETRIES times).
    private static Response sendWithRetry(Supplier<Response> request) {
        Response response = request.get();
        for (int attempt = 1; attempt <= MAX_RETRIES && RETRYABLE_CODES.contains(response.statusCode()); attempt++) {
            long waitMillis = waitTimeMillis(response, attempt);
            if (waitMillis < 0) {
                System.out.println("Got " + response.statusCode() + " with Retry-After above "
                        + MAX_RETRY_AFTER_SECONDS + "s - not retrying");
                break;
            }
            System.out.println("Got " + response.statusCode() + " - retrying in " + waitMillis
                    + " ms (" + attempt + "/" + MAX_RETRIES + ")");
            sleep(waitMillis);
            response = request.get();
        }
        return response;
    }

    // Uses the server's Retry-After header (in seconds) when present; otherwise backs off 1s, then 2s.
    // Returns -1 when the server asks us to wait longer than MAX_RETRY_AFTER_SECONDS.
    private static long waitTimeMillis(Response response, int attempt) {
        String retryAfter = response.getHeader("Retry-After");
        if (retryAfter != null) {
            try {
                long seconds = Long.parseLong(retryAfter.trim());
                return seconds > MAX_RETRY_AFTER_SECONDS ? -1 : seconds * 1000;
            } catch (NumberFormatException ignored) {
                // Retry-After can also be an HTTP date; fall back to the normal backoff.
            }
        }
        return BASE_WAIT_MILLIS * attempt;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // keep the interrupt signal for the caller
        }
    }
}