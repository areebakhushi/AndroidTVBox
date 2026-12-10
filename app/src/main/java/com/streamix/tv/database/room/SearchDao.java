package com.streamix.tv.database.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SearchDao {
    @Query("SELECT * FROM recent_searches WHERE profileId = :profileId ORDER BY timestamp DESC")
    List<RecentSearchEntity> getRecentSearches(String profileId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSearch(RecentSearchEntity search);

    @Query("DELETE FROM recent_searches WHERE profileId = :profileId AND `query` = :query")
    void deleteSearch(String profileId, String query);

    @Query("DELETE FROM recent_searches WHERE profileId = :profileId")
    void clearSearches(String profileId);
}
