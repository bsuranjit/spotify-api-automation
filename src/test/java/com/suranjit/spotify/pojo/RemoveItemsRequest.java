package com.suranjit.spotify.pojo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;

// Body for DELETE /playlists/{id}/items: { "items": [ { "uri": "..." }, ... ] }
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RemoveItemsRequest {

    private List<ItemUri> items;

    // Convenience factory: RemoveItemsRequest.of("spotify:track:a", "spotify:track:b")
    public static RemoveItemsRequest of(String... uris) {
        return new RemoveItemsRequest(Arrays.stream(uris).map(ItemUri::new).toList());
    }
}