package com.streamix.tv.database.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "watchlist")
public class WatchlistItemEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @NonNull
    private String profileId;
    @NonNull
    private String mediaId;
    private long tmdbId;
    private String mediaType; // MOVIE or TV_SHOW
    private String title;
    private String overview;
    private String year;
    private String durationOrSeasons;
    private double rating;
    private String maturityRating;
    private String qualityBadge;
    private String primaryGenre;
    private String secondaryGenre;
    private String posterUrl;
    private String backdropUrl;
    private int fallbackPosterResId;
    private int progressPercent;
    private String progressLabel;
    private long addedTimestamp;

    public WatchlistItemEntity(@NonNull String profileId, @NonNull String mediaId, long tmdbId, String mediaType, String title, String overview, String year, String durationOrSeasons, double rating, String maturityRating, String qualityBadge, String primaryGenre, String secondaryGenre, String posterUrl, String backdropUrl, int fallbackPosterResId, int progressPercent, String progressLabel, long addedTimestamp) {
        this.profileId = profileId;
        this.mediaId = mediaId;
        this.tmdbId = tmdbId;
        this.mediaType = mediaType;
        this.title = title;
        this.overview = overview;
        this.year = year;
        this.durationOrSeasons = durationOrSeasons;
        this.rating = rating;
        this.maturityRating = maturityRating;
        this.qualityBadge = qualityBadge;
        this.primaryGenre = primaryGenre;
        this.secondaryGenre = secondaryGenre;
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.fallbackPosterResId = fallbackPosterResId;
        this.progressPercent = progressPercent;
        this.progressLabel = progressLabel;
        this.addedTimestamp = addedTimestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getProfileId() { return profileId; }
    public void setProfileId(@NonNull String profileId) { this.profileId = profileId; }

    @NonNull
    public String getMediaId() { return mediaId; }
    public void setMediaId(@NonNull String mediaId) { this.mediaId = mediaId; }

    public long getTmdbId() { return tmdbId; }
    public void setTmdbId(long tmdbId) { this.tmdbId = tmdbId; }

    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getDurationOrSeasons() { return durationOrSeasons; }
    public void setDurationOrSeasons(String durationOrSeasons) { this.durationOrSeasons = durationOrSeasons; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getMaturityRating() { return maturityRating; }
    public void setMaturityRating(String maturityRating) { this.maturityRating = maturityRating; }

    public String getQualityBadge() { return qualityBadge; }
    public void setQualityBadge(String qualityBadge) { this.qualityBadge = qualityBadge; }

    public String getPrimaryGenre() { return primaryGenre; }
    public void setPrimaryGenre(String primaryGenre) { this.primaryGenre = primaryGenre; }

    public String getSecondaryGenre() { return secondaryGenre; }
    public void setSecondaryGenre(String secondaryGenre) { this.secondaryGenre = secondaryGenre; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getBackdropUrl() { return backdropUrl; }
    public void setBackdropUrl(String backdropUrl) { this.backdropUrl = backdropUrl; }

    public int getFallbackPosterResId() { return fallbackPosterResId; }
    public void setFallbackPosterResId(int fallbackPosterResId) { this.fallbackPosterResId = fallbackPosterResId; }

    public int getProgressPercent() { return progressPercent; }
    public void setProgressPercent(int progressPercent) { this.progressPercent = progressPercent; }

    public String getProgressLabel() { return progressLabel; }
    public void setProgressLabel(String progressLabel) { this.progressLabel = progressLabel; }

    public long getAddedTimestamp() { return addedTimestamp; }
    public void setAddedTimestamp(long addedTimestamp) { this.addedTimestamp = addedTimestamp; }
}
