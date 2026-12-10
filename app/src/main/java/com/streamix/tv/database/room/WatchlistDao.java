package com.streamix.tv.database.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE profileId = :profileId")
    List<WatchlistItemEntity> getWatchlistForProfile(String profileId);

    @Query("SELECT * FROM watchlist WHERE profileId = :profileId AND mediaType = :mediaType")
    List<WatchlistItemEntity> getWatchlistForProfileAndType(String profileId, String mediaType);

    @Query("SELECT EXISTS(SELECT * FROM watchlist WHERE profileId = :profileId AND mediaId = :mediaId)")
    boolean isInWatchlist(String profileId, String mediaId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertWatchlistItem(WatchlistItemEntity item);

    @Query("DELETE FROM watchlist WHERE profileId = :profileId AND mediaId = :mediaId")
    void deleteWatchlistItem(String profileId, String mediaId);

    @Query("DELETE FROM watchlist WHERE profileId = :profileId")
    void clearWatchlistForProfile(String profileId);
}
