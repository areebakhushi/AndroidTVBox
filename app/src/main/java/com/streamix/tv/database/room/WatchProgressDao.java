package com.streamix.tv.database.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WatchProgressDao {
    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId")
    List<WatchProgressEntity> getProgressForProfile(String profileId);

    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId AND mediaId = :mediaId")
    WatchProgressEntity getProgress(String profileId, String mediaId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertProgress(WatchProgressEntity progress);

    @Query("DELETE FROM watch_progress WHERE profileId = :profileId")
    void clearProgressForProfile(String profileId);
}
