package com.suranjit.spotify.api;

import com.suranjit.spotify.utils.ConfigLoader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static com.suranjit.spotify.api.Route.BASE_PATH;

/**
 * Reusable request and response specifications, built with REST Assured's builders.
 */
public final class SpecBuilder {

    // Hides the Authorization header in every log, however it was added to the request.
    private static final RestAssuredConfig LOG_SAFE_CONFIG = RestAssuredConfig.config()
            .logConfig(LogConfig.logConfig().blacklistHeader("Authorization"));

    private SpecBuilder() {
    }

    // For all Spotify Web API calls (playlists, items, users).
    public static RequestSpecification getRequestSpec() {
        return new RequestSpecBuilder()
                .setConfig(LOG_SAFE_CONFIG)
                .setBaseUri(ConfigLoader.getInstance().getBaseUri())
                .setBasePath(BASE_PATH)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())   // attaches request + response to the Allure report
                .log(LogDetail.ALL)
                .build();
    }

    public static ResponseSpecification getResponseSpec() {
        return new ResponseSpecBuilder()
                .log(LogDetail.ALL)
                .build();
    }

    // For the token endpoint only. The request contains the client secret and refresh token,
    // and the response contains the access token, so we log only the method, URI and status.
    public static RequestSpecification getAccountRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigLoader.getInstance().getAccountBaseUri())
                .setContentType(ContentType.URLENC)
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
    }

    public static ResponseSpecification getAccountResponseSpec() {
        return new ResponseSpecBuilder()
                .log(LogDetail.STATUS)
                .build();
    }
}