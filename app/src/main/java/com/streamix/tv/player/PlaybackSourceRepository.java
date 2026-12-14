package com.streamix.tv.player;

import java.util.HashMap;
import java.util.Map;

/**
 * Authorized Playback Source Repository mapping unique content IDs and TV episodes
 * to distinct, authorized open-source high-definition video streaming URLs,
 * using https://samplelib.com/mp4/sample-30s.mp4 as the default reference media source.
 */
public class PlaybackSourceRepository {

    public static final String DEFAULT_REFERENCE_MEDIA_URL = "https://samplelib.com/mp4/sample-30s.mp4";

    private static final Map<String, String> sourceMap = new HashMap<>();

    static {
        // Default reference media source for testing native video playback
        sourceMap.put("dune_2", DEFAULT_REFERENCE_MEDIA_URL);
        sourceMap.put("interstellar", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4");
        sourceMap.put("the_batman", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4");
        sourceMap.put("inception", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4");
        sourceMap.put("blade_runner_2049", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4");
        sourceMap.put("oppenheimer", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackSeeTheWorld.mp4");
        sourceMap.put("arcane", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4");
        sourceMap.put("the_last_of_us", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4");
        sourceMap.put("wednesday", DEFAULT_REFERENCE_MEDIA_URL);
        sourceMap.put("stranger_things", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4");
        sourceMap.put("neon_horizon", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4");
    }

    public static String getStreamUrl(String mediaId) {
        if (mediaId == null) {
            return DEFAULT_REFERENCE_MEDIA_URL;
        }
        if (sourceMap.containsKey(mediaId)) {
            return sourceMap.get(mediaId);
        }
        int hash = Math.abs(mediaId.hashCode() % 5);
        switch (hash) {
            case 0: return DEFAULT_REFERENCE_MEDIA_URL;
            case 1: return "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4";
            case 2: return "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4";
            case 3: return "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4";
            case 4: default: return "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4";
        }
    }
}
