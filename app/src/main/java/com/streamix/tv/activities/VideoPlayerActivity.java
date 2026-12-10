package com.streamix.tv.activities;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.ui.PlayerView;

import com.streamix.tv.R;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.player.PlaybackStateListener;
import com.streamix.tv.player.StreamixPlayerController;
import com.streamix.tv.utils.ImageLoader;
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
    private TextView tvSpeedLabel, tvQualityLabel, tvSelectedAudio, tvSelectedSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        StreamixRepository repo = StreamixRepository.getInstance();
        String mediaId = getIntent().getStringExtra(EXTRA_MEDIA_ID);
        String titleOverride = getIntent().getStringExtra(EXTRA_TITLE_OVERRIDE);
        String streamUrl = getIntent().getStringExtra(EXTRA_STREAM_URL);
        if (streamUrl == null || streamUrl.isEmpty()) {
            streamUrl = "https://samplelib.com/mp4/sample-30s.mp4";
        }
        MediaItem media = repo.findById(mediaId != null ? mediaId : "dune_2");

        ImageView ivStage = findViewById(R.id.ivPlaybackStage);
        PlayerView exoPlayerView = findViewById(R.id.exoPlayerView);
        TextView tvTitle = findViewById(R.id.tvPlayerTitle);
        TextView tvBadge = findViewById(R.id.tvPlayerBadge);

        tvTitle.setText(titleOverride != null ? titleOverride : media.getTitle());
        tvBadge.setText("4K • DOLBY VISION");
        ImageLoader.load(ivStage, media.getBackdropUrl(), media.getFallbackPosterResId());

        ivPlayPauseIcon = findViewById(R.id.ivPlayPauseIcon);
        seekBar = findViewById(R.id.playerSeekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        tvSpeedLabel = findViewById(R.id.tvSpeedLabel);
        tvQualityLabel = findViewById(R.id.tvQualityLabel);
        tvSelectedAudio = findViewById(R.id.tvSelectedAudio);
        tvSelectedSubtitle = findViewById(R.id.tvSelectedSubtitle);

        View btnClose = findViewById(R.id.btnClosePlayer);
        View btnCast = findViewById(R.id.btnCast);
        View btnRewind = findViewById(R.id.btnRewind10);
        View btnPlayPause = findViewById(R.id.btnPlayPause);
        View btnForward = findViewById(R.id.btnForward10);
        View btnSubtitles = findViewById(R.id.btnSubtitles);
        View btnAudio = findViewById(R.id.btnAudioTrack);
        View btnSpeed = findViewById(R.id.btnSpeed);
        View btnQuality = findViewById(R.id.btnQuality);

        TvFocusHelper.attachFocusScale(btnClose, 1.04f);
        TvFocusHelper.attachFocusScale(btnCast, 1.04f);
        TvFocusHelper.attachFocusScale(btnRewind, 1.06f);
        TvFocusHelper.attachFocusScale(btnPlayPause, 1.06f);
        TvFocusHelper.attachFocusScale(btnForward, 1.06f);
        TvFocusHelper.attachFocusScale(btnSubtitles, 1.04f);
        TvFocusHelper.attachFocusScale(btnAudio, 1.04f);
        TvFocusHelper.attachFocusScale(btnSpeed, 1.04f);
        TvFocusHelper.attachFocusScale(btnQuality, 1.04f);

        controller = new StreamixPlayerController(this);
        if (streamUrl != null && !streamUrl.isEmpty()) {
            exoPlayerView.setVisibility(View.VISIBLE);
            ivStage.setVisibility(View.GONE);
        }
        controller.attachExoPlayer(this, exoPlayerView, streamUrl);

        btnClose.setOnClickListener(v -> finish());
        btnCast.setOnClickListener(v ->
                Toast.makeText(this, "Searching for Google Cast receivers…", Toast.LENGTH_SHORT).show()
        );
        btnPlayPause.setOnClickListener(v -> controller.togglePlayPause());
        btnRewind.setOnClickListener(v -> controller.seekBy(-10));
        btnForward.setOnClickListener(v -> controller.seekBy(10));
        btnSubtitles.setOnClickListener(v -> controller.cycleSubtitleTrack());
        btnAudio.setOnClickListener(v -> controller.cycleAudioTrack());
        btnSpeed.setOnClickListener(v -> controller.cycleSpeed());
        btnQuality.setOnClickListener(v -> controller.cycleQuality());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) controller.seekTo(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        btnPlayPause.requestFocus();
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
        ivPlayPauseIcon.setImageResource(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play);
    }

    @Override
    public void onProgressUpdated(int currentSeconds, int totalSeconds) {
        seekBar.setMax(totalSeconds);
        seekBar.setProgress(currentSeconds);
        tvCurrentTime.setText(TimeFormatter.formatSeconds(currentSeconds));
        tvTotalTime.setText(TimeFormatter.formatSeconds(totalSeconds));
    }

    @Override
    public void onTracksChanged(String audioTrack, String subtitleTrack, String speedLabel, String qualityLabel) {
        tvSelectedAudio.setText(audioTrack);
        tvSelectedSubtitle.setText(subtitleTrack);
        tvSpeedLabel.setText(speedLabel);
        tvQualityLabel.setText(qualityLabel);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (controller != null) {
            controller.release();
        }
    }
}
