package com.streamix.tv.network.dto;

import com.google.gson.annotations.SerializedName;

public class TmdbCastDto {
    @SerializedName("name")
    private String name;

    @SerializedName("character")
    private String character;

    @SerializedName("profile_path")
    private String profilePath;

    public String getName() { return name; }
    public String getCharacter() { return character; }
    public String getProfilePath() { return profilePath != null ? "https://image.tmdb.org/t/p/w185" + profilePath : ""; }
}
