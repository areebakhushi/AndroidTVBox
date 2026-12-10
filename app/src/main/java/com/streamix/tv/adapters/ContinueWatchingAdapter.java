package com.streamix.tv.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.utils.ImageLoader;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.List;

public class ContinueWatchingAdapter extends RecyclerView.Adapter<ContinueWatchingAdapter.ViewHolder> {

    public interface OnContinueClickListener {
        void onContinueClicked(MediaItem item);
    }

    private final List<MediaItem> items;
    private final OnContinueClickListener listener;

    public ContinueWatchingAdapter(List<MediaItem> items, OnContinueClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_continue_watching_card, parent, false);
        TvFocusHelper.attachFocusScale(view);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MediaItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvRemaining.setText(item.getRemainingText());
        holder.progressBar.setProgress(item.getProgressPercent());
        ImageLoader.load(holder.ivBackdrop, item.getBackdropUrl(), item.getFallbackPosterResId());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onContinueClicked(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivBackdrop;
        final ProgressBar progressBar;
        final TextView tvTitle;
        final TextView tvRemaining;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBackdrop = itemView.findViewById(R.id.ivBackdrop);
            progressBar = itemView.findViewById(R.id.progressRemaining);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRemaining = itemView.findViewById(R.id.tvRemaining);
        }
    }
}
