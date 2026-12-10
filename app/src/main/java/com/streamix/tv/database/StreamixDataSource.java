package com.streamix.tv.database;

import com.streamix.tv.models.MediaItem;
import com.streamix.tv.models.Profile;

import java.util.List;

/**
 * Data source abstraction ready for TMDB API (Retrofit) and Room Database integration.
 */
public interface StreamixDataSource {
    List<Profile> getProfiles();
    Profile getActiveProfile();
    void setActiveProfile(String profileId);

    MediaItem getFeaturedHeroMovie();
    MediaItem getFeaturedTvShow();
    List<MediaItem> getContinueWatching();
    List<MediaItem> getTrendingMovies();
    List<MediaItem> getPopularTvShows();
    List<MediaItem> getAllMovies();
    List<MediaItem> getAllTvShows();
    MediaItem findById(String id);

    List<MediaItem> getWatchlist(MediaItem.MediaType type);
    boolean isInWatchlist(String mediaId);
    void toggleWatchlist(String mediaId);
    void removeFromWatchlist(String mediaId);

    List<String> getRecentSearches();
    void addRecentSearch(String query);
    void removeRecentSearch(String query);
    void clearRecentSearches();
}
