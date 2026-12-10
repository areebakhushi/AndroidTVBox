package com.streamix.tv.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.streamix.tv.R;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.fragments.HomeFragment;
import com.streamix.tv.fragments.MoviesFragment;
import com.streamix.tv.fragments.SearchFragment;
import com.streamix.tv.fragments.TvShowsFragment;
import com.streamix.tv.fragments.WatchlistFragment;
import com.streamix.tv.models.Profile;

public class MainTvActivity extends AppCompatActivity {

    public static final int TAB_HOME = R.id.nav_home;
    public static final int TAB_MOVIES = R.id.nav_movies;
    public static final int TAB_TV_SHOWS = R.id.nav_tv_shows;
    public static final int TAB_SEARCH = R.id.nav_search;
    public static final int TAB_WATCHLIST = R.id.nav_watchlist;

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private BottomNavigationView bottomNavigation;
    private TextView btnProfileTop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_tv);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        btnProfileTop = findViewById(R.id.btnProfileTop);

        btnProfileTop.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_movies) {
                loadFragment(new MoviesFragment());
                return true;
            } else if (id == R.id.nav_tv_shows) {
                loadFragment(new TvShowsFragment());
                return true;
            } else if (id == R.id.nav_search) {
                loadFragment(new SearchFragment());
                return true;
            } else if (id == R.id.nav_watchlist) {
                loadFragment(new WatchlistFragment());
                return true;
            }
            return false;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNavigation.getSelectedItemId() != R.id.nav_home) {
                    bottomNavigation.setSelectedItemId(R.id.nav_home);
                } else {
                    finish();
                }
            }
        });

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Profile active = repo.getActiveProfile();
        btnProfileTop.setText(active.getInitial());
    }

    public void selectTab(int tabId) {
        bottomNavigation.setSelectedItemId(tabId);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
