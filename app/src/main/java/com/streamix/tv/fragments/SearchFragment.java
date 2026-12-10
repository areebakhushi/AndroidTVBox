package com.streamix.tv.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.activities.MovieDetailsActivity;
import com.streamix.tv.activities.TvShowDetailsActivity;
import com.streamix.tv.adapters.GenreChipAdapter;
import com.streamix.tv.adapters.MediaPosterAdapter;
import com.streamix.tv.adapters.RecentSearchAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.GenreFilter;
import com.streamix.tv.models.MediaItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class SearchFragment extends Fragment {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private EditText etSearch;
    private View btnClearInput;
    private View recentSection;
    private View emptyState;
    private TextView tvResultsHeading;
    private TextView tvResultCount;
    private RecentSearchAdapter recentAdapter;
    private MediaPosterAdapter resultsAdapter;
    private String activeFilter = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etSearch = view.findViewById(R.id.etSearchQuery);
        btnClearInput = view.findViewById(R.id.btnClearSearchInput);
        recentSection = view.findViewById(R.id.recentSearchSection);
        emptyState = view.findViewById(R.id.searchEmptyState);
        tvResultsHeading = view.findViewById(R.id.tvResultsHeading);
        tvResultCount = view.findViewById(R.id.tvResultCount);

        RecyclerView rvRecent = view.findViewById(R.id.rvRecentSearches);
        rvRecent.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        recentAdapter = new RecentSearchAdapter(repo.getRecentSearches(), new RecentSearchAdapter.OnRecentSearchListener() {
            @Override
            public void onSelectQuery(String query) {
                etSearch.setText(query);
                etSearch.setSelection(query.length());
            }

            @Override
            public void onRemoveQuery(String query) {
                repo.removeRecentSearch(query);
                refreshRecentSearches();
            }
        });
        rvRecent.setAdapter(recentAdapter);

        view.findViewById(R.id.btnClearRecent).setOnClickListener(v -> {
            repo.clearRecentSearches();
            refreshRecentSearches();
        });

        RecyclerView rvFilters = view.findViewById(R.id.rvSearchFilters);
        rvFilters.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        List<GenreFilter> filters = Arrays.asList(
                new GenreFilter("All", "All"),
                new GenreFilter("8.0+ Rated", "8.0+ Rated"),
                new GenreFilter("Sci-Fi", "Sci-Fi"),
                new GenreFilter("4K HDR", "4K HDR")
        );
        rvFilters.setAdapter(new GenreChipAdapter(filters, "All", filter -> {
            activeFilter = "All".equals(filter.getLabel()) ? "" : filter.getLabel();
            runSearch();
        }));

        RecyclerView rvResults = view.findViewById(R.id.rvSearchResults);
        rvResults.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        resultsAdapter = new MediaPosterAdapter(new ArrayList<>(), this::openDetails);
        rvResults.setAdapter(resultsAdapter);

        btnClearInput.setOnClickListener(v -> etSearch.setText(""));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnClearInput.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                runSearch();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                String q = etSearch.getText().toString().trim();
                if (!q.isEmpty()) {
                    repo.addRecentSearch(q);
                    refreshRecentSearches();
                }
                runSearch();
                return true;
            }
            return false;
        });

        refreshRecentSearches();
        runSearch();
    }

    private void refreshRecentSearches() {
        List<String> recent = repo.getRecentSearches();
        recentAdapter.updateQueries(recent);
        recentSection.setVisibility(recent.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void runSearch() {
        String query = etSearch.getText().toString();
        String trimmed = query != null ? query.trim() : "";
        if (!trimmed.isEmpty() && trimmed.length() >= 2) {
            repo.addRecentSearch(trimmed);
            refreshRecentSearches();
        }
        List<MediaItem> matches = repo.searchCatalog(query, activeFilter);
        resultsAdapter.updateItems(matches);

        boolean hasQueryOrFilter = !trimmed.isEmpty() || !activeFilter.isEmpty();
        tvResultsHeading.setText(hasQueryOrFilter ? R.string.search_results : R.string.popular_searches);
        tvResultCount.setText(String.format(Locale.US, "%d titles", matches.size()));
        emptyState.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openDetails(MediaItem item) {
        Class<?> target = item.getType() == MediaItem.MediaType.TV_SHOW
                ? TvShowDetailsActivity.class : MovieDetailsActivity.class;
        Intent intent = new Intent(requireContext(), target);
        intent.putExtra("media_id", item.getId());
        startActivity(intent);
    }
}
