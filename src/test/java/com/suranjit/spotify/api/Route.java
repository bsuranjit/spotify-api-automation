
package com.suranjit.spotify.api;

/**
 * All API paths in one place. If Spotify changes a path, we fix it here only.
 */
public final class Route {

    private Route() {
    }

    public static final String BASE_PATH = "/v1";
    public static final String API = "/api";
    public static final String TOKEN = "/token";
    public static final String USERS = "/users";
    public static final String PLAYLISTS = "/playlists";
   // public static final String TRACKS = "/tracks";
    public static final String ME = "/me";
    public static final String FOLLOWERS = "/followers";
    public static final String ITEMS = "/items";
}