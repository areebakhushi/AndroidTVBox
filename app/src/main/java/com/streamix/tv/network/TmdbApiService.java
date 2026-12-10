package com.streamix.tv.network;

import com.streamix.tv.network.dto.TmdbMovieDto;
import com.streamix.tv.network.dto.TmdbPagedResponse;
import com.streamix.tv.network.dto.TmdbTvShowDto;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApiService {

    @GET("trending/movie/day")
    Call<TmdbPagedResponse<TmdbMovieDto>> getTrendingMovies(@Query("api_key") String apiKey);

    @GET("trending/tv/day")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getTrendingTvShows(@Query("api_key") String apiKey);

    @GET("movie/popular")
    Call<TmdbPagedResponse<TmdbMovieDto>> getPopularMovies(@Query("api_key") String apiKey);

    @GET("tv/popular")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getPopularTvShows(@Query("api_key") String apiKey);

    @GET("movie/upcoming")
    Call<TmdbPagedResponse<TmdbMovieDto>> getUpcomingMovies(@Query("api_key") String apiKey);

    @GET("movie/top_rated")
    Call<TmdbPagedResponse<TmdbMovieDto>> getTopRatedMovies(@Query("api_key") String apiKey);

    @GET("tv/airing_today")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getAiringTodayTvShows(@Query("api_key") String apiKey);

    @GET("tv/on_the_air")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getOnTheAirTvShows(@Query("api_key") String apiKey);

    @GET("movie/{movie_id}")
    Call<TmdbMovieDto> getMovieDetails(@Path("movie_id") long movieId, @Query("api_key") String apiKey);

    @GET("tv/{tv_id}")
    Call<TmdbTvShowDto> getTvShowDetails(@Path("tv_id") long tvId, @Query("api_key") String apiKey);
}
