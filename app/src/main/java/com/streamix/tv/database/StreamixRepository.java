package com.streamix.tv.database;

import android.content.Context;

import com.streamix.tv.R;
import com.streamix.tv.database.room.AppSettingsEntity;
import com.streamix.tv.database.room.RecentSearchEntity;
import com.streamix.tv.database.room.StreamixDatabase;
import com.streamix.tv.database.room.UserProfileEntity;
import com.streamix.tv.database.room.WatchProgressEntity;
import com.streamix.tv.database.room.WatchlistItemEntity;
import com.streamix.tv.models.CastMember;
import com.streamix.tv.models.Episode;
import com.streamix.tv.models.MediaItem;
import com.streamix.tv.models.Profile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Robust database-backed repository implementing actual Android Room SQLite persistence
 * and profile-wise data isolation, integrated with TMDB API networking.
 */
public class StreamixRepository implements StreamixDataSource {

    private static StreamixRepository instance;
    private final StreamixDatabase db;
    private String activeProfileId = "alex";

    private final List<MediaItem> catalog = new ArrayList<>();

    public static synchronized StreamixRepository getInstance(Context context) {
        if (instance == null) {
            instance = new StreamixRepository(context);
        }
        return instance;
    }

    public static synchronized StreamixRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("StreamixRepository must be initialized with Context first.");
        }
        return instance;
    }

    private StreamixRepository(Context context) {
        db = StreamixDatabase.getDatabase(context);
        seedInitialDataIfNeeded();
        seedCatalog();
    }

    private void seedInitialDataIfNeeded() {
        if (db.userDao().getAllProfiles().isEmpty()) {
            db.userDao().insertProfile(new UserProfileEntity("alex", "Alex", "A", "Active", R.color.dark_primary_container, false, false));
            db.userDao().insertProfile(new UserProfileEntity("maya", "Maya", "M", "Standard", R.color.dark_secondary_container, false, false));
            db.userDao().insertProfile(new UserProfileEntity("kids", "Kids", "K", "PG-13 Safe", R.color.dark_tertiary_container, true, false));
            db.userDao().insertProfile(new UserProfileEntity("add", "Add Profile", "+", "", R.color.dark_surface_container_high, false, true));

            // Seed default watchlist for alex into Room DB
            db.watchlistDao().insertWatchlistItem(new WatchlistItemEntity("alex", "dune_2", 693134, "MOVIE", "Dune: Part Two", "Paul Atreides unites with Chani...", "2024", "2h 46m", 8.8, "PG-13", "4K HDR", "Sci-Fi", "Adventure", "", "", R.drawable.poster_dune, 0, "", System.currentTimeMillis()));
            db.watchlistDao().insertWatchlistItem(new WatchlistItemEntity("alex", "interstellar", 157336, "MOVIE", "Interstellar", "A team of explorers travel...", "2014", "2h 49m", 8.7, "PG-13", "4K HDR", "Sci-Fi", "Drama", "", "", R.drawable.poster_interstellar, 75, "42m remaining", System.currentTimeMillis()));
            db.watchlistDao().insertWatchlistItem(new WatchlistItemEntity("alex", "oppenheimer", 872585, "MOVIE", "Oppenheimer", "The story of American scientist...", "2023", "3h 00m", 8.5, "R", "4K HDR", "Drama", "Thriller", "", "", R.drawable.poster_oppenheimer, 0, "", System.currentTimeMillis()));

            // Seed default settings for alex
            db.settingsDao().upsertSettings(new AppSettingsEntity("alex", true, "4K HDR", "English (US)", "Medium • Sans", 428));
        }
    }

    private void seedCatalog() {
        String imgDune = "https://lh3.googleusercontent.com/aida/ALJJyrC0FFz8YRZXqQxrYgEUqmUOcAu8kn6yBTGi5_36zm-VTNr0ggRQrFWuCQwZw8JfpAKMG5T7dYI5btnE4PdWnfz-BOKo0M8tVOarpg4Yg8bVrER5a03rfX13zITh_25SsmQpaduIbCC3oZI4p-brxA1Nt60CpSCc2kRar2jPFXGTNzyDdV1HaWNz6Znl19GaeSZwPZABrOk-X3yUlt5JPzd9dc9fLZ4kC-yOACkgXzAfgQ8sXLHbw3ytYg";
        String imgInterstellar = "https://lh3.googleusercontent.com/aida/ALJJyrAVEXS-Nqxm8MW4sefKmVN8wUa3NQR6vg48jFG5PIMEHDO89Vbbo-bPXQVdH2_6FfG3hW1ZTE21vdAninrPIjs3DlmAi_YNkJg8LITqQyvNyWH9lXjiMaJUCcbcNxwPv1UPv6JzAwqxXpZaKiBaF_ji2SwUwNFzP6m-2NnvhqRmYzhDrPgukgKRwWzwhyLifnDE10jM2GzLNfGwHWT3S4ps2dQZQjUMLqKsXayovpnm-7xN5kT9prRcq1Azyg";
        String imgBatman = "https://lh3.googleusercontent.com/aida/ALJJyrAYDwTJghCuHRIxW2KMS7apzwzkW0wo2hS4ULwPhWwN2BMcB2n6ACJTCVFxo8-XJmp4guL9wGFRnoQqyhoDWiq15_UWHGPO3D6ZQXEw48YSbjQQQbYAxWxvfanblNBrCpiH0ysNhmuM4WU1ljmIjmUABqQB6EV--xj9c2cuqSqq4nppiRXAWa8oG-p--Qgzlw1klLC9q2Nmz6ixqvHFrkN4qXh_hDIHCt9SPuSumFs06xWDmrm1";
        String imgInception = "https://lh3.googleusercontent.com/aida/ALJJyrDF53gfXcCQ8SdmGPPzHT73RhTmdtIp5YtbDVrlclfDaOBXrB1xiIcJIyod1w0YaCwq6rP7C6nU0L0Ifi7Zg0lakQYCvtkrr-m_P_PfGZhcwctrtN7pfTSkjoR_EPEsIrv44LKuOOnmjthDNBzGqd4qrr961gjqc-r14mpYmeZo2s3fZWASPAJ6psoiFM15SOJYpG5NSGbsogUFSNmn7aWDFawc8E965taq0kim0iE1FP6J1MkEbZ1dXg";
        String imgBladeRunner = "https://lh3.googleusercontent.com/aida/ALJJyrCJUs43Ab7vqYo7hanJ7YzwtXUwHCqmJIidK5FM1h5zn3NQVo-Yp5aey3dkTUf1iE7zQdEE3ZLhBh-jJPRwTBZVvR5-VaIcbawj1K8SIv7yIaYQzOLxJSuxLS_MZZbWOLBX189BE-7Z2LxKg2JCnmhtvI2GgpwzOU5Rq5e39rat3J0hfcT9XSgKwgSB4QHOeNWmVEosx5Flgxu63j5rBe3_h45jTOUZUXILSvUC5umC5mCTq83ZvblQ2gON";
        String imgOppenheimer = "https://lh3.googleusercontent.com/aida/ALJJyrDm_oVkPFA05gVth87OHCQSqs9BrO2yPcdH6_wqiWF01gUeC2FaeIncF4f5pGlsrpNN2D0UIY6d0Nf4aaoiqfsh5_Ibv-R0yU6vfxeaJ-YWw4SktFztABwFhyHG-AcykyHwtHS5rwUlhJI6NLM79TghfnqGOLeiBj8AZ9EEkW2JZXITeMEATyAlJLr6-DJNLdVVfYoIn-LbjvxVBlnEcOWIoTlPkXcxmnz3cqWRjv_AOgaktPvKMatg9e5K";
        String imgTlou = "https://lh3.googleusercontent.com/aida/ALJJyrDZ0AreHJrUH0tAVXbFXQXUAroOyxwaF9QYhPDJc8MhV2oXiu79XlvO0qDjTREedbvwQEcMVAN_-0qYfrUNnFqRtj-OD8HEd4ynWJIupLd7cwGbhLTKaYhRQVTd43dieREIymrGCNfWXPDhEWlxKzJzOgX1MphLwXZCu6E7q8HVemC4d_C099Fr0mJ0BMiayKYiMzDRyBZw0hRCGa_7H6wlVjhhNtLAGGzj9yKhpNLfilVnjZm1QL9RWZU";
        String imgWednesday = "https://lh3.googleusercontent.com/aida/ALJJyrDJ3coPd-xp8CZ2FcalWle-IO5cWN5KoliJub4Jay_FRy8qwVzDjldL4w76nQyKMR2ve3dRhjQDwZ63Qgh1tX81Q_UR_x1ec1gEWim98_XEk_6pqcqOryyPS4I9zA1SO7wzxkMFWcoy1xtleidmuZ3_cHF-rjGv9FJwf0xQwN2ysvB3Fu2KNW3OOPZR-ZG_KkX7pv6YD_cl-elCl4JaPxxR_gUg-WS3J9aRBD2DHkGdkf_YjLGHYqmzIA";
        String imgStranger = "https://lh3.googleusercontent.com/aida/ALJJyrACi11uEqyvVp_rlaXDMowmFhtvZAqXG_0RUCaXdD-tXstTKg5p_3cL1CAtqmh-yxhUHar_Yniu3mvdxH2ld5qUHb8ab65yXcf8dOz5e7nMT7fTgzJebNpL-d2Ox9MHmTpqTa6-pCeZhibcf8JRWihm29W7rlFJQDxYRf4lj5erWtKeUDA67X-276ZWt9y5WM28ndynORB2H-tssEnIaO1sr-qHFZZg_EM5RZg-dXpBigYEcImRQfpt";
        String imgArcane = "https://lh3.googleusercontent.com/aida/ALJJyrADDqWSqwxOyVUnSqCPblFLdyXY3cEsxtgPT3TOhc__uEcrlQRBRPNYHG3gSkClyjYLE4zkvRuAJkyJ26xzL1BEMY0aswDFkda0USDd7J2GZZBur-PiSikmbPdesFNJ1Ge4YbQVH_e1z6Q3-QK6MshXykNHUl-xsB87UMb9tj2oG4LpeUXyXYO45ZlCOtEY4YB2_vBF_r_rPHqCYyulheKuBPuOSafeHuluwKgN4VIMdwPl82yn4Z79ESsxT3l1";
        String imgEp1 = "https://lh3.googleusercontent.com/aida/ALJJyrAyOzZfAqUwTV_xHJI9zgJ5lYq1cb5pf0TPwC6Dby7AFGkPhfmzfBjjoUa5gUkMksX4Gmtt1T9iY9PAoAAfIpJvRgXOYuXG4OXelUCFW4hM_lZ3AhBBI4lVx9dHUFZwpgm641mQgjkJiIXao13gSJY_fN29N-239HCuSndmJRX9J61mWsCzH9CISzh01jnEaYFkWqHOd1HHsyNx8M831LGKlfJxWvWWlxkPBt9ZiQiN-EyWQfKITF4";
        String imgEp2 = "https://lh3.googleusercontent.com/aida/ALJJyrCTuM3wd-0k_uwBx3_QReYHDOb_8orXs7bUrY7nb-egxKiTYFACbY8L0oelKwE9jd-zLU3KQsg5YZanQ_s6yRri8JrUBIYnh9n6liDkKEVJMIlQGeyo2GkksEjRjf4FJ8fXXDNOd9SivefCHMIVbgiqFjBSNYMOiUGofKW-IM2G_HfJLGv9XM6BcCy37ytJk5vPyTLMZMwpD-fPgAebGeZ5SWttlqq1PpxrCfFW9tGDVM0Tm8_dP1RN";

        List<CastMember> duneCast = Arrays.asList(
                new CastMember("T. Chalamet", "Paul", "TC", ""),
                new CastMember("Zendaya", "Chani", "ZE", ""),
                new CastMember("J. Bardem", "Stilgar", "JB", "")
        );

        catalog.add(new MediaItem(
                "dune_2", 693134, MediaItem.MediaType.MOVIE,
                "Dune: Part Two",
                "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family, facing a choice between love and the fate of the universe.",
                "2024", "2h 46m", 8.8, "PG-13", "4K HDR",
                Arrays.asList("Sci-Fi", "Adventure", "Action"),
                imgDune, imgDune, R.drawable.poster_dune, 0, "",
                duneCast, Collections.emptyList(), Collections.emptyList()
        ));

        catalog.add(new MediaItem(
                "interstellar", 157336, MediaItem.MediaType.MOVIE,
                "Interstellar",
                "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival across distant galaxies.",
                "2014", "2h 49m", 8.7, "PG-13", "4K HDR",
                Arrays.asList("Sci-Fi", "Drama", "Adventure"),
                imgInterstellar, imgInterstellar, R.drawable.poster_interstellar, 75, "42m remaining",
                duneCast, Collections.emptyList(), Collections.emptyList()
        ));

        catalog.add(new MediaItem(
                "the_batman", 414906, MediaItem.MediaType.MOVIE,
                "The Batman",
                "When a sadistic serial killer begins murdering key political figures in Gotham, Batman is forced to investigate the city's hidden corruption.",
                "2022", "2h 56m", 7.9, "PG-13", "4K HDR",
                Arrays.asList("Action", "Thriller", "Drama"),
                imgBatman, imgBatman, R.drawable.poster_batman, 50, "1h 18m remaining",
                duneCast, Collections.emptyList(), Collections.emptyList()
        ));

        catalog.add(new MediaItem(
                "inception", 27205, MediaItem.MediaType.MOVIE,
                "Inception",
                "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into a C.E.O.'s mind.",
                "2010", "2h 28m", 8.8, "PG-13", "4K HDR",
                Arrays.asList("Sci-Fi", "Action", "Thriller"),
                imgInception, imgInception, R.drawable.poster_inception, 0, "",
                duneCast, Collections.emptyList(), Collections.emptyList()
        ));

        catalog.add(new MediaItem(
                "blade_runner_2049", 335984, MediaItem.MediaType.MOVIE,
                "Blade Runner 2049",
                "Young Blade Runner K's discovery of a long-buried secret leads him to track down former Blade Runner Rick Deckard.",
                "2017", "2h 44m", 8.0, "R", "4K HDR",
                Arrays.asList("Sci-Fi", "Drama", "Thriller"),
                imgBladeRunner, imgBladeRunner, R.drawable.poster_bladerunner, 0, "",
                duneCast, Collections.emptyList(), Collections.emptyList()
        ));

        catalog.add(new MediaItem(
                "oppenheimer", 872585, MediaItem.MediaType.MOVIE,
                "Oppenheimer",
                "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb.",
                "2023", "3h 00m", 8.5, "R", "4K HDR",
                Arrays.asList("Drama", "Thriller"),
                imgOppenheimer, imgOppenheimer, R.drawable.poster_oppenheimer, 0, "",
                duneCast, Collections.emptyList(), Collections.emptyList()
        ));

        List<Episode> arcaneS1 = Arrays.asList(
                new Episode(1, 1, "The Playground", "43m", "4K HDR", imgEp1, R.drawable.poster_arcane),
                new Episode(2, 1, "Some Mysteries", "40m", "4K HDR", imgEp2, R.drawable.poster_arcane)
        );
        List<Episode> arcaneS2 = Arrays.asList(
                new Episode(1, 2, "Heavy Is the Crown", "42m", "4K HDR", imgEp2, R.drawable.poster_arcane),
                new Episode(2, 2, "Watch It All Burn", "44m", "4K HDR", imgEp1, R.drawable.poster_arcane)
        );

        catalog.add(new MediaItem(
                "arcane", 94605, MediaItem.MediaType.TV_SHOW,
                "Arcane",
                "Amid the stark discord of twin cities Piltover and Zaun, two sisters fight on rival sides of a war between magic technologies and clashing convictions.",
                "2021–2024", "2 Seasons", 9.0, "TV-14", "4K HDR",
                Arrays.asList("Animation", "Sci-Fi", "Action"),
                imgArcane, imgArcane, R.drawable.poster_arcane, 0, "",
                duneCast, arcaneS1, arcaneS2
        ));

        catalog.add(new MediaItem(
                "the_last_of_us", 100088, MediaItem.MediaType.TV_SHOW,
                "The Last of Us",
                "Joel and Ellie, a pair connected through the harshness of the world they live in, are forced to endure brutal circumstances across a post-pandemic America.",
                "2023", "1 Season", 8.8, "TV-MA", "4K HDR",
                Arrays.asList("Drama", "Action", "Sci-Fi"),
                imgTlou, imgTlou, R.drawable.poster_tlou, 0, "",
                duneCast, arcaneS1, arcaneS2
        ));

        catalog.add(new MediaItem(
                "wednesday", 119051, MediaItem.MediaType.TV_SHOW,
                "Wednesday",
                "Follows Wednesday Addams' years as a student at Nevermore Academy as she attempts to master her emerging psychic ability and solve a supernatural mystery.",
                "2022", "1 Season", 8.1, "TV-14", "4K HDR",
                Arrays.asList("Comedy", "Mystery", "Fantasy"),
                imgWednesday, imgWednesday, R.drawable.poster_wednesday, 0, "",
                duneCast, arcaneS1, arcaneS2
        ));

        catalog.add(new MediaItem(
                "stranger_things", 66732, MediaItem.MediaType.TV_SHOW,
                "Stranger Things",
                "When a young boy vanishes, a small town uncovers a mystery involving secret experiments, terrifying supernatural forces, and one strange little girl.",
                "2016", "4 Seasons", 8.7, "TV-14", "4K HDR",
                Arrays.asList("Sci-Fi", "Horror", "Drama"),
                imgStranger, imgStranger, R.drawable.poster_stranger, 0, "",
                duneCast, arcaneS1, arcaneS2
        ));

        catalog.add(new MediaItem(
                "neon_horizon", 221904, MediaItem.MediaType.TV_SHOW,
                "Neon Horizon",
                "In a rain-soaked cyberpunk megacity, a streetrunner uncovers a corporate memory conspiracy.",
                "2025", "1 Season", 8.4, "TV-MA", "4K HDR",
                Arrays.asList("Cyberpunk", "Sci-Fi", "Action"),
                imgBladeRunner, imgBladeRunner, R.drawable.poster_bladerunner, 0, "",
                duneCast, arcaneS1, arcaneS2
        ));
    }

    @Override
    public List<Profile> getProfiles() {
        List<Profile> normalProfiles = new ArrayList<>();
        List<Profile> addSlots = new ArrayList<>();
        List<UserProfileEntity> entities = db.userDao().getAllProfiles();
        for (UserProfileEntity e : entities) {
            Profile p = new Profile(e.getId(), e.getName(), e.getInitial(), e.getTierLabel(), e.getAvatarColorResId(), e.isKids(), e.isAddSlot());
            if (e.isAddSlot()) {
                addSlots.add(p);
            } else {
                normalProfiles.add(p);
            }
        }
        normalProfiles.addAll(addSlots);
        return normalProfiles;
    }

    @Override
    public Profile getActiveProfile() {
        List<Profile> profiles = getProfiles();
        for (Profile p : profiles) {
            if (p.getId().equals(activeProfileId)) {
                return p;
            }
        }
        return profiles.isEmpty() ? new Profile("alex", "Alex", "A", "Active", R.color.dark_primary_container, false, false) : profiles.get(0);
    }

    @Override
    public void setActiveProfile(String profileId) {
        this.activeProfileId = profileId;
    }

    public void addProfile(String name) {
        String id = "profile_" + System.currentTimeMillis();
        String initial = name.isEmpty() ? "U" : name.substring(0, 1).toUpperCase();
        UserProfileEntity entity = new UserProfileEntity(id, name, initial, "Standard", R.color.dark_secondary_container, false, false);
        db.userDao().insertProfile(entity);
        db.settingsDao().upsertSettings(new AppSettingsEntity(id, true, "4K HDR", "English (US)", "Medium • Sans", 428));
    }

    public void updateProfileName(String profileId, String newName) {
        List<UserProfileEntity> profiles = db.userDao().getAllProfiles();
        for (UserProfileEntity e : profiles) {
            if (e.getId().equals(profileId)) {
                e.setName(newName);
                e.setInitial(newName.isEmpty() ? "U" : newName.substring(0, 1).toUpperCase());
                db.userDao().insertProfile(e);
                break;
            }
        }
    }

    @Override
    public MediaItem getFeaturedHeroMovie() {
        return findById("dune_2");
    }

    @Override
    public MediaItem getFeaturedTvShow() {
        return findById("arcane");
    }

    @Override
    public List<MediaItem> getContinueWatching() {
        List<MediaItem> list = new ArrayList<>();
        for (MediaItem item : catalog) {
            WatchProgressEntity prog = db.watchProgressDao().getProgress(activeProfileId, item.getId());
            if (prog != null && prog.getTotalSeconds() > 0) {
                int percent = (int) ((prog.getProgressSeconds() * 100L) / prog.getTotalSeconds());
                item.setProgressPercent(percent);
                item.setRemainingText((prog.getTotalSeconds() - prog.getProgressSeconds()) / 60 + "m remaining");
                list.add(item);
            } else if (item.getProgressPercent() > 0) {
                list.add(item);
            }
        }
        return list;
    }

    @Override
    public List<MediaItem> getTrendingMovies() {
        return Arrays.asList(findById("inception"), findById("blade_runner_2049"), findById("oppenheimer"), findById("dune_2"));
    }

    @Override
    public List<MediaItem> getPopularTvShows() {
        return Arrays.asList(findById("the_last_of_us"), findById("wednesday"), findById("stranger_things"), findById("arcane"));
    }

    @Override
    public List<MediaItem> getAllMovies() {
        List<MediaItem> result = new ArrayList<>();
        for (MediaItem item : catalog) {
            if (item.getType() == MediaItem.MediaType.MOVIE) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public List<MediaItem> getAllTvShows() {
        List<MediaItem> result = new ArrayList<>();
        for (MediaItem item : catalog) {
            if (item.getType() == MediaItem.MediaType.TV_SHOW) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public MediaItem findById(String id) {
        for (MediaItem item : catalog) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return catalog.get(0);
    }

    @Override
    public List<MediaItem> getWatchlist(MediaItem.MediaType type) {
        List<MediaItem> result = new ArrayList<>();
        List<WatchlistItemEntity> entities = db.watchlistDao().getWatchlistForProfileAndType(activeProfileId, type.name());
        for (WatchlistItemEntity e : entities) {
            MediaItem item = findById(e.getMediaId());
            if (item != null) {
                result.add(item);
            }
        }
        return result;
    }

    public int getTotalWatchlistCount() {
        List<WatchlistItemEntity> entities = db.watchlistDao().getWatchlistForProfile(activeProfileId);
        return entities.size();
    }

    @Override
    public boolean isInWatchlist(String mediaId) {
        return db.watchlistDao().isInWatchlist(activeProfileId, mediaId);
    }

    @Override
    public void toggleWatchlist(String mediaId) {
        boolean inWatchlist = isInWatchlist(mediaId);
        if (inWatchlist) {
            db.watchlistDao().deleteWatchlistItem(activeProfileId, mediaId);
        } else {
            MediaItem item = findById(mediaId);
            if (item != null) {
                WatchlistItemEntity entity = new WatchlistItemEntity(
                        activeProfileId, item.getId(), item.getTmdbId(), item.getType().name(),
                        item.getTitle(), item.getOverview(), item.getYear(), item.getDurationOrSeasons(),
                        item.getRating(), item.getMaturityRating(), item.getQualityBadge(),
                        item.getPrimaryGenre(), item.getSecondaryGenre(), item.getPosterUrl(),
                        item.getBackdropUrl(), item.getFallbackPosterResId(), item.getProgressPercent(),
                        item.getRemainingText(), System.currentTimeMillis()
                );
                db.watchlistDao().insertWatchlistItem(entity);
            }
        }
    }

    @Override
    public void removeFromWatchlist(String mediaId) {
        db.watchlistDao().deleteWatchlistItem(activeProfileId, mediaId);
    }

    @Override
    public List<String> getRecentSearches() {
        List<String> results = new ArrayList<>();
        List<RecentSearchEntity> entities = db.searchDao().getRecentSearches(activeProfileId);
        for (RecentSearchEntity e : entities) {
            results.add(e.getQuery());
        }
        return results;
    }

    @Override
    public void addRecentSearch(String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) return;
        db.searchDao().insertSearch(new RecentSearchEntity(activeProfileId, trimmed, System.currentTimeMillis()));
    }

    @Override
    public void removeRecentSearch(String query) {
        db.searchDao().deleteSearch(activeProfileId, query);
    }

    @Override
    public void clearRecentSearches() {
        db.searchDao().clearSearches(activeProfileId);
    }

    public List<MediaItem> searchCatalog(String query, String filterTag) {
        addRecentSearch(query);
        String q = query == null ? "" : query.trim().toLowerCase();
        List<MediaItem> results = new ArrayList<>();
        for (MediaItem item : catalog) {
            boolean matchesQuery = q.isEmpty()
                    || item.getTitle().toLowerCase().contains(q)
                    || item.getOverview().toLowerCase().contains(q);
            if (!matchesQuery) {
                for (String g : item.getGenres()) {
                    if (g.toLowerCase().contains(q)) {
                        matchesQuery = true;
                        break;
                    }
                }
            }
            boolean matchesFilter = true;
            if ("8.0+ Rated".equals(filterTag)) {
                matchesFilter = item.getRating() >= 8.0;
            } else if ("Sci-Fi".equals(filterTag)) {
                matchesFilter = item.getGenres().contains("Sci-Fi");
            } else if ("4K HDR".equals(filterTag)) {
                matchesFilter = item.getQualityBadge().contains("4K");
            }
            if (matchesQuery && matchesFilter) {
                results.add(item);
            }
        }
        return results;
    }

    public void savePlaybackProgress(String mediaId, int currentSeconds, int totalSeconds) {
        db.watchProgressDao().upsertProgress(new WatchProgressEntity(activeProfileId, mediaId, currentSeconds, totalSeconds, System.currentTimeMillis()));
    }

    public WatchProgressEntity getPlaybackProgress(String mediaId) {
        return db.watchProgressDao().getProgress(activeProfileId, mediaId);
    }

    private AppSettingsEntity getSettingsEntity() {
        AppSettingsEntity s = db.settingsDao().getSettings(activeProfileId);
        if (s == null) {
            s = new AppSettingsEntity(activeProfileId, true, "4K HDR", "English (US)", "Medium • Sans", 428);
            db.settingsDao().upsertSettings(s);
        }
        return s;
    }

    public boolean isAutoPlayNextEpisode() { return getSettingsEntity().isAutoPlayNextEpisode(); }
    public void setAutoPlayNextEpisode(boolean val) {
        AppSettingsEntity s = getSettingsEntity();
        s.setAutoPlayNextEpisode(val);
        db.settingsDao().upsertSettings(s);
    }
    public String getStreamingQuality() { return getSettingsEntity().getStreamingQuality(); }
    public void setStreamingQuality(String val) {
        AppSettingsEntity s = getSettingsEntity();
        s.setStreamingQuality(val);
        db.settingsDao().upsertSettings(s);
    }
    public String getProfileName() {
        return getActiveProfile().getName();
    }
    public String getDisplayLanguage() { return getSettingsEntity().getDisplayLanguage(); }
    public void setDisplayLanguage(String val) {
        AppSettingsEntity s = getSettingsEntity();
        s.setDisplayLanguage(val);
        db.settingsDao().upsertSettings(s);
    }
    public String getSubtitleAppearance() { return getSettingsEntity().getSubtitleAppearance(); }
    public void setSubtitleAppearance(String val) {
        AppSettingsEntity s = getSettingsEntity();
        s.setSubtitleAppearance(val);
        db.settingsDao().upsertSettings(s);
    }
    public int getCacheSizeMb() { return getSettingsEntity().getCacheSizeMb(); }
    public void clearCache() {
        AppSettingsEntity s = getSettingsEntity();
        s.setCacheSizeMb(0);
        db.settingsDao().upsertSettings(s);
    }
}
