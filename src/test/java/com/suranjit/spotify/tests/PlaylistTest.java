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
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.containsString;
import org.testng.annotations.DataProvider;

import java.util.List;

import static org.hamcrest.Matchers.hasItem;

public class PlaylistTest extends BaseTest {
    private static final int MAX_LIST_ATTEMPTS = 5;
    private static final long LIST_WAIT_MILLIS = 1000;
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

    @Test(description = "GET playlist response should match the JSON schema contract")
    public void getPlaylistShouldMatchJsonSchema() {
        Playlist created = createPlaylist();

        PlaylistApi.get(created.getId())
                .then()
                .assertThat()
                .statusCode(StatusCode.CODE_200.getCode())
                .body(matchesJsonSchemaInClasspath("schemas/playlist-schema.json"));
    }

    @Test(description = "GET playlist should respond within 2 seconds")
    public void getPlaylistShouldRespondWithinTwoSeconds() {
        Playlist created = createPlaylist();

        PlaylistApi.get(created.getId())
                .then()
                .assertThat()
                .statusCode(StatusCode.CODE_200.getCode())
                .time(lessThan(2000L));   // milliseconds
    }

    @Test(description = "Should not be able to get a playlist that does not exist")
    public void shouldNotBeAbleToGetNonExistentPlaylist() {
        // Correct format (22 characters) but no playlist has this ID.
        Response response = PlaylistApi.get("0000000000000000000000");
        assertStatusCode(response, StatusCode.CODE_404);
        assertError(response.as(Error.class), StatusCode.CODE_404);
    }

    @Test(description = "Should not be able to create a playlist without a token")
    public void shouldNotBeAbleToCreatePlaylistWithoutToken() {
        Playlist request = buildPlaylist(generateName(), generateDescription(), false);

        Response response = PlaylistApi.postWithoutToken(request);
        assertStatusCode(response, StatusCode.CODE_401);
        assertError(response.as(Error.class), StatusCode.CODE_401);
        assertThat(response.header("www-authenticate"), containsString("missing_token"));
    }

    @DataProvider(name = "invalidTokens")
    public Object[][] invalidTokens() {
        return new Object[][] {
                {"invalid_token_12345"},
                {"BQDexpiredLookingToken000000000000000000000000000000000000000"},
                {"12345"}
        };
    }

    @Test(dataProvider = "invalidTokens",
            description = "Should not be able to update a playlist with an invalid token")
    public void shouldNotBeAbleToUpdatePlaylistWithInvalidToken(String token) {
        Playlist created = createPlaylist();
        Playlist update = buildPlaylist(generateName(), generateDescription(), false);

        Response response = PlaylistApi.update(token, created.getId(), update);
        assertStatusCode(response, StatusCode.CODE_401);
        assertError(response.as(Error.class), StatusCode.CODE_401);
    }

    @Test(description = "A newly created playlist should appear in the user's playlists")
    public void newPlaylistShouldAppearInMyPlaylists() {
        Playlist created = createPlaylist();

        List<String> playlistIds = waitForPlaylistInMyPlaylists(created.getId());
        assertThat(playlistIds, hasItem(created.getId()));
    }

    // KNOWN ISSUE: Spotify's POST returns a new private playlist as private,
    // but a later GET returns the same playlist as public.
    // This test is excluded from the normal suite (group "known-issue") and is expected to FAIL
    // until Spotify fixes it. Run it on its own to check whether the behavior has changed.
    @Test(groups = "known-issue",
            description = "Known issue: GET should return the same visibility as the create response")
    public void getShouldReturnSameVisibilityAsCreate() {
        Playlist created = createPlaylist();   // created as private (isPublic = false)

        Playlist fetched = PlaylistApi.get(created.getId()).as(Playlist.class);
        assertVisibility(fetched, created);
    }

    // ---------- helpers ----------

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
    // Spotify's "my playlists" list can lag behind a newly created playlist,
// so check a few times instead of only once
    private List<String> waitForPlaylistInMyPlaylists(String playlistId) {
        List<String> playlistIds = List.of();
        for (int attempt = 1; attempt <= MAX_LIST_ATTEMPTS; attempt++) {
            Response response = PlaylistApi.getMyPlaylists();
            assertStatusCode(response, StatusCode.CODE_200);

            List<String> ids = response.path("items.id");
            playlistIds = (ids == null) ? List.of() : ids;
            if (playlistIds.contains(playlistId)) {
                return playlistIds;
            }
            if (attempt < MAX_LIST_ATTEMPTS) {
                pause(LIST_WAIT_MILLIS);
            }
        }
        return playlistIds;
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the playlist list", e);
        }
    }

}