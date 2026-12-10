package com.streamix.tv.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TmdbTvShowDto {
    @SerializedName("id")
    private long id;

    @SerializedName("name")
    private String name;

    @SerializedName("overview")
    private String overview;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("first_air_date")
    private String firstAirDate;

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("genre_ids")
    private List<Integer> genreIds;

    public long getId() { return id; }
    public String getName() { return name; }
    public String getOverview() { return overview; }
    public String getPosterPath() { return posterPath != null ? "https://image.tmdb.org/t/p/w500" + posterPath : ""; }
    public String getBackdropPath() { return backdropPath != null ? "https://image.tmdb.org/t/p/w1280" + backdropPath : ""; }
    public String getFirstAirDate() { return firstAirDate; }
    public double getVoteAverage() { return voteAverage; }
    public List<Integer> getGenreIds() { return genreIds; }
}
