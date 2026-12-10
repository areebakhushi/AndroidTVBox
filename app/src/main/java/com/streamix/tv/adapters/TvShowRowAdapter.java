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

import java.util.List;
import java.util.Locale;

public class TvShowRowAdapter extends RecyclerView.Adapter<TvShowRowAdapter.RowViewHolder> {

    public interface OnShowClickListener {
        void onShowClicked(MediaItem item);
    }

    private final List<MediaItem> shows;
    private final OnShowClickListener listener;

    public TvShowRowAdapter(List<MediaItem> shows, OnShowClickListener listener) {
        this.shows = shows;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tv_show_row_card, parent, false);
        TvFocusHelper.attachFocusScale(view, 1.02f);
        return new RowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RowViewHolder holder, int position) {
        MediaItem show = shows.get(position);
        holder.tvTitle.setText(show.getTitle());
        holder.tvMeta.setText(String.format(Locale.US, "%s • %s • %s",
                show.getYear(), show.getDurationOrSeasons(), show.getPrimaryGenre()));
        holder.tvRating.setText(String.format(Locale.US, "%.1f", show.getRating()));
        ImageLoader.load(holder.ivPoster, show.getPosterUrl(), show.getFallbackPosterResId());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onShowClicked(show);
        });
    }

    @Override
    public int getItemCount() {
        return shows.size();
    }

    static class RowViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivPoster;
        final TextView tvTitle;
        final TextView tvMeta;
        final TextView tvRating;

        RowViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivRowPoster);
            tvTitle = itemView.findViewById(R.id.tvRowTitle);
            tvMeta = itemView.findViewById(R.id.tvRowMeta);
            tvRating = itemView.findViewById(R.id.tvRowRating);
        }
    }
}
