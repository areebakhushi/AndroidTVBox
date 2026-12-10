package com.streamix.tv.database.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {
        UserProfileEntity.class,
        WatchlistItemEntity.class,
        WatchProgressEntity.class,
        RecentSearchEntity.class,
        AppSettingsEntity.class
}, version = 1, exportSchema = false)
public abstract class StreamixDatabase extends RoomDatabase {

    private static volatile StreamixDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract WatchlistDao watchlistDao();
    public abstract WatchProgressDao watchProgressDao();
    public abstract SearchDao searchDao();
    public abstract SettingsDao settingsDao();

    public static StreamixDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (StreamixDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            StreamixDatabase.class,
                            "streamix_db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
