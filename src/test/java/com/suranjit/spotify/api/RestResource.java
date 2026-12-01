package com.suranjit.spotify.api;

import io.restassured.response.Response;

import static com.suranjit.spotify.api.SpecBuilder.getRequestSpec;
import static com.suranjit.spotify.api.SpecBuilder.getResponseSpec;
import static io.restassured.RestAssured.given;

/**
 * Generic HTTP methods. Every API call in the framework goes through this class.
 */
public final class RestResource {

    private RestResource() {
    }

    public static Response post(String path, String token, Object body) {
        return given(getRequestSpec())
                .auth().oauth2(token)
                .body(body)
                .when()
                .post(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response();
    }

    // For negative tests: sends the request without any Authorization header.
    public static Response postWithoutToken(String path, Object body) {
        return given(getRequestSpec())
                .body(body)
                .when()
                .post(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response();
    }

    public static Response get(String path, String token) {
        return given(getRequestSpec())
                .auth().oauth2(token)
                .when()
                .get(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response();
    }

    public static Response put(String path, String token, Object body) {
        return given(getRequestSpec())
                .auth().oauth2(token)
                .body(body)
                .when()
                .put(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response();
    }

    public static Response delete(String path, String token) {
        return given(getRequestSpec())
                .auth().oauth2(token)
                .when()
                .delete(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response();
    }

    // Some Spotify DELETE endpoints (like removing tracks) need a JSON body.
    public static Response delete(String path, String token, Object body) {
        return given(getRequestSpec())
                .auth().oauth2(token)
                .body(body)
                .when()
                .delete(path)
                .then()
                .spec(getResponseSpec())
                .extract()
                .response();
    }
}