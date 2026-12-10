package com.streamix.tv.player;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

/**
 * Media3 / ExoPlayer-ready playback controller.
 * Attaches to ExoPlayer when a live stream URL is provided and maintains smooth
 * interactive UI playback controls for offline frontend testing.
 */
public class StreamixPlayerController {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final PlaybackStateListener listener;
    private ExoPlayer exoPlayer;

    private boolean isPlaying = true;
    private int currentSeconds = 5894; // 01:38:14 matching reference player
    private int totalSeconds = 9960;   // 02:46:00 matching reference player

    private final String[] speeds = {"1.0x", "1.25x", "1.5x", "0.75x"};
    private final String[] qualities = {"4K HDR", "1080p", "720p"};
    private final String[] audioTracks = {"English (Dolby Atmos)", "Spanish (5.1)", "Original Stereo"};
    private final String[] subtitleTracks = {"English (CC)", "Spanish", "Off"};

    private int speedIndex = 0;
    private int qualityIndex = 0;
    private int audioIndex = 0;
    private int subtitleIndex = 0;

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            if (isPlaying) {
                currentSeconds = Math.min(totalSeconds, currentSeconds + 1);
                listener.onProgressUpdated(currentSeconds, totalSeconds);
                handler.postDelayed(this, 1000L);
            }
        }
    };

    public StreamixPlayerController(PlaybackStateListener listener) {
        this.listener = listener;
    }

    public void attachExoPlayer(Context context, PlayerView playerView, String streamUrl) {
        if (streamUrl == null || streamUrl.isEmpty()) {
            startTicker();
            return;
        }
        exoPlayer = new ExoPlayer.Builder(context).build();
        playerView.setPlayer(exoPlayer);
        exoPlayer.setMediaItem(MediaItem.fromUri(streamUrl));
        exoPlayer.prepare();
        exoPlayer.setPlayWhenReady(true);
    }

    public void startTicker() {
        handler.removeCallbacks(tickRunnable);
        if (isPlaying) {
            handler.postDelayed(tickRunnable, 1000L);
        }
        notifyAllState();
    }

    public void togglePlayPause() {
        isPlaying = !isPlaying;
        if (exoPlayer != null) {
            if (isPlaying) exoPlayer.play(); else exoPlayer.pause();
        }
        if (isPlaying) {
            startTicker();
        } else {
            handler.removeCallbacks(tickRunnable);
        }
        listener.onPlayingChanged(isPlaying);
    }

    public void seekBy(int deltaSeconds) {
        currentSeconds = Math.max(0, Math.min(totalSeconds, currentSeconds + deltaSeconds));
        if (exoPlayer != null) {
            exoPlayer.seekTo(currentSeconds * 1000L);
        }
        listener.onProgressUpdated(currentSeconds, totalSeconds);
    }

    public void seekTo(int positionSeconds) {
        currentSeconds = Math.max(0, Math.min(totalSeconds, positionSeconds));
        if (exoPlayer != null) {
            exoPlayer.seekTo(currentSeconds * 1000L);
        }
        listener.onProgressUpdated(currentSeconds, totalSeconds);
    }

    public void cycleSpeed() {
        speedIndex = (speedIndex + 1) % speeds.length;
        notifyTracks();
    }

    public void cycleQuality() {
        qualityIndex = (qualityIndex + 1) % qualities.length;
        notifyTracks();
    }

    public void cycleAudioTrack() {
        audioIndex = (audioIndex + 1) % audioTracks.length;
        notifyTracks();
    }

    public void cycleSubtitleTrack() {
        subtitleIndex = (subtitleIndex + 1) % subtitleTracks.length;
        notifyTracks();
    }

    private void notifyAllState() {
        listener.onPlayingChanged(isPlaying);
        listener.onProgressUpdated(currentSeconds, totalSeconds);
        notifyTracks();
    }

    private void notifyTracks() {
        listener.onTracksChanged(
                audioTracks[audioIndex],
                subtitleTracks[subtitleIndex],
                speeds[speedIndex],
                qualities[qualityIndex]
        );
    }

    public void release() {
        handler.removeCallbacks(tickRunnable);
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
    }
}
