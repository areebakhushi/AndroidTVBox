package com.streamix.tv.utils;

import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

/**
 * Loads remote reference artwork with Glide and always falls back cleanly
 * to local Streamix vector/gradient poster drawables when offline.
 */
public final class ImageLoader {

    private ImageLoader() {}

    public static void load(ImageView target, String url, int fallbackResId) {
        if (target == null) return;
        target.setImageResource(fallbackResId);
        if (url != null && !url.isEmpty()) {
            Glide.with(target.getContext())
                    .load(url)
                    .placeholder(fallbackResId)
                    .error(fallbackResId)
                    .transition(DrawableTransitionOptions.withCrossFade(150))
                    .into(target);
        }
    }
}
