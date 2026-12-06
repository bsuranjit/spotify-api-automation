package com.suranjit.spotify.mock;

import com.suranjit.spotify.api.applicationapi.PlaylistApi;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class PlaylistMockTest extends MockBaseTest {

    private static final String PLAYLIST_ID = "mock-playlist-1";
    private static final String PLAYLIST_PATH = "/v1/playlists/" + PLAYLIST_ID;

    @Test(description = "Mock: the framework calls WireMock with the mock token and reads the stubbed playlist")
    public void getPlaylistFromMockServer() {
        wireMock.stubFor(get(urlPathEqualTo(PLAYLIST_PATH))
                .willReturn(okJson("""
                        {"id": "%s", "name": "Mock Playlist", "description": "Served by WireMock", "public": false}
                        """.formatted(PLAYLIST_ID))));

        Response response = PlaylistApi.get(PLAYLIST_ID);

        assertThat(response.statusCode(), is(200));
        assertThat(response.path("name"), is("Mock Playlist"));

        // Proves the request really reached WireMock, with the token from the fake token endpoint
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PLAYLIST_PATH))
                .withHeader("Authorization", equalTo("Bearer " + MOCK_TOKEN)));
    }
}