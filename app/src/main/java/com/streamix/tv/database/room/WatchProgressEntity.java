package com.streamix.tv.database.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "watch_progress")
public class WatchProgressEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @NonNull
    private String profileId;
    @NonNull
    private String mediaId;
    private int progressSeconds;
    private int totalSeconds;
    private long lastUpdated;

    public WatchProgressEntity(@NonNull String profileId, @NonNull String mediaId, int progressSeconds, int totalSeconds, long lastUpdated) {
        this.profileId = profileId;
        this.mediaId = mediaId;
        this.progressSeconds = progressSeconds;
        this.totalSeconds = totalSeconds;
        this.lastUpdated = lastUpdated;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getProfileId() { return profileId; }
    public void setProfileId(@NonNull String profileId) { this.profileId = profileId; }

    @NonNull
    public String getMediaId() { return mediaId; }
    public void setMediaId(@NonNull String mediaId) { this.mediaId = mediaId; }

    public int getProgressSeconds() { return progressSeconds; }
    public void setProgressSeconds(int progressSeconds) { this.progressSeconds = progressSeconds; }

    public int getTotalSeconds() { return totalSeconds; }
    public void setTotalSeconds(int totalSeconds) { this.totalSeconds = totalSeconds; }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }
}
