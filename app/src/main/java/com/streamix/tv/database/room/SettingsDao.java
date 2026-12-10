package com.streamix.tv.database.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE profileId = :profileId")
    AppSettingsEntity getSettings(String profileId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertSettings(AppSettingsEntity settings);
}
