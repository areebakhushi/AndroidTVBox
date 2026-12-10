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
import com.streamix.tv.adapters.EpisodeAdapter;
import com.streamix.tv.adapters.MediaPosterAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.Episode;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.utils.ImageLoader;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class TvShowDetailsActivity extends AppCompatActivity {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private MediaItem show;
    private EpisodeAdapter episodeAdapter;
    private TextView btnSeason1, btnSeason2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tv_show_details);

        String mediaId = getIntent().getStringExtra("media_id");
        show = repo.findById(mediaId != null ? mediaId : "arcane");

        ImageView ivBanner = findViewById(R.id.ivShowBanner);
        TextView tvEyebrow = findViewById(R.id.tvShowEyebrow);
        TextView tvTitle = findViewById(R.id.tvShowTitle);
        TextView tvRating = findViewById(R.id.tvShowRating);
        TextView tvMeta = findViewById(R.id.tvShowMeta);
        TextView tvSynopsis = findViewById(R.id.tvShowSynopsis);
        TextView tvPlayCta = findViewById(R.id.tvPlayEpisodeCta);

        tvEyebrow.setText(String.format(Locale.US, "%s • %s • %s",
                show.getDurationOrSeasons().toUpperCase(Locale.US),
                show.getPrimaryGenre().toUpperCase(Locale.US),
                show.getSecondaryGenre().toUpperCase(Locale.US)));
        tvTitle.setText(show.getTitle());
        tvRating.setText(String.format(Locale.US, "%.1f", show.getRating()));
        tvMeta.setText(String.format(Locale.US, "%s • %s", show.getYear(), show.getMaturityRating()));
        tvSynopsis.setText(show.getOverview());

        List<Episode> s1 = show.getSeason1Episodes();
        if (!s1.isEmpty()) {
            tvPlayCta.setText(String.format(Locale.US, "Play S1 E1 • %s", s1.get(0).getTitle()));
        }

        ImageLoader.load(ivBanner, show.getBackdropUrl(), show.getFallbackPosterResId());

        View btnBack = findViewById(R.id.btnBack);
        View btnShowWatchlist = findViewById(R.id.btnShowWatchlist);
        View btnPlayFirst = findViewById(R.id.btnPlayFirstEpisode);
        btnSeason1 = findViewById(R.id.btnSeason1);
        btnSeason2 = findViewById(R.id.btnSeason2);

        TvFocusHelper.attachFocusScale(btnBack, 1.04f);
        TvFocusHelper.attachFocusScale(btnShowWatchlist, 1.04f);
        TvFocusHelper.attachFocusScale(btnPlayFirst, 1.04f);

        btnBack.setOnClickListener(v -> finish());
        btnShowWatchlist.setOnClickListener(v -> {
            repo.toggleWatchlist(show.getId());
            boolean saved = repo.isInWatchlist(show.getId());
            Toast.makeText(this, saved ? "Added to Watchlist" : "Removed from Watchlist", Toast.LENGTH_SHORT).show();
        });
        btnPlayFirst.setOnClickListener(v -> launchPlayer(show.getTitle() + " • S1 E1"));

        RecyclerView rvEpisodes = findViewById(R.id.rvEpisodes);
        rvEpisodes.setLayoutManager(new LinearLayoutManager(this));
        episodeAdapter = new EpisodeAdapter(show.getSeason1Episodes(), episode ->
                launchPlayer(show.getTitle() + " • S" + episode.getSeasonNumber() + " E" + episode.getNumber()));
        rvEpisodes.setAdapter(episodeAdapter);

        btnSeason1.setSelected(true);
        btnSeason1.setOnClickListener(v -> selectSeason(1));
        btnSeason2.setOnClickListener(v -> selectSeason(2));

        RecyclerView rvSimilar = findViewById(R.id.rvSimilarShows);
        rvSimilar.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvSimilar.setAdapter(new MediaPosterAdapter(
                Arrays.asList(repo.findById("the_last_of_us"), repo.findById("stranger_things"), repo.findById("wednesday")),
                item -> {
                    Intent intent = new Intent(this, TvShowDetailsActivity.class);
                    intent.putExtra("media_id", item.getId());
                    startActivity(intent);
                }
        ));

        btnPlayFirst.requestFocus();
    }

    private void selectSeason(int season) {
        btnSeason1.setSelected(season == 1);
        btnSeason2.setSelected(season == 2);
        episodeAdapter.updateEpisodes(season == 1 ? show.getSeason1Episodes() : show.getSeason2Episodes());
    }

    private void launchPlayer(String titleOverride) {
        Intent intent = new Intent(this, VideoPlayerActivity.class);
        intent.putExtra(VideoPlayerActivity.EXTRA_MEDIA_ID, show.getId());
        intent.putExtra(VideoPlayerActivity.EXTRA_TITLE_OVERRIDE, titleOverride);
        intent.putExtra(VideoPlayerActivity.EXTRA_STREAM_URL, "https://samplelib.com/mp4/sample-30s.mp4");
        startActivity(intent);
    }
}
