package com.suranjit.spotify.api.applicationapi;

import com.suranjit.spotify.api.RestResource;
import com.suranjit.spotify.pojo.Playlist;
import com.suranjit.spotify.utils.ConfigLoader;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static com.suranjit.spotify.api.Route.FOLLOWERS;
import static com.suranjit.spotify.api.Route.PLAYLISTS;
import static com.suranjit.spotify.api.Route.USERS;
import static com.suranjit.spotify.api.TokenManager.getToken;

/**
 * Business-level playlist operations. Tests call these methods and never deal with HTTP details.
 */
public final class PlaylistApi {

    private PlaylistApi() {
    }

    @Step("Create playlist")
    public static Response post(Playlist playlist) {
        return post(getToken(), playlist);
    }

    // Overload used by negative tests to send an invalid token.
    @Step("Create playlist with a given token")
    public static Response post(String token, Playlist playlist) {
        return RestResource.post(USERS + "/" + ConfigLoader.getInstance().getUserId() + PLAYLISTS, token, playlist);
    }

    @Step("Get playlist {playlistId}")
    public static Response get(String playlistId) {
        return RestResource.get(PLAYLISTS + "/" + playlistId, getToken());
    }

    @Step("Update playlist {playlistId}")
    public static Response update(String playlistId, Playlist playlist) {
        return RestResource.put(PLAYLISTS + "/" + playlistId, getToken(), playlist);
    }

    // Spotify has no "delete playlist" endpoint. Unfollowing your own playlist removes it from your library.
    @Step("Remove playlist {playlistId} from the library")
    public static Response unfollow(String playlistId) {
        return RestResource.delete(PLAYLISTS + "/" + playlistId + FOLLOWERS, getToken());
    }
}