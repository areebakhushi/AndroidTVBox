package com.streamix.tv.player;

public interface PlaybackStateListener {
    void onPlayingChanged(boolean isPlaying);
    void onProgressUpdated(int currentSeconds, int totalSeconds);
    void onTracksChanged(String audioTrack, String subtitleTrack, String speedLabel, String qualityLabel);
}
