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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WatchlistAdapter extends RecyclerView.Adapter<WatchlistAdapter.ViewHolder> {

    public interface OnWatchlistActionListener {
        void onWatchClicked(MediaItem item);
        void onRemoveClicked(MediaItem item);
        void onOpenDetails(MediaItem item);
    }

    private final List<MediaItem> items = new ArrayList<>();
    private final OnWatchlistActionListener listener;

    public WatchlistAdapter(List<MediaItem> initial, OnWatchlistActionListener listener) {
        if (initial != null) items.addAll(initial);
        this.listener = listener;
    }

    public void updateItems(List<MediaItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_watchlist_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MediaItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvMeta.setText(String.format(Locale.US, "%s • %s • %.1f",
                item.getYear(), item.getDurationOrSeasons(), item.getRating()));
        ImageLoader.load(holder.ivPoster, item.getPosterUrl(), item.getFallbackPosterResId());

        holder.ivPoster.setOnClickListener(v -> listener.onOpenDetails(item));
        holder.btnWatch.setOnClickListener(v -> listener.onWatchClicked(item));
        holder.btnRemove.setOnClickListener(v -> listener.onRemoveClicked(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivPoster;
        final TextView tvTitle;
        final TextView tvMeta;
        final TextView btnWatch;
        final TextView btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivWatchlistPoster);
            tvTitle = itemView.findViewById(R.id.tvWatchlistTitle);
            tvMeta = itemView.findViewById(R.id.tvWatchlistMeta);
            btnWatch = itemView.findViewById(R.id.btnWatchNowItem);
            btnRemove = itemView.findViewById(R.id.btnRemoveWatchlistItem);
        }
    }
}
