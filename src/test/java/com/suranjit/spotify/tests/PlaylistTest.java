
package com.suranjit.spotify.tests;

import com.suranjit.spotify.api.StatusCode;
import com.suranjit.spotify.api.applicationapi.PlaylistApi;
import com.suranjit.spotify.pojo.Playlist;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static com.suranjit.spotify.utils.FakerUtils.generateDescription;
import static com.suranjit.spotify.utils.FakerUtils.generateName;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class PlaylistTest {

    @Test(description = "Should be able to create a playlist")
    public void shouldBeAbleToCreatePlaylist() {
        Playlist request = Playlist.builder()
                .name(generateName())
                .description(generateDescription())
                .isPublic(false)
                .build();

        Response response = PlaylistApi.post(request);
        assertThat(response.statusCode(), equalTo(StatusCode.CODE_201.getCode()));

        Playlist created = response.as(Playlist.class);
        try {
            assertThat(created.getName(), equalTo(request.getName()));
            assertThat(created.getDescription(), equalTo(request.getDescription()));
            assertThat(created.getIsPublic(), equalTo(request.getIsPublic()));
        } finally {
            PlaylistApi.unfollow(created.getId());   // cleanup runs even if an assertion fails
        }
    }
}