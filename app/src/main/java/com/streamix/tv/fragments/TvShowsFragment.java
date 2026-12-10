package com.streamix.tv.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.activities.TvShowDetailsActivity;
import com.streamix.tv.adapters.MediaPosterAdapter;
import com.streamix.tv.adapters.TvShowRowAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.utils.ImageLoader;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.Arrays;

public class TvShowsFragment extends Fragment {

    private final StreamixRepository repo = StreamixRepository.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tv_shows, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MediaItem arcane = repo.getFeaturedTvShow();
        View featuredCard = view.findViewById(R.id.cardFeaturedSeries);
        ImageView ivFeatured = view.findViewById(R.id.ivFeaturedSeries);
        ImageLoader.load(ivFeatured, arcane.getBackdropUrl(), arcane.getFallbackPosterResId());
        TvFocusHelper.attachFocusScale(featuredCard, 1.02f);
        featuredCard.setOnClickListener(v -> openShowDetails(arcane));

        RecyclerView rvPopular = view.findViewById(R.id.rvPopularSeries);
        rvPopular.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvPopular.setAdapter(new MediaPosterAdapter(
                Arrays.asList(repo.findById("the_last_of_us"), repo.findById("wednesday"), repo.findById("arcane")),
                this::openShowDetails));

        RecyclerView rvTopRated = view.findViewById(R.id.rvTopRatedSeries);
        rvTopRated.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTopRated.setAdapter(new TvShowRowAdapter(
                Arrays.asList(repo.findById("stranger_things"), repo.findById("neon_horizon")),
                this::openShowDetails));
    }

    private void openShowDetails(MediaItem item) {
        Intent intent = new Intent(requireContext(), TvShowDetailsActivity.class);
        intent.putExtra("media_id", item.getId());
        startActivity(intent);
    }
}
