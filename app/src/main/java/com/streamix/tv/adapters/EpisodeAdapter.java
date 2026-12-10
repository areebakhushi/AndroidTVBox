package com.streamix.tv.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.models.Episode;
import com.streamix.tv.utils.ImageLoader;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EpisodeAdapter extends RecyclerView.Adapter<EpisodeAdapter.EpisodeViewHolder> {

    public interface OnEpisodeClickListener {
        void onEpisodeClicked(Episode episode);
    }

    private final List<Episode> episodes = new ArrayList<>();
    private final OnEpisodeClickListener listener;

    public EpisodeAdapter(List<Episode> initial, OnEpisodeClickListener listener) {
        if (initial != null) episodes.addAll(initial);
        this.listener = listener;
    }

    public void updateEpisodes(List<Episode> newEpisodes) {
        episodes.clear();
        if (newEpisodes != null) episodes.addAll(newEpisodes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EpisodeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_episode_card, parent, false);
        TvFocusHelper.attachFocusScale(view, 1.02f);
        return new EpisodeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EpisodeViewHolder holder, int position) {
        Episode episode = episodes.get(position);
        holder.tvTitle.setText(String.format(Locale.US, "%d. %s", episode.getNumber(), episode.getTitle()));
        holder.tvMeta.setText(String.format(Locale.US, "%s • %s", episode.getDuration(), episode.getQuality()));
        ImageLoader.load(holder.ivThumb, episode.getThumbnailUrl(), episode.getFallbackThumbResId());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEpisodeClicked(episode);
        });
    }

    @Override
    public int getItemCount() {
        return episodes.size();
    }

    static class EpisodeViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivThumb;
        final TextView tvTitle;
        final TextView tvMeta;

        EpisodeViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivEpisodeThumb);
            tvTitle = itemView.findViewById(R.id.tvEpisodeTitle);
            tvMeta = itemView.findViewById(R.id.tvEpisodeMeta);
        }
    }
}
