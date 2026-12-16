package com.streamix.tv.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.ui.PlayerView;

import com.streamix.tv.R;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.player.PlaybackStateListener;
import com.streamix.tv.player.StreamixPlayerController;
import com.streamix.tv.utils.TimeFormatter;
import com.streamix.tv.utils.TvFocusHelper;

public class VideoPlayerActivity extends AppCompatActivity implements PlaybackStateListener {

    public static final String EXTRA_MEDIA_ID = "media_id";
    public static final String EXTRA_TITLE_OVERRIDE = "title_override";
    public static final String EXTRA_STREAM_URL = "stream_url";

    private StreamixPlayerController controller;
    private ImageView ivPlayPauseIcon;
    private SeekBar seekBar;
    private TextView tvCurrentTime, tvTotalTime;
    private ProgressBar loadingSpinner;
    private View errorLayout;
    private View topBar, centerControls, bottomPanel;
    private boolean controlsVisible = true;
    private String currentStreamUrl;

    private final Handler autoHideHandler = new Handler(Looper.getMainLooper());
    private final Runnable autoHideRunnable = this::hideControls;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        StreamixRepository repo = StreamixRepository.getInstance();
        String mediaId = getIntent().getStringExtra(EXTRA_MEDIA_ID);
        String titleOverride = getIntent().getStringExtra(EXTRA_TITLE_OVERRIDE);
        currentStreamUrl = getIntent().getStringExtra(EXTRA_STREAM_URL);
        if (currentStreamUrl == null || currentStreamUrl.isEmpty()) {
            currentStreamUrl = "https://samplelib.com/mp4/sample-30s.mp4";
        }
        MediaItem media = repo.findById(mediaId != null ? mediaId : "dune_2");

        PlayerView exoPlayerView = findViewById(R.id.exoPlayerView);
        TextView tvTitle = findViewById(R.id.tvPlayerTitle);
        TextView tvBadge = findViewById(R.id.tvPlayerBadge);

        tvTitle.setText(titleOverride != null ? titleOverride : (media != null ? media.getTitle() : "Dune: Part Two"));
        tvBadge.setText("Media3 ExoPlayer");

        ivPlayPauseIcon = findViewById(R.id.ivPlayPauseIcon);
        seekBar = findViewById(R.id.playerSeekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        loadingSpinner = findViewById(R.id.playerLoadingSpinner);
        errorLayout = findViewById(R.id.playerErrorLayout);
        topBar = findViewById(R.id.playerTopBar);
        centerControls = findViewById(R.id.centerControls);
        bottomPanel = findViewById(R.id.bottomPlayerPanel);

        View btnClose = findViewById(R.id.btnClosePlayer);
        View btnRewind = findViewById(R.id.btnRewind10);
        View btnPlayPause = findViewById(R.id.btnPlayPause);
        View btnForward = findViewById(R.id.btnForward10);
        View btnRetry = findViewById(R.id.btnRetryPlayback);

        TvFocusHelper.attachFocusScale(btnClose, 1.04f);
        TvFocusHelper.attachFocusScale(btnRewind, 1.06f);
        TvFocusHelper.attachFocusScale(btnPlayPause, 1.06f);
        TvFocusHelper.attachFocusScale(btnForward, 1.06f);

        controller = new StreamixPlayerController(this, mediaId, this);
        initPlayer(exoPlayerView, currentStreamUrl);

        btnClose.setOnClickListener(v -> finish());
        btnPlayPause.setOnClickListener(v -> {
            controller.togglePlayPause();
            scheduleAutoHide();
        });
        btnRewind.setOnClickListener(v -> {
            controller.seekBy(-10);
            scheduleAutoHide();
        });
        btnForward.setOnClickListener(v -> {
            controller.seekBy(10);
            scheduleAutoHide();
        });
        btnRetry.setOnClickListener(v -> {
            errorLayout.setVisibility(View.GONE);
            initPlayer(exoPlayerView, currentStreamUrl);
        });

        // Gesture detector for single tap, double tap
        GestureDetector gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                toggleControlsVisibility();
                return true;
            }

            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                float x = e.getX();
                int width = getResources().getDisplayMetrics().widthPixels;
                if (x < width / 3f) {
                    controller.seekBy(-10);
                } else if (x > width * 2 / 3f) {
                    controller.seekBy(10);
                } else {
                    controller.togglePlayPause();
                }
                scheduleAutoHide();
                return true;
            }
        });

        View rootLayout = findViewById(R.id.playerRootLayout);
        rootLayout.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            v.performClick();
            return true;
        });

        // Fix touch scrolling conflict on seek bar
        seekBar.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            v.performClick();
            scheduleAutoHide();
            return false;
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    tvCurrentTime.setText(TimeFormatter.formatSeconds(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {
                autoHideHandler.removeCallbacks(autoHideRunnable);
            }
            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                controller.seekTo(sb.getProgress());
                scheduleAutoHide();
            }
        });

        scheduleAutoHide();
        btnPlayPause.requestFocus();
    }

    private void initPlayer(PlayerView exoPlayerView, String streamUrl) {
        if (loadingSpinner != null) loadingSpinner.setVisibility(View.VISIBLE);
        if (controller != null) {
            controller.attachExoPlayer(exoPlayerView, streamUrl);
        }
    }

    private void toggleControlsVisibility() {
        controlsVisible = !controlsVisible;
        int visibility = controlsVisible ? View.VISIBLE : View.GONE;
        if (topBar != null) topBar.setVisibility(visibility);
        if (centerControls != null) centerControls.setVisibility(visibility);
        if (bottomPanel != null) bottomPanel.setVisibility(visibility);

        if (controlsVisible) {
            scheduleAutoHide();
        } else {
            autoHideHandler.removeCallbacks(autoHideRunnable);
        }
    }

    private void hideControls() {
        if (!controlsVisible) return;
        controlsVisible = false;
        if (topBar != null) topBar.setVisibility(View.GONE);
        if (centerControls != null) centerControls.setVisibility(View.GONE);
        if (bottomPanel != null) bottomPanel.setVisibility(View.GONE);
    }

    private void scheduleAutoHide() {
        autoHideHandler.removeCallbacks(autoHideRunnable);
        if (controlsVisible) {
            autoHideHandler.postDelayed(autoHideRunnable, 3000L);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
            controller.togglePlayPause();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD) {
            controller.seekBy(10);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_MEDIA_REWIND) {
            controller.seekBy(-10);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onPlayingChanged(boolean isPlaying) {
        if (loadingSpinner != null) loadingSpinner.setVisibility(View.GONE);
        if (ivPlayPauseIcon != null) {
            ivPlayPauseIcon.setImageResource(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play);
        }
    }

    @Override
    public void onProgressUpdated(int currentSeconds, int totalSeconds) {
        if (loadingSpinner != null && loadingSpinner.getVisibility() == View.VISIBLE && currentSeconds > 0) {
            loadingSpinner.setVisibility(View.GONE);
        }
        if (seekBar != null) {
            seekBar.setMax(totalSeconds);
            seekBar.setProgress(currentSeconds);
        }
        if (tvCurrentTime != null) tvCurrentTime.setText(TimeFormatter.formatSeconds(currentSeconds));
        if (tvTotalTime != null) tvTotalTime.setText(TimeFormatter.formatSeconds(totalSeconds));
    }

    @Override
    public void onTracksChanged(String audioTrack, String subtitleTrack, String speedLabel, String qualityLabel) {
        // Not used now that bottom options are removed
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (controller != null) {
            controller.release();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        autoHideHandler.removeCallbacks(autoHideRunnable);
        if (controller != null) {
            controller.release();
        }
    }
}
