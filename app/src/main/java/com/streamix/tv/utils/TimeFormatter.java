package com.streamix.tv.utils;

import java.util.Locale;

public final class TimeFormatter {

    private TimeFormatter() {}

    public static String formatSeconds(int totalSeconds) {
        int clamped = Math.max(0, totalSeconds);
        int hours = clamped / 3600;
        int minutes = (clamped % 3600) / 60;
        int seconds = clamped % 60;
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds);
    }
}
