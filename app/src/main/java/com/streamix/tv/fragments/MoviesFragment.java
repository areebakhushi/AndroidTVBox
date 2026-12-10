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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.activities.MovieDetailsActivity;
import com.streamix.tv.adapters.GenreChipAdapter;
import com.streamix.tv.adapters.MediaPosterAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.GenreFilter;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MoviesFragment extends Fragment {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private MediaPosterAdapter popularAdapter;
    private MediaPosterAdapter topRatedAdapter;
    private TextView tvSortMode;
    private TextView tvMovieCount;
    private String selectedGenre = "All";
    private boolean sortByTopRated = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_movies, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvSortMode = view.findViewById(R.id.tvSortMode);
        tvMovieCount = view.findViewById(R.id.tvMovieCount);
        View btnSort = view.findViewById(R.id.btnSortMovies);
        TvFocusHelper.attachFocusScale(btnSort, 1.04f);

        btnSort.setOnClickListener(v -> {
            sortByTopRated = !sortByTopRated;
            tvSortMode.setText(sortByTopRated ? "Top Rated" : "Newest");
            applyFilterAndSort();
        });

        RecyclerView rvGenres = view.findViewById(R.id.rvMovieGenres);
        rvGenres.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        List<GenreFilter> filters = Arrays.asList(
                new GenreFilter("All", "All"),
                new GenreFilter("Sci-Fi", "Sci-Fi"),
                new GenreFilter("Action", "Action"),
                new GenreFilter("Drama", "Drama"),
                new GenreFilter("Thriller", "Thriller")
        );
        rvGenres.setAdapter(new GenreChipAdapter(filters, "All", filter -> {
            selectedGenre = filter.getLabel();
            applyFilterAndSort();
        }));

        RecyclerView rvPopular = view.findViewById(R.id.rvPopularMovies);
        rvPopular.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        popularAdapter = new MediaPosterAdapter(new ArrayList<>(), this::openMovieDetails);
        rvPopular.setAdapter(popularAdapter);

        RecyclerView rvTopRated = view.findViewById(R.id.rvTopRatedMovies);
        rvTopRated.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        topRatedAdapter = new MediaPosterAdapter(new ArrayList<>(), this::openMovieDetails);
        rvTopRated.setAdapter(topRatedAdapter);

        applyFilterAndSort();
    }

    private void applyFilterAndSort() {
        List<MediaItem> filtered = new ArrayList<>();
        for (MediaItem item : repo.getAllMovies()) {
            if ("All".equals(selectedGenre) || item.getGenres().contains(selectedGenre)) {
                filtered.add(item);
            }
        }
        if (sortByTopRated) {
            Collections.sort(filtered, (a, b) -> Double.compare(b.getRating(), a.getRating()));
        } else {
            Collections.sort(filtered, Comparator.comparing(MediaItem::getYear).reversed());
        }
        popularAdapter.updateItems(filtered);
        topRatedAdapter.updateItems(Arrays.asList(repo.findById("oppenheimer"), repo.findById("dune_2")));
        tvMovieCount.setText(String.format(Locale.US, "%d titles", filtered.size()));
    }

    private void openMovieDetails(MediaItem item) {
        Intent intent = new Intent(requireContext(), MovieDetailsActivity.class);
        intent.putExtra("media_id", item.getId());
        startActivity(intent);
    }
}
