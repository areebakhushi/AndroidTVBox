package com.streamix.tv.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TmdbMovieDto {
    @SerializedName("id")
    private long id;

    @SerializedName("title")
    private String title;

    @SerializedName("overview")
    private String overview;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("genre_ids")
    private List<Integer> genreIds;

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getOverview() { return overview; }
    public String getPosterPath() { return posterPath != null ? "https://image.tmdb.org/t/p/w500" + posterPath : ""; }
    public String getBackdropPath() { return backdropPath != null ? "https://image.tmdb.org/t/p/w1280" + backdropPath : ""; }
    public String getReleaseDate() { return releaseDate; }
    public double getVoteAverage() { return voteAverage; }
    public List<Integer> getGenreIds() { return genreIds; }
}
