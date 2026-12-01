package com.suranjit.spotify.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Spotify wraps errors like this: { "error": { "status": 401, "message": "..." } }
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Error {

    private InnerError error;
}