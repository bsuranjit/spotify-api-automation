package com.suranjit.spotify.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

// Body for POST /playlists/{id}/items: { "uris": [...], "position": 0 }
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddItemsRequest {

    private List<String> uris;
    private Integer position;   // optional: where to insert; null = append at the end
}