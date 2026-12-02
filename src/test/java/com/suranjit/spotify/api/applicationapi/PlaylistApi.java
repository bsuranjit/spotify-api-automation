package com.suranjit.spotify.api.applicationapi;

import static com.suranjit.spotify.api.Route.ITEMS;
import com.suranjit.spotify.api.RestResource;
import com.suranjit.spotify.pojo.AddItemsRequest;
import com.suranjit.spotify.pojo.Playlist;
import com.suranjit.spotify.pojo.RemoveItemsRequest;
import com.suranjit.spotify.utils.ConfigLoader;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static com.suranjit.spotify.api.Route.FOLLOWERS;
import static com.suranjit.spotify.api.Route.PLAYLISTS;
import static com.suranjit.spotify.api.Route.USERS;
import static com.suranjit.spotify.api.TokenManager.getToken;
import static com.suranjit.spotify.api.Route.ME;

/**
 * Business-level playlist operations. Tests call these methods and never deal with HTTP details.
 */
public final class PlaylistApi {

    private PlaylistApi() {
    }
    @Step("Create playlist")
    public static Response post(Playlist playlist) {
        return RestResource.post(playlistsPath(), getToken(), playlist);
    }

    // Used only by negative tests with fake tokens, so it is safe for Allure to show the token.
    @Step("Create playlist with a given token")
    public static Response post(String token, Playlist playlist) {
        return RestResource.post(playlistsPath(), token, playlist);
    }

    private static String playlistsPath() {
        return USERS + "/" + ConfigLoader.getInstance().getUserId() + PLAYLISTS;
    }

    @Step("Get playlist {playlistId}")
    public static Response get(String playlistId) {
        return RestResource.get(PLAYLISTS + "/" + playlistId, getToken());
    }

    @Step("Update playlist {playlistId}")
    public static Response update(String playlistId, Playlist playlist) {
        return RestResource.put(PLAYLISTS + "/" + playlistId, getToken(), playlist);
    }

    // Overload used by negative tests to send an invalid token.
    @Step("Update playlist {playlistId} with a given token")
    public static Response update(String token, String playlistId, Playlist playlist) {
        return RestResource.put(PLAYLISTS + "/" + playlistId, token, playlist);
    }

    // Spotify has no "delete playlist" endpoint. Unfollowing your own playlist removes it from your library.
    @Step("Remove playlist {playlistId} from the library")
    public static Response unfollow(String playlistId) {
        return RestResource.delete(PLAYLISTS + "/" + playlistId + FOLLOWERS, getToken());
    }
    @Step("Add items to playlist {playlistId}")
    public static Response addItems(String playlistId, AddItemsRequest request) {
        return RestResource.post(PLAYLISTS + "/" + playlistId + ITEMS, getToken(), request);
    }

    @Step("Get items of playlist {playlistId}")
    public static Response getItems(String playlistId) {
        return RestResource.get(PLAYLISTS + "/" + playlistId + ITEMS, getToken());
    }

    @Step("Remove items from playlist {playlistId}")
    public static Response removeItems(String playlistId, RemoveItemsRequest request) {
        return RestResource.delete(PLAYLISTS + "/" + playlistId + ITEMS, getToken(), request);
    }

    @Step("Create playlist without a token")
    public static Response postWithoutToken(Playlist playlist) {
        return RestResource.postWithoutToken(USERS + "/" + ConfigLoader.getInstance().getUserId() + PLAYLISTS, playlist);
    }

    @Step("Get the current user's playlists")
    public static Response getMyPlaylists() {
        // limit=50: the maximum page size, so a new playlist is easy to find
        return RestResource.get(ME + PLAYLISTS + "?limit=50", getToken());
    }
}