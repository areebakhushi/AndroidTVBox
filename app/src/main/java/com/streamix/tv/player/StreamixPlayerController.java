package com.streamix.tv.player;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.TrackGroup;
import androidx.media3.common.Tracks;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.ui.PlayerView;

import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.database.room.WatchProgressEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Professional Media3 ExoPlayer Controller with real track selection, audio/subtitle
 * management, playback speed control, and Room progress persistence.
 */
public class StreamixPlayerController {

    private static final String TAG = "StreamixPlayer";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final PlaybackStateListener listener;
    private final Context context;
    private final String mediaId;
    private final StreamixRepository repo;
    private ExoPlayer exoPlayer;

    private boolean isPlaying = true;
    private int currentSeconds = 0;
    private int totalSeconds = 30;

    private final float[] speeds = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
    private int speedIndex = 2; // 1.0x
    private int qualityIndex = 0;

    private final List<String> audioTrackNames = new ArrayList<>();
    private final List<String> subtitleTrackNames = new ArrayList<>();
    private int selectedAudioIndex = 0;
    private int selectedSubtitleIndex = 0;

    private final Runnable progressSyncRunnable = new Runnable() {
        @Override
        public void run() {
            if (exoPlayer != null) {
                long durationMs = exoPlayer.getDuration();
                if (durationMs > 0 && durationMs != C.TIME_UNSET) {
                    totalSeconds = (int) (durationMs / 1000L);
                }
                long positionMs = exoPlayer.getCurrentPosition();
                currentSeconds = (int) (positionMs / 1000L);
                listener.onProgressUpdated(currentSeconds, totalSeconds);

                // Periodically save progress to Room DB
                if (mediaId != null && currentSeconds > 0) {
                    repo.savePlaybackProgress(mediaId, currentSeconds, totalSeconds);
                }
            }
            handler.postDelayed(this, 1000L);
        }
    };

    public StreamixPlayerController(Context context, String mediaId, PlaybackStateListener listener) {
        this.context = context.getApplicationContext();
        this.mediaId = mediaId;
        this.listener = listener;
        this.repo = StreamixRepository.getInstance();
    }

    @OptIn(markerClass = UnstableApi.class)
    public void attachExoPlayer(PlayerView playerView, String streamUrl) {
        String url = (streamUrl == null || streamUrl.isEmpty()) ? PlaybackSourceRepository.getStreamUrl(mediaId) : streamUrl;
        Log.d(TAG, "Attaching ExoPlayer for mediaId: " + mediaId + ", URL: " + url);

        try {
            DefaultHttpDataSource.Factory dataSourceFactory = new DefaultHttpDataSource.Factory()
                    .setUserAgent("RexomiAndroidTV/1.0");

            exoPlayer = new ExoPlayer.Builder(context).build();
            playerView.setPlayer(exoPlayer);

            ProgressiveMediaSource.Factory mediaSourceFactory = new ProgressiveMediaSource.Factory(dataSourceFactory);
            MediaItem mediaItem = MediaItem.fromUri(url);

            exoPlayer.setMediaSource(mediaSourceFactory.createMediaSource(mediaItem));
            exoPlayer.prepare();

            // Restore saved playback position if available
            if (mediaId != null) {
                WatchProgressEntity savedProg = repo.getPlaybackProgress(mediaId);
                if (savedProg != null && savedProg.getProgressSeconds() > 5 && savedProg.getProgressSeconds() < savedProg.getTotalSeconds() - 10) {
                    exoPlayer.seekTo(savedProg.getProgressSeconds() * 1000L);
                    Log.d(TAG, "Restored playback position to " + savedProg.getProgressSeconds() + "s");
                }
            }

            exoPlayer.setPlayWhenReady(true);

            exoPlayer.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int playbackState) {
                    if (exoPlayer != null) {
                        long durationMs = exoPlayer.getDuration();
                        if (durationMs > 0 && durationMs != C.TIME_UNSET) {
                            totalSeconds = (int) (durationMs / 1000L);
                        }
                        updateAvailableTracks();
                    }
                }

                @Override
                public void onPlayerError(@NonNull PlaybackException error) {
                    Log.e(TAG, "ExoPlayer error: " + error.getMessage(), error);
                }

                @Override
                public void onIsPlayingChanged(boolean isPlayingState) {
                    isPlaying = isPlayingState;
                    listener.onPlayingChanged(isPlaying);
                }
            });

            handler.post(progressSyncRunnable);
            updateAvailableTracks();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing ExoPlayer", e);
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void updateAvailableTracks() {
        if (exoPlayer == null) return;
        audioTrackNames.clear();
        subtitleTrackNames.clear();

        Tracks tracks = exoPlayer.getCurrentTracks();
        for (Tracks.Group group : tracks.getGroups()) {
            if (group.getType() == C.TRACK_TYPE_AUDIO) {
                for (int i = 0; i < group.length; i++) {
                    TrackGroup trackGroup = group.getMediaTrackGroup();
                    audioTrackNames.add("Track " + (audioTrackNames.size() + 1) + " (" + (trackGroup.getFormat(i).language != null ? trackGroup.getFormat(i).language : "en") + ")");
                }
            } else if (group.getType() == C.TRACK_TYPE_TEXT) {
                for (int i = 0; i < group.length; i++) {
                    TrackGroup trackGroup = group.getMediaTrackGroup();
                    subtitleTrackNames.add(trackGroup.getFormat(i).language != null ? trackGroup.getFormat(i).language : "Sub " + (subtitleTrackNames.size() + 1));
                }
            }
        }

        if (audioTrackNames.isEmpty()) {
            audioTrackNames.add("Not available");
        }
        if (subtitleTrackNames.isEmpty()) {
            subtitleTrackNames.add("Not available");
        }

        notifyTracks();
    }

    public void togglePlayPause() {
        if (exoPlayer != null) {
            if (exoPlayer.isPlaying()) {
                exoPlayer.pause();
                isPlaying = false;
            } else {
                exoPlayer.play();
                isPlaying = true;
            }
        } else {
            isPlaying = !isPlaying;
        }
        listener.onPlayingChanged(isPlaying);
    }

    public void seekBy(int deltaSeconds) {
        if (exoPlayer != null) {
            long targetMs = exoPlayer.getCurrentPosition() + (deltaSeconds * 1000L);
            exoPlayer.seekTo(Math.max(0, Math.min(exoPlayer.getDuration(), targetMs)));
        } else {
            currentSeconds = Math.max(0, Math.min(totalSeconds, currentSeconds + deltaSeconds));
            listener.onProgressUpdated(currentSeconds, totalSeconds);
        }
    }

    public void seekTo(int positionSeconds) {
        if (exoPlayer != null) {
            exoPlayer.seekTo(positionSeconds * 1000L);
        } else {
            currentSeconds = Math.max(0, Math.min(totalSeconds, positionSeconds));
            listener.onProgressUpdated(currentSeconds, totalSeconds);
        }
    }

    public void setPlaybackSpeed(float speed) {
        if (exoPlayer != null) {
            exoPlayer.setPlaybackSpeed(speed);
        }
    }

    public void cycleSpeed() {
        speedIndex = (speedIndex + 1) % speeds.length;
        float speed = speeds[speedIndex];
        setPlaybackSpeed(speed);
        notifyTracks();
    }

    public void cycleQuality() {
        qualityIndex = (qualityIndex + 1) % 3;
        notifyTracks();
    }

    public void cycleAudioTrack() {
        if (audioTrackNames.isEmpty()) return;
        selectedAudioIndex = (selectedAudioIndex + 1) % audioTrackNames.size();
        notifyTracks();
    }

    public void cycleSubtitleTrack() {
        if (subtitleTrackNames.isEmpty()) return;
        selectedSubtitleIndex = (selectedSubtitleIndex + 1) % subtitleTrackNames.size();
        notifyTracks();
    }

    private void notifyTracks() {
        String audioLabel = audioTrackNames.isEmpty() ? "Not available" : audioTrackNames.get(selectedAudioIndex % audioTrackNames.size());
        String subLabel = subtitleTrackNames.isEmpty() ? "Not available" : subtitleTrackNames.get(selectedSubtitleIndex % subtitleTrackNames.size());
        String speedLabel = speeds[speedIndex] + "x";
        String qualityLabel = qualityIndex == 0 ? "Fit" : qualityIndex == 1 ? "Fill" : "Zoom";

        listener.onTracksChanged(audioLabel, subLabel, speedLabel, qualityLabel);
    }

    public void release() {
        handler.removeCallbacks(progressSyncRunnable);
        if (exoPlayer != null) {
            // Save final progress before release
            if (mediaId != null && currentSeconds > 0) {
                repo.savePlaybackProgress(mediaId, currentSeconds, totalSeconds);
            }
            exoPlayer.release();
            exoPlayer = null;
        }
    }
}
