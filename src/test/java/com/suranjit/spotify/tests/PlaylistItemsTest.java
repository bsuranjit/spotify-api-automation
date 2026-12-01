package com.suranjit.spotify.tests;

import com.suranjit.spotify.api.StatusCode;
import com.suranjit.spotify.api.applicationapi.PlaylistApi;
import com.suranjit.spotify.pojo.AddItemsRequest;
import com.suranjit.spotify.pojo.Playlist;
import com.suranjit.spotify.pojo.RemoveItemsRequest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static com.suranjit.spotify.utils.TestData.TRACK_URI_1;
import static com.suranjit.spotify.utils.TestData.TRACK_URI_2;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class PlaylistItemsTest extends BaseTest {

    @Test(description = "Should be able to add items to a playlist")
    public void shouldBeAbleToAddItemsToPlaylist() {
        Playlist playlist = createPlaylist();
        List<String> uris = List.of(TRACK_URI_1, TRACK_URI_2);

        Response response = PlaylistApi.addItems(playlist.getId(),
                AddItemsRequest.builder().uris(uris).build());
        assertStatusCode(response, StatusCode.CODE_201);
        assertThat(response.path("snapshot_id"), notNullValue());

        // Read the playlist items back and check they are there, in order.
        Response items = PlaylistApi.getItems(playlist.getId());
        assertStatusCode(items, StatusCode.CODE_200);
        assertThat(items.path("total"), equalTo(2));
        assertThat(items.path("items.item.uri"), equalTo(uris));
    }

    @Test(description = "Should be able to remove an item from a playlist")
    public void shouldBeAbleToRemoveItemFromPlaylist() {
        Playlist playlist = createPlaylist();
        PlaylistApi.addItems(playlist.getId(),
                AddItemsRequest.builder().uris(List.of(TRACK_URI_1, TRACK_URI_2)).build());

        Response response = PlaylistApi.removeItems(playlist.getId(), RemoveItemsRequest.of(TRACK_URI_1));
        assertStatusCode(response, StatusCode.CODE_200);

        Response items = PlaylistApi.getItems(playlist.getId());
        assertThat(items.path("total"), equalTo(1));
        assertThat(items.path("items.item.uri"), equalTo(List.of(TRACK_URI_2)));
    }

    @Test(description = "Should not be able to add an invalid item to a playlist")
    public void shouldNotBeAbleToAddInvalidItem() {
        Playlist playlist = createPlaylist();

        Response response = PlaylistApi.addItems(playlist.getId(),
                AddItemsRequest.builder().uris(List.of("spotify:track:invalid")).build());
        assertStatusCode(response, StatusCode.CODE_400);
    }

    @Test(description = "Should be able to add an item at a specific position")
    public void shouldBeAbleToAddItemAtSpecificPosition() {
        Playlist playlist = createPlaylist();

        // Start with one track in the playlist.
        Response first = PlaylistApi.addItems(playlist.getId(),
                AddItemsRequest.builder().uris(List.of(TRACK_URI_1)).build());
        assertStatusCode(first, StatusCode.CODE_201);

        // Insert a second track at the top (position 0).
        Response response = PlaylistApi.addItems(playlist.getId(),
                AddItemsRequest.builder().uris(List.of(TRACK_URI_2)).position(0).build());
        assertStatusCode(response, StatusCode.CODE_201);

        // The new track should now be first, and the original track second.
        Response items = PlaylistApi.getItems(playlist.getId());
        assertThat(items.path("items.item.uri"), equalTo(List.of(TRACK_URI_2, TRACK_URI_1)));
    }
}