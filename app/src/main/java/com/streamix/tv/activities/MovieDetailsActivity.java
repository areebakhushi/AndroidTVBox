package com.streamix.tv.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.adapters.CastAdapter;
import com.streamix.tv.adapters.MediaPosterAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.utils.ImageLoader;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.Arrays;
import java.util.Locale;

public class MovieDetailsActivity extends AppCompatActivity {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private MediaItem movie;
    private TextView tvWatchlistBtnLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        String mediaId = getIntent().getStringExtra("media_id");
        movie = repo.findById(mediaId != null ? mediaId : "dune_2");

        ImageView ivBackdrop = findViewById(R.id.ivBackdrop);
        ImageView ivPoster = findViewById(R.id.ivPoster);
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvRating = findViewById(R.id.tvRating);
        TextView tvMeta = findViewById(R.id.tvMeta);
        TextView tvGenre1 = findViewById(R.id.tvGenre1);
        TextView tvGenre2 = findViewById(R.id.tvGenre2);
        TextView tvQualityBadge = findViewById(R.id.tvQualityBadge);
        TextView tvOverview = findViewById(R.id.tvOverview);
        tvWatchlistBtnLabel = findViewById(R.id.tvWatchlistBtnLabel);

        tvTitle.setText(movie.getTitle());
        tvRating.setText(String.format(Locale.US, "%.1f", movie.getRating()));
        tvMeta.setText(String.format(Locale.US, "%s • %s • %s",
                movie.getYear(), movie.getDurationOrSeasons(), movie.getMaturityRating()));
        tvGenre1.setText(movie.getPrimaryGenre());
        tvGenre2.setText(movie.getSecondaryGenre());
        tvQualityBadge.setText(movie.getQualityBadge());
        tvOverview.setText(movie.getOverview());

        ImageLoader.load(ivBackdrop, movie.getBackdropUrl(), movie.getFallbackPosterResId());
        ImageLoader.load(ivPoster, movie.getPosterUrl(), movie.getFallbackPosterResId());

        View btnBack = findViewById(R.id.btnBack);
        View btnShare = findViewById(R.id.btnShare);
        View btnPlay = findViewById(R.id.btnPlayMovie);
        View btnWatchlist = findViewById(R.id.btnToggleWatchlist);

        TvFocusHelper.attachFocusScale(btnBack, 1.04f);
        TvFocusHelper.attachFocusScale(btnShare, 1.04f);
        TvFocusHelper.attachFocusScale(btnPlay, 1.04f);
        TvFocusHelper.attachFocusScale(btnWatchlist, 1.04f);

        btnBack.setOnClickListener(v -> finish());
        btnShare.setOnClickListener(v ->
                Toast.makeText(this, "Share link copied for " + movie.getTitle(), Toast.LENGTH_SHORT).show()
        );
        btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra(VideoPlayerActivity.EXTRA_MEDIA_ID, movie.getId());
            intent.putExtra(VideoPlayerActivity.EXTRA_STREAM_URL, "https://samplelib.com/mp4/sample-30s.mp4");
            startActivity(intent);
        });
        btnWatchlist.setOnClickListener(v -> {
            repo.toggleWatchlist(movie.getId());
            refreshWatchlistText();
        });
        refreshWatchlistText();

        RecyclerView rvCast = findViewById(R.id.rvCast);
        rvCast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCast.setAdapter(new CastAdapter(movie.getCast()));

        RecyclerView rvSimilar = findViewById(R.id.rvSimilarMovies);
        rvSimilar.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvSimilar.setAdapter(new MediaPosterAdapter(
                Arrays.asList(repo.findById("interstellar"), repo.findById("blade_runner_2049"), repo.findById("inception")),
                item -> {
                    Intent intent = new Intent(this, MovieDetailsActivity.class);
                    intent.putExtra("media_id", item.getId());
                    startActivity(intent);
                }
        ));

        btnPlay.requestFocus();
    }

    private void refreshWatchlistText() {
        tvWatchlistBtnLabel.setText(repo.isInWatchlist(movie.getId()) ? R.string.in_watchlist : R.string.watchlist);
    }
}
