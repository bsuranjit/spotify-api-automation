package com.suranjit.spotify.mock;

import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.suranjit.spotify.api.applicationapi.PlaylistApi;
import com.suranjit.spotify.pojo.Playlist;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

public class RetryMockTest extends MockBaseTest {

    private static final String CREATE_PATH = "/v1/users/mock-user/playlists";
    private static final String SCENARIO = "Two 502s then success";
    private static final String PLAYLIST_PATH = "/v1/playlists/mock-playlist-1";

    @Test(description = "Mock: POST is retried after two 502 responses and succeeds on the third attempt")
    public void createPlaylistRetriesAfterTwo502s() {
        // Attempt 1 -> 502
        wireMock.stubFor(post(urlPathEqualTo(CREATE_PATH))
                .inScenario(SCENARIO)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(502))
                .willSetStateTo("second attempt"));

        // Attempt 2 -> 502
        wireMock.stubFor(post(urlPathEqualTo(CREATE_PATH))
                .inScenario(SCENARIO)
                .whenScenarioStateIs("second attempt")
                .willReturn(aResponse().withStatus(502))
                .willSetStateTo("third attempt"));

        // Attempt 3 -> 201 Created
        wireMock.stubFor(post(urlPathEqualTo(CREATE_PATH))
                .inScenario(SCENARIO)
                .whenScenarioStateIs("third attempt")
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": "mock-created-1", "name": "Retry Playlist", "public": false}
                                """)));

        Playlist request = Playlist.builder()
                .name("Retry Playlist")
                .description("Created after two gateway errors")
                .isPublic(false)
                .build();

        Response response = PlaylistApi.post(request);

        assertThat(response.statusCode(), is(201));
        assertThat(response.path("id"), is("mock-created-1"));

        // The key check: exactly 3 POST requests reached the server (1 original + 2 retries)
        wireMock.verify(3, postRequestedFor(urlPathEqualTo(CREATE_PATH)));
    }

    @Test(description = "Mock: 429 with Retry-After: 1 waits about 1 second, then retries and succeeds")
    public void rateLimitWaitsForRetryAfterThenSucceeds() {
        wireMock.stubFor(get(urlPathEqualTo(PLAYLIST_PATH))
                .inScenario("Rate limited once")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(429).withHeader("Retry-After", "1"))
                .willSetStateTo("rate limit passed"));

        wireMock.stubFor(get(urlPathEqualTo(PLAYLIST_PATH))
                .inScenario("Rate limited once")
                .whenScenarioStateIs("rate limit passed")
                .willReturn(okJson("""
                        {"id": "mock-playlist-1", "name": "Mock Playlist", "public": false}
                        """)));

        long start = System.currentTimeMillis();
        Response response = PlaylistApi.get("mock-playlist-1");
        long elapsedMillis = System.currentTimeMillis() - start;

        assertThat(response.statusCode(), is(200));
        assertThat("Should wait at least the 1 second Spotify asked for", elapsedMillis, greaterThanOrEqualTo(1000L));
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(PLAYLIST_PATH)));
    }

    @Test(description = "Mock: 429 asking for more than 30 seconds is not retried (fail fast)")
    public void rateLimitWithLongRetryAfterFailsFast() {
        wireMock.stubFor(get(urlPathEqualTo(PLAYLIST_PATH))
                .willReturn(aResponse().withStatus(429).withHeader("Retry-After", "120")));

        Response response = PlaylistApi.get("mock-playlist-1");

        assertThat(response.statusCode(), is(429));
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PLAYLIST_PATH)));
    }

    @Test(description = "Mock: 404 is a client error and is never retried")
    public void notFoundIsNotRetried() {
        wireMock.stubFor(get(urlPathEqualTo(PLAYLIST_PATH))
                .willReturn(aResponse().withStatus(404)));

        Response response = PlaylistApi.get("mock-playlist-1");

        assertThat(response.statusCode(), is(404));
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PLAYLIST_PATH)));
    }
}