package com.streamix.tv.database.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users")
    List<UserProfileEntity> getAllProfiles();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertProfile(UserProfileEntity profile);

    @Query("DELETE FROM users WHERE id = :profileId")
    void deleteProfile(String profileId);
}
