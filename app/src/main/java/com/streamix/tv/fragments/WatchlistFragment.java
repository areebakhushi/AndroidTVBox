package com.streamix.tv.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.activities.MainTvActivity;
import com.streamix.tv.activities.MovieDetailsActivity;
import com.streamix.tv.activities.TvShowDetailsActivity;
import com.streamix.tv.activities.VideoPlayerActivity;
import com.streamix.tv.adapters.WatchlistAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.MediaItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WatchlistFragment extends Fragment {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private TextView tabMovies;
    private TextView tabTvShows;
    private TextView tvSavedCount;
    private RecyclerView rvWatchlist;
    private View emptyState;
    private TextView tvEmptyTitle;
    private TextView tvEmptyDesc;
    private TextView btnEmptyBrowse;
    private WatchlistAdapter adapter;
    private MediaItem.MediaType selectedType = MediaItem.MediaType.MOVIE;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_watchlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tabMovies = view.findViewById(R.id.tabMovies);
        tabTvShows = view.findViewById(R.id.tabTvShows);
        tvSavedCount = view.findViewById(R.id.tvSavedCount);
        rvWatchlist = view.findViewById(R.id.rvWatchlist);
        emptyState = view.findViewById(R.id.watchlistEmptyState);
        tvEmptyTitle = view.findViewById(R.id.tvEmptyTitle);
        tvEmptyDesc = view.findViewById(R.id.tvEmptyDesc);
        btnEmptyBrowse = view.findViewById(R.id.btnEmptyBrowse);

        rvWatchlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new WatchlistAdapter(new ArrayList<>(), new WatchlistAdapter.OnWatchlistActionListener() {
            @Override
            public void onWatchClicked(MediaItem item) {
                Intent intent = new Intent(requireContext(), VideoPlayerActivity.class);
                intent.putExtra(VideoPlayerActivity.EXTRA_MEDIA_ID, item.getId());
                startActivity(intent);
            }

            @Override
            public void onRemoveClicked(MediaItem item) {
                repo.removeFromWatchlist(item.getId());
                refreshUI();
            }

            @Override
            public void onOpenDetails(MediaItem item) {
                Class<?> target = item.getType() == MediaItem.MediaType.TV_SHOW
                        ? TvShowDetailsActivity.class : MovieDetailsActivity.class;
                Intent intent = new Intent(requireContext(), target);
                intent.putExtra("media_id", item.getId());
                startActivity(intent);
            }
        });
        rvWatchlist.setAdapter(adapter);

        tabMovies.setOnClickListener(v -> {
            selectedType = MediaItem.MediaType.MOVIE;
            refreshUI();
        });
        tabTvShows.setOnClickListener(v -> {
            selectedType = MediaItem.MediaType.TV_SHOW;
            refreshUI();
        });
        btnEmptyBrowse.setOnClickListener(v -> {
            if (getActivity() instanceof MainTvActivity) {
                int target = selectedType == MediaItem.MediaType.MOVIE
                        ? MainTvActivity.TAB_MOVIES : MainTvActivity.TAB_TV_SHOWS;
                ((MainTvActivity) getActivity()).selectTab(target);
            }
        });

        refreshUI();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshUI();
    }

    private void refreshUI() {
        List<MediaItem> movies = repo.getWatchlist(MediaItem.MediaType.MOVIE);
        List<MediaItem> shows = repo.getWatchlist(MediaItem.MediaType.TV_SHOW);
        tabMovies.setText(String.format(Locale.US, "Movies (%d)", movies.size()));
        tabTvShows.setText(String.format(Locale.US, "TV Shows (%d)", shows.size()));
        tvSavedCount.setText(String.format(Locale.US, "%d saved", repo.getTotalWatchlistCount()));

        boolean showingMovies = selectedType == MediaItem.MediaType.MOVIE;
        tabMovies.setSelected(showingMovies);
        tabTvShows.setSelected(!showingMovies);

        List<MediaItem> activeList = showingMovies ? movies : shows;
        adapter.updateItems(activeList);

        if (activeList.isEmpty()) {
            rvWatchlist.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
            tvEmptyTitle.setText(showingMovies ? R.string.empty_movies_title : R.string.empty_shows_title);
            tvEmptyDesc.setText(showingMovies ? R.string.empty_movies_desc : R.string.empty_shows_desc);
            btnEmptyBrowse.setText(showingMovies ? R.string.browse_movies : R.string.browse_tv_shows);
        } else {
            rvWatchlist.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }
}
