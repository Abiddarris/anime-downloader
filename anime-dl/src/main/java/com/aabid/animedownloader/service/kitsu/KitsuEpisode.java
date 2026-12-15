package com.aabid.animedownloader.service.kitsu;

import org.jspecify.annotations.NonNull;

public class KitsuEpisode {

    @NonNull
    private final KitsuID kitsuID;

    private final int episode;

    @NonNull
    private final String canonicalTitle;

    KitsuEpisode(@NonNull KitsuID kitsuID, int episode, @NonNull String canonicalTitle) {
        this.kitsuID = kitsuID;
        this.episode = episode;
        this.canonicalTitle = canonicalTitle;
    }

    public @NonNull KitsuID getKitsuID() {
        return kitsuID;
    }

    public int getEpisode() {
        return episode;
    }

    public @NonNull String getCanonicalTitle() {
        return canonicalTitle;
    }
}
