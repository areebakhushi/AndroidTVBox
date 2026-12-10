package com.streamix.tv.utils;

import android.view.View;
import android.view.animation.OvershootInterpolator;

/**
 * Provides crisp Android TV D-pad focus scale and elevation feedback.
 */
public final class TvFocusHelper {

    private TvFocusHelper() {}

    public static void attachFocusScale(View view) {
        attachFocusScale(view, 1.05f);
    }

    public static void attachFocusScale(View view, float scaleFactor) {
        if (view == null) return;
        view.setFocusable(true);
        view.setFocusableInTouchMode(false);
        view.setOnFocusChangeListener((v, hasFocus) -> {
            float targetScale = hasFocus ? scaleFactor : 1.0f;
            float targetElevation = hasFocus ? 14f : 2f;
            v.animate()
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .translationZ(targetElevation)
                    .setDuration(140)
                    .setInterpolator(new OvershootInterpolator(1.2f))
                    .start();
        });
    }
}
