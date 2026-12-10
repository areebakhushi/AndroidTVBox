package com.streamix.tv.database.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "app_settings")
public class AppSettingsEntity {
    @PrimaryKey
    @NonNull
    private String profileId;
    private boolean autoPlayNextEpisode;
    private String streamingQuality;
    private String displayLanguage;
    private String subtitleAppearance;
    private int cacheSizeMb;

    public AppSettingsEntity(@NonNull String profileId, boolean autoPlayNextEpisode, String streamingQuality, String displayLanguage, String subtitleAppearance, int cacheSizeMb) {
        this.profileId = profileId;
        this.autoPlayNextEpisode = autoPlayNextEpisode;
        this.streamingQuality = streamingQuality;
        this.displayLanguage = displayLanguage;
        this.subtitleAppearance = subtitleAppearance;
        this.cacheSizeMb = cacheSizeMb;
    }

    @NonNull
    public String getProfileId() { return profileId; }
    public void setProfileId(@NonNull String profileId) { this.profileId = profileId; }

    public boolean isAutoPlayNextEpisode() { return autoPlayNextEpisode; }
    public void setAutoPlayNextEpisode(boolean autoPlayNextEpisode) { this.autoPlayNextEpisode = autoPlayNextEpisode; }

    public String getStreamingQuality() { return streamingQuality; }
    public void setStreamingQuality(String streamingQuality) { this.streamingQuality = streamingQuality; }

    public String getDisplayLanguage() { return displayLanguage; }
    public void setDisplayLanguage(String displayLanguage) { this.displayLanguage = displayLanguage; }

    public String getSubtitleAppearance() { return subtitleAppearance; }
    public void setSubtitleAppearance(String subtitleAppearance) { this.subtitleAppearance = subtitleAppearance; }

    public int getCacheSizeMb() { return cacheSizeMb; }
    public void setCacheSizeMb(int cacheSizeMb) { this.cacheSizeMb = cacheSizeMb; }
}
