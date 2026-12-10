package com.streamix.tv.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.streamix.tv.R;
import com.streamix.tv.database.StreamixRepository;

/**
 * Portrait Splash Screen faithfully matching the mobile splash reference.
 * Automatically transitions to ProfileSelectionActivity.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1800L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable launchNext = () -> {
        startActivity(new Intent(SplashActivity.this, ProfileSelectionActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize Room database repository on app startup
        StreamixRepository.getInstance(getApplicationContext());

        View emblem = findViewById(R.id.emblemContainer);
        emblem.setAlpha(0f);
        emblem.setScaleX(0.92f);
        emblem.setScaleY(0.92f);
        emblem.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(450L)
                .start();

        handler.postDelayed(launchNext, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(launchNext);
    }
}
