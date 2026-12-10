package com.streamix.tv.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.utils.ImageLoader;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MediaPosterAdapter extends RecyclerView.Adapter<MediaPosterAdapter.PosterViewHolder> {

    public interface OnMediaClickListener {
        void onMediaClicked(MediaItem item);
    }

    private final List<MediaItem> items = new ArrayList<>();
    private final OnMediaClickListener listener;

    public MediaPosterAdapter(List<MediaItem> initialItems, OnMediaClickListener listener) {
        if (initialItems != null) {
            items.addAll(initialItems);
        }
        this.listener = listener;
    }

    public void updateItems(List<MediaItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PosterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_poster_card, parent, false);
        TvFocusHelper.attachFocusScale(view);
        return new PosterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PosterViewHolder holder, int position) {
        MediaItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvSubtitle.setText(String.format(Locale.US, "%s • %.1f", item.getYear(), item.getRating()));
        ImageLoader.load(holder.ivPoster, item.getPosterUrl(), item.getFallbackPosterResId());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onMediaClicked(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class PosterViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivPoster;
        final TextView tvTitle;
        final TextView tvSubtitle;

        PosterViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
        }
    }
}
