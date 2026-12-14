package com.streamix.tv.network;

import com.streamix.tv.network.dto.TmdbCreditDto;
import com.streamix.tv.network.dto.TmdbGenreResponse;
import com.streamix.tv.network.dto.TmdbMovieDto;
import com.streamix.tv.network.dto.TmdbPagedResponse;
import com.streamix.tv.network.dto.TmdbTvShowDto;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApiService {

    @GET("trending/movie/day")
    Call<TmdbPagedResponse<TmdbMovieDto>> getTrendingMovies();

    @GET("trending/tv/day")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getTrendingTvShows();

    @GET("movie/popular")
    Call<TmdbPagedResponse<TmdbMovieDto>> getPopularMovies(@Query("page") int page);

    @GET("tv/popular")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getPopularTvShows(@Query("page") int page);

    @GET("movie/top_rated")
    Call<TmdbPagedResponse<TmdbMovieDto>> getTopRatedMovies(@Query("page") int page);

    @GET("tv/top_rated")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getTopRatedTvShows(@Query("page") int page);

    @GET("movie/now_playing")
    Call<TmdbPagedResponse<TmdbMovieDto>> getNowPlayingMovies();

    @GET("movie/upcoming")
    Call<TmdbPagedResponse<TmdbMovieDto>> getUpcomingMovies();

    @GET("tv/airing_today")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getAiringTodayTvShows();

    @GET("tv/on_the_air")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getOnTheAirTvShows();

    @GET("movie/{movie_id}")
    Call<TmdbMovieDto> getMovieDetails(@Path("movie_id") long movieId);

    @GET("tv/{tv_id}")
    Call<TmdbTvShowDto> getTvShowDetails(@Path("tv_id") long tvId);

    @GET("search/movie")
    Call<TmdbPagedResponse<TmdbMovieDto>> searchMovies(@Query("query") String query);

    @GET("search/tv")
    Call<TmdbPagedResponse<TmdbTvShowDto>> searchTvShows(@Query("query") String query);

    @GET("genre/movie/list")
    Call<TmdbGenreResponse> getMovieGenres();

    @GET("genre/tv/list")
    Call<TmdbGenreResponse> getTvGenres();

    @GET("movie/{movie_id}/credits")
    Call<TmdbCreditDto> getMovieCredits(@Path("movie_id") long movieId);

    @GET("tv/{tv_id}/credits")
    Call<TmdbCreditDto> getTvShowCredits(@Path("tv_id") long tvId);

    @GET("movie/{movie_id}/similar")
    Call<TmdbPagedResponse<TmdbMovieDto>> getSimilarMovies(@Path("movie_id") long movieId);

    @GET("tv/{tv_id}/similar")
    Call<TmdbPagedResponse<TmdbTvShowDto>> getSimilarTvShows(@Path("tv_id") long tvId);
}
