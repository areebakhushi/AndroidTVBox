package com.streamix.tv.models;

import java.io.Serializable;

public class Episode implements Serializable {
    private final int number;
    private final int seasonNumber;
    private final String title;
    private final String duration;
    private final String quality;
    private final String thumbnailUrl;
    private final int fallbackThumbResId;

    public Episode(int number, int seasonNumber, String title, String duration, String quality,
                   String thumbnailUrl, int fallbackThumbResId) {
        this.number = number;
        this.seasonNumber = seasonNumber;
        this.title = title;
        this.duration = duration;
        this.quality = quality;
        this.thumbnailUrl = thumbnailUrl;
        this.fallbackThumbResId = fallbackThumbResId;
    }

    public int getNumber() { return number; }
    public int getSeasonNumber() { return seasonNumber; }
    public String getTitle() { return title; }
    public String getDuration() { return duration; }
    public String getQuality() { return quality; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public int getFallbackThumbResId() { return fallbackThumbResId; }
}
