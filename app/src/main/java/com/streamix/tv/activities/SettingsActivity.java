package com.streamix.tv.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.streamix.tv.R;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.Profile;
import com.streamix.tv.utils.TvFocusHelper;

public class SettingsActivity extends AppCompatActivity {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private final String[] qualities = {"4K HDR", "1080p Full HD", "Auto (Wi-Fi)"};
    private final String[] languages = {"English (US)", "English (UK)", "Spanish", "French"};
    private final String[] subtitleStyles = {"Medium • Sans", "Large • High Contrast", "Small • Minimal"};

    private int qualityIdx = 0;
    private int langIdx = 0;
    private int subIdx = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Profile active = repo.getActiveProfile();
        ((TextView) findViewById(R.id.tvSettingsAvatar)).setText(active.getInitial());
        ((TextView) findViewById(R.id.tvSettingsProfileName)).setText(active.getName());

        View btnBack = findViewById(R.id.btnBackSettings);
        View btnSwitch = findViewById(R.id.btnSwitchProfile);
        View rowAutoPlay = findViewById(R.id.rowAutoPlay);
        View rowQuality = findViewById(R.id.rowStreamingQuality);
        View rowLanguage = findViewById(R.id.rowLanguage);
        View rowSubtitles = findViewById(R.id.rowSubtitles);
        View btnClearCache = findViewById(R.id.btnClearCache);

        TvFocusHelper.attachFocusScale(btnBack, 1.04f);
        TvFocusHelper.attachFocusScale(btnSwitch, 1.04f);
        TvFocusHelper.attachFocusScale(btnClearCache, 1.03f);

        SwitchCompat switchAutoPlay = findViewById(R.id.switchAutoPlay);
        TextView tvQualityValue = findViewById(R.id.tvQualityValue);
        TextView tvLanguageValue = findViewById(R.id.tvLanguageValue);
        TextView tvSubtitleValue = findViewById(R.id.tvSubtitleValue);
        TextView tvClearCacheLabel = findViewById(R.id.tvClearCacheLabel);

        switchAutoPlay.setChecked(repo.isAutoPlayNextEpisode());
        tvQualityValue.setText(repo.getStreamingQuality());
        tvLanguageValue.setText(repo.getDisplayLanguage());
        tvSubtitleValue.setText(repo.getSubtitleAppearance());
        tvClearCacheLabel.setText(repo.getCacheSizeMb() > 0
                ? getString(R.string.clear_cache_label) : getString(R.string.cache_cleared_label));

        btnBack.setOnClickListener(v -> finish());
        btnSwitch.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileSelectionActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        rowAutoPlay.setOnClickListener(v -> {
            boolean next = !switchAutoPlay.isChecked();
            switchAutoPlay.setChecked(next);
            repo.setAutoPlayNextEpisode(next);
        });
        switchAutoPlay.setOnCheckedChangeListener((b, isChecked) -> repo.setAutoPlayNextEpisode(isChecked));

        rowQuality.setOnClickListener(v -> {
            qualityIdx = (qualityIdx + 1) % qualities.length;
            repo.setStreamingQuality(qualities[qualityIdx]);
            tvQualityValue.setText(qualities[qualityIdx]);
        });

        rowLanguage.setOnClickListener(v -> {
            langIdx = (langIdx + 1) % languages.length;
            repo.setDisplayLanguage(languages[langIdx]);
            tvLanguageValue.setText(languages[langIdx]);
        });

        rowSubtitles.setOnClickListener(v -> {
            subIdx = (subIdx + 1) % subtitleStyles.length;
            repo.setSubtitleAppearance(subtitleStyles[subIdx]);
            tvSubtitleValue.setText(subtitleStyles[subIdx]);
        });

        btnClearCache.setOnClickListener(v -> {
            repo.clearCache();
            tvClearCacheLabel.setText(R.string.cache_cleared_label);
            Toast.makeText(this, "Application cache cleared", Toast.LENGTH_SHORT).show();
        });

        btnSwitch.requestFocus();
    }
}
