package com.streamix.tv.database;

/**
 * Integration contract for the team's existing Room Database & TMDB modules.
 * This keeps frontend components decoupled without duplicating Room @Entity or @Dao classes.
 */
public interface RoomIntegrationContract {

    interface WatchlistStore {
        void onWatchlistMutated(String profileId, String mediaId, boolean saved);
    }

    interface WatchProgressStore {
        void onProgressUpdated(String profileId, String mediaId, int positionSeconds, int durationSeconds);
    }

    interface TmdbCatalogAdapter {
        void fetchTrendingMovies(CatalogCallback callback);
        void fetchPopularTvShows(CatalogCallback callback);
    }

    interface CatalogCallback {
        void onSuccess();
        void onError(String message);
    }
}
