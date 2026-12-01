package com.suranjit.spotify.api;

/**
 * Expected HTTP status codes and the error messages Spotify returns with them.
 */
public enum StatusCode {

    CODE_200(200, ""),
    CODE_201(201, ""),
    CODE_400(400, "Missing required field: name"),
   // CODE_401(401, "Missing/invalid/expired access token");
    CODE_401(401, "Missing/invalid/expired access token"),
    CODE_404(404, "Resource not found");

    private final int code;
    private final String message;

    StatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}