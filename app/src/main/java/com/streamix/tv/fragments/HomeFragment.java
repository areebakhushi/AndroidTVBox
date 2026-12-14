package com.streamix.tv.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
import com.streamix.tv.adapters.ContinueWatchingAdapter;
import com.streamix.tv.adapters.GenreChipAdapter;
import com.streamix.tv.adapters.MediaPosterAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.GenreFilter;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.utils.ImageLoader;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment implements StreamixRepository.DataLoadedListener {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private MediaPosterAdapter trendingAdapter;
    private MediaPosterAdapter popularTvAdapter;
    private TextView tvHeroWatchlistLabel;
    private ImageView ivHeroWatchlistIcon;
    private MediaItem heroMovie;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        heroMovie = repo.getFeaturedHeroMovie();
        ImageView ivHero = view.findViewById(R.id.ivHeroBackdrop);
        TextView tvTitle = view.findViewById(R.id.tvHeroTitle);
        TextView tvMeta = view.findViewById(R.id.tvHeroMeta);
        TextView tvSynopsis = view.findViewById(R.id.tvHeroSynopsis);
        View btnWatch = view.findViewById(R.id.btnHeroWatch);
        View btnWatchlist = view.findViewById(R.id.btnHeroWatchlist);
        tvHeroWatchlistLabel = view.findViewById(R.id.tvHeroWatchlistLabel);
        ivHeroWatchlistIcon = view.findViewById(R.id.ivHeroWatchlistIcon);

        if (heroMovie != null) {
            tvTitle.setText(heroMovie.getTitle());
            tvMeta.setText(String.format("%s • %s • 4K", heroMovie.getYear(), heroMovie.getDurationOrSeasons()));
            tvSynopsis.setText(heroMovie.getOverview());
            ImageLoader.load(ivHero, heroMovie.getBackdropUrl(), heroMovie.getFallbackPosterResId());
        }
        refreshWatchlistButton();

        TvFocusHelper.attachFocusScale(btnWatch, 1.04f);
        TvFocusHelper.attachFocusScale(btnWatchlist, 1.04f);

        btnWatch.setOnClickListener(v -> {
            if (heroMovie != null) {
                Intent intent = new Intent(requireContext(), VideoPlayerActivity.class);
                intent.putExtra(VideoPlayerActivity.EXTRA_MEDIA_ID, heroMovie.getId());
                startActivity(intent);
            }
        });

        btnWatchlist.setOnClickListener(v -> {
            if (heroMovie != null) {
                repo.toggleWatchlist(heroMovie.getId());
                refreshWatchlistButton();
            }
        });

        // Browse by Genre
        RecyclerView rvGenres = view.findViewById(R.id.rvGenres);
        rvGenres.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        List<GenreFilter> genres = Arrays.asList(
                new GenreFilter("Action", "Action"),
                new GenreFilter("Sci-Fi", "Sci-Fi"),
                new GenreFilter("Comedy", "Comedy"),
                new GenreFilter("Horror", "Horror")
        );
        rvGenres.setAdapter(new GenreChipAdapter(genres, "Action", filter -> filterTrendingByGenre(filter.getLabel())));

        // Continue Watching
        RecyclerView rvContinue = view.findViewById(R.id.rvContinueWatching);
        rvContinue.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvContinue.setAdapter(new ContinueWatchingAdapter(repo.getContinueWatching(), item -> {
            Intent intent = new Intent(requireContext(), VideoPlayerActivity.class);
            intent.putExtra(VideoPlayerActivity.EXTRA_MEDIA_ID, item.getId());
            startActivity(intent);
        }));

        // Trending Movies
        RecyclerView rvTrending = view.findViewById(R.id.rvTrendingMovies);
        rvTrending.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        trendingAdapter = new MediaPosterAdapter(repo.getTrendingMovies(), this::openDetails);
        rvTrending.setAdapter(trendingAdapter);

        // Popular TV Shows
        RecyclerView rvShows = view.findViewById(R.id.rvPopularTvShows);
        rvShows.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        popularTvAdapter = new MediaPosterAdapter(repo.getPopularTvShows(), this::openDetails);
        rvShows.setAdapter(popularTvAdapter);

        // See All links
        view.findViewById(R.id.btnSeeAllGenres).setOnClickListener(v -> navigateTab(MainTvActivity.TAB_MOVIES));
        view.findViewById(R.id.btnSeeAllMovies).setOnClickListener(v -> navigateTab(MainTvActivity.TAB_MOVIES));
        view.findViewById(R.id.btnSeeAllTv).setOnClickListener(v -> navigateTab(MainTvActivity.TAB_TV_SHOWS));
    }

    @Override
    public void onStart() {
        super.onStart();
        repo.addDataLoadedListener(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        repo.removeDataLoadedListener(this);
    }

    @Override
    public void onDataLoaded() {
        if (isAdded() && getView() != null) {
            if (trendingAdapter != null) {
                trendingAdapter.updateItems(repo.getTrendingMovies());
            }
            if (popularTvAdapter != null) {
                popularTvAdapter.updateItems(repo.getPopularTvShows());
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshWatchlistButton();
    }

    private void refreshWatchlistButton() {
        if (tvHeroWatchlistLabel != null && heroMovie != null) {
            boolean inWatchlist = repo.isInWatchlist(heroMovie.getId());
            tvHeroWatchlistLabel.setText(inWatchlist ? R.string.in_watchlist : R.string.watchlist);
            if (ivHeroWatchlistIcon != null) {
                ivHeroWatchlistIcon.setImageResource(inWatchlist ? R.drawable.ic_bookmark : R.drawable.ic_add);
            }
        }
    }

    private void filterTrendingByGenre(String genre) {
        List<MediaItem> filtered = new ArrayList<>();
        for (MediaItem m : repo.getAllMovies()) {
            if (m.getGenres().contains(genre)) {
                filtered.add(m);
            }
        }
        if (filtered.isEmpty()) {
            filtered.addAll(repo.getTrendingMovies());
        }
        trendingAdapter.updateItems(filtered);
    }

    private void openDetails(MediaItem itemN) {
        Class<?> target = itemN.getType() == MediaItem.MediaType.TV_SHOW
                ? TvShowDetailsActivity.class : MovieDetailsActivity.class;
        Intent intent = new Intent(requireContext(), target);
        intent.putExtra("media_id", itemN.getId());
        startActivity(intent);
    }

    private void navigateTab(int tabId) {
        if (getActivity() instanceof MainTvActivity) {
            ((MainTvActivity) getActivity()).selectTab(tabId);
        }
    }
}
