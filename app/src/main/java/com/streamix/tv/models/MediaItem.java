package com.streamix.tv.models;

import com.streamix.tv.player.PlaybackSourceRepository;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MediaItem implements Serializable {

    public enum MediaType {
        MOVIE,
        TV_SHOW
    }

    private final String id;
    private final int tmdbId;
    private final MediaType type;
    private final String title;
    private final String overview;
    private final String year;
    private final String durationOrSeasons;
    private final double rating;
    private final String maturityRating;
    private final String qualityBadge;
    private final List<String> genres;
    private final String posterUrl;
    private final String backdropUrl;
    private final int fallbackPosterResId;
    private int progressPercent;
    private String remainingText;
    private final List<CastMember> cast;
    private final List<Episode> season1Episodes;
    private final List<Episode> season2Episodes;
    private String streamUrl;

    public MediaItem(
            String id,
            int tmdbId,
            MediaType type,
            String title,
            String overview,
            String year,
            String durationOrSeasons,
            double rating,
            String maturityRating,
            String qualityBadge,
            List<String> genres,
            String posterUrl,
            String backdropUrl,
            int fallbackPosterResId,
            int progressPercent,
            String remainingText,
            List<CastMember> cast,
            List<Episode> season1Episodes,
            List<Episode> season2Episodes) {
        this.id = id;
        this.tmdbId = tmdbId;
        this.type = type;
        this.title = title;
        this.overview = overview;
        this.year = year;
        this.durationOrSeasons = durationOrSeasons;
        this.rating = rating;
        this.maturityRating = maturityRating;
        this.qualityBadge = qualityBadge;
        this.genres = genres != null ? genres : new ArrayList<>();
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.fallbackPosterResId = fallbackPosterResId;
        this.progressPercent = progressPercent;
        this.remainingText = remainingText;
        this.cast = cast != null ? cast : new ArrayList<>();
        this.season1Episodes = season1Episodes != null ? season1Episodes : new ArrayList<>();
        this.season2Episodes = season2Episodes != null ? season2Episodes : new ArrayList<>();
    }

    public String getId() { return id; }
    public int getTmdbId() { return tmdbId; }
    public MediaType getType() { return type; }
    public String getTitle() { return title; }
    public String getOverview() { return overview; }
    public String getYear() { return year; }
    public String getDurationOrSeasons() { return durationOrSeasons; }
    public double getRating() { return rating; }
    public String getMaturityRating() { return maturityRating; }
    public String getQualityBadge() { return qualityBadge; }
    public List<String> getGenres() { return genres; }
    public String getPosterUrl() { return posterUrl; }
    public String getBackdropUrl() { return backdropUrl; }
    public int getFallbackPosterResId() { return fallbackPosterResId; }
    public int getProgressPercent() { return progressPercent; }
    public void setProgressPercent(int progressPercent) { this.progressPercent = progressPercent; }
    public String getRemainingText() { return remainingText; }
    public void setRemainingText(String remainingText) { this.remainingText = remainingText; }
    public List<CastMember> getCast() { return cast; }
    public List<Episode> getSeason1Episodes() { return season1Episodes; }
    public List<Episode> getSeason2Episodes() { return season2Episodes; }

    public String getStreamUrl() {
        if (streamUrl != null && !streamUrl.isEmpty()) {
            return streamUrl;
        }
        return PlaybackSourceRepository.getStreamUrl(id);
    }

    public void setStreamUrl(String streamUrl) {
        this.streamUrl = streamUrl;
    }

    public String getPrimaryGenre() {
        return genres.isEmpty() ? "Drama" : genres.get(0);
    }

    public String getSecondaryGenre() {
        return genres.size() > 1 ? genres.get(1) : getPrimaryGenre();
    }
}
