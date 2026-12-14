package com.streamix.tv.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TmdbGenreResponse {
    @SerializedName("genres")
    private List<TmdbGenreDto> genres;

    public List<TmdbGenreDto> getGenres() { return genres; }
}
