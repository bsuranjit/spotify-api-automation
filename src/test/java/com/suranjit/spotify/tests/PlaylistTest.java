package com.suranjit.spotify.tests;

import com.suranjit.spotify.api.StatusCode;
import com.suranjit.spotify.api.applicationapi.PlaylistApi;
import com.suranjit.spotify.pojo.Error;
import com.suranjit.spotify.pojo.Playlist;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static com.suranjit.spotify.utils.FakerUtils.generateDescription;
import static com.suranjit.spotify.utils.FakerUtils.generateName;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class PlaylistTest extends BaseTest {

    @Test(description = "Should be able to create a playlist")
    public void shouldBeAbleToCreatePlaylist() {
        Playlist request = buildPlaylist(generateName(), generateDescription(), false);

        Response response = PlaylistApi.post(request);
        assertStatusCode(response, StatusCode.CODE_201);

        Playlist created = response.as(Playlist.class);
        trackForCleanup(created.getId());
        assertPlaylistEqual(created, request);
        assertVisibility(created, request);
    }

    @Test(description = "Should be able to get a playlist")
    public void shouldBeAbleToGetPlaylist() {
        Playlist created = createPlaylist();

        Response response = PlaylistApi.get(created.getId());
        assertStatusCode(response, StatusCode.CODE_200);
        assertPlaylistEqual(response.as(Playlist.class), created);
    }

    @Test(description = "Should be able to update a playlist")
    public void shouldBeAbleToUpdatePlaylist() {
        Playlist created = createPlaylist();
        Playlist update = buildPlaylist(generateName(), generateDescription(), false);

        Response response = PlaylistApi.update(created.getId(), update);
        assertStatusCode(response, StatusCode.CODE_200);

        // Read it back to prove the change really happened.
        Playlist fetched = PlaylistApi.get(created.getId()).as(Playlist.class);
        assertPlaylistEqual(fetched, update);
    }

    @Test(description = "Should not be able to create a playlist without a name")
    public void shouldNotBeAbleToCreatePlaylistWithoutName() {
        Playlist request = buildPlaylist("", generateDescription(), false);

        Response response = PlaylistApi.post(request);
        assertStatusCode(response, StatusCode.CODE_400);
        assertError(response.as(Error.class), StatusCode.CODE_400);
    }

    @Test(description = "Should not be able to create a playlist with an invalid token")
    public void shouldNotBeAbleToCreatePlaylistWithInvalidToken() {
        Playlist request = buildPlaylist(generateName(), generateDescription(), false);

        Response response = PlaylistApi.post("invalid_token_12345", request);
        assertStatusCode(response, StatusCode.CODE_401);
        assertError(response.as(Error.class), StatusCode.CODE_401);
    }

    // ---------- helpers ----------

    private Playlist buildPlaylist(String name, String description, boolean isPublic) {
        return Playlist.builder()
                .name(name)
                .description(description)
                .isPublic(isPublic)
                .build();
    }

    @Step("Create a test playlist")
    private Playlist createPlaylist() {
        Playlist request = buildPlaylist(generateName(), generateDescription(), false);
        Response response = PlaylistApi.post(request);
        assertStatusCode(response, StatusCode.CODE_201);

        Playlist created = response.as(Playlist.class);
        trackForCleanup(created.getId());
        return created;
    }

    @Step("Verify status code is {expected}")
    private void assertStatusCode(Response response, StatusCode expected) {
        assertThat(response.statusCode(), equalTo(expected.getCode()));
    }

    @Step("Verify playlist name and description")
    private void assertPlaylistEqual(Playlist actual, Playlist expected) {
        assertThat(actual.getName(), equalTo(expected.getName()));
        assertThat(actual.getDescription(), equalTo(expected.getDescription()));
    }

    // Spotify's GET endpoint returns "public": true even for playlists created as private,
    // so visibility is only verified on the create (POST) response, where it is reliable.
    @Step("Verify playlist visibility")
    private void assertVisibility(Playlist actual, Playlist expected) {
        assertThat(actual.getIsPublic(), equalTo(expected.getIsPublic()));
    }

    @Step("Verify error response")
    private void assertError(Error error, StatusCode expected) {
        assertThat(error.getError().getStatus(), equalTo(expected.getCode()));
        assertThat(error.getError().getMessage(), equalTo(expected.getMessage()));
    }

}