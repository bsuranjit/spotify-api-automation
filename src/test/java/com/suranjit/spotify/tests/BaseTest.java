package com.suranjit.spotify.tests;

import com.suranjit.spotify.api.applicationapi.PlaylistApi;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared setup and cleanup for all test classes.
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

    // Tests call this for every playlist they create.
    protected void trackForCleanup(String playlistId) {
        if (playlistId != null) {
            CREATED_PLAYLISTS.get().add(playlistId);
        }
    }

    // alwaysRun = true: cleanup runs even when the test fails.
    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        for (String playlistId : CREATED_PLAYLISTS.get()) {
            PlaylistApi.unfollow(playlistId);
        }
        CREATED_PLAYLISTS.remove();   // prevents memory leaks when threads are reused
    }
}