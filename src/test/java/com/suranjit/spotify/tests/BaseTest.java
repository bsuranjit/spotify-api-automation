package com.suranjit.spotify.tests;

import com.suranjit.spotify.api.StatusCode;
import com.suranjit.spotify.api.applicationapi.PlaylistApi;
import com.suranjit.spotify.pojo.Playlist;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.suranjit.spotify.utils.FakerUtils.generateDescription;
import static com.suranjit.spotify.utils.FakerUtils.generateName;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Shared setup, cleanup and helpers for all test classes.
 */
public class BaseTest {

    // Each thread gets its own list, so parallel tests never clean up each other's playlists.
    private static final ThreadLocal<List<String>> CREATED_PLAYLISTS =
            ThreadLocal.withInitial(ArrayList::new);

    @BeforeMethod
    public void logStart(Method method) {
        System.out.println("STARTING TEST: " + method.getName()
                + " | THREAD: " + Thread.currentThread().threadId());
    }

    // alwaysRun = true: cleanup runs even when the test fails.
    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        for (String playlistId : CREATED_PLAYLISTS.get()) {
            PlaylistApi.unfollow(playlistId);
        }
        CREATED_PLAYLISTS.remove();   // prevents memory leaks when threads are reused
    }

    protected void trackForCleanup(String playlistId) {
        if (playlistId != null) {
            CREATED_PLAYLISTS.get().add(playlistId);
        }
    }

    // ---------- shared helpers ----------

    protected Playlist buildPlaylist(String name, String description, boolean isPublic) {
        return Playlist.builder()
                .name(name)
                .description(description)
                .isPublic(isPublic)
                .build();
    }

    @Step("Create a test playlist")
    protected Playlist createPlaylist() {
        Playlist request = buildPlaylist(generateName(), generateDescription(), false);
        Response response = PlaylistApi.post(request);
        assertStatusCode(response, StatusCode.CODE_201);

        Playlist created = response.as(Playlist.class);
        trackForCleanup(created.getId());
        return created;
    }

    @Step("Verify status code is {expected}")
    protected void assertStatusCode(Response response, StatusCode expected) {
        assertThat(response.statusCode(), equalTo(expected.getCode()));
    }
}