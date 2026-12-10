package com.streamix.tv.database.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recent_searches")
public class RecentSearchEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @NonNull
    private String profileId;
    @NonNull
    private String query;
    private long timestamp;

    public RecentSearchEntity(@NonNull String profileId, @NonNull String query, long timestamp) {
        this.profileId = profileId;
        this.query = query;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getProfileId() { return profileId; }
    public void setProfileId(@NonNull String profileId) { this.profileId = profileId; }

    @NonNull
    public String getQuery() { return query; }
    public void setQuery(@NonNull String query) { this.query = query; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
