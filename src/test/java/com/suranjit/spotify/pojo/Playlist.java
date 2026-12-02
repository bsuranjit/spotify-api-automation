package com.suranjit.spotify.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)      // don't send null fields in requests
@JsonIgnoreProperties(ignoreUnknown = true)     // ignore response fields we don't model
@ToString
public class Playlist {

    private String id;
    private String name;
    private String description;

    @JsonProperty("public")                     // "public" is a Java keyword, so the field has another name
    private Boolean isPublic;

    private Boolean collaborative;
    private Owner owner;
    private Tracks tracks;
    private String href;
    private String uri;

    @JsonProperty("snapshot_id")
    private String snapshotId;
}