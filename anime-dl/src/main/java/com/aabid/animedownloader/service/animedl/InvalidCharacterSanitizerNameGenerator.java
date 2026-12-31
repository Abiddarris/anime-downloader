package com.aabid.animedownloader.service.animedl;

import com.aabid.animedownloader.anime.EpisodeInfo;
import org.jspecify.annotations.NonNull;

public class InvalidCharacterSanitizerNameGenerator implements OutputNameGenerator {

    private final @NonNull OutputNameGenerator base;

    public InvalidCharacterSanitizerNameGenerator(@NonNull OutputNameGenerator base) {
        this.base = base;
    }

    @Override
    public @NonNull String generate(@NonNull EpisodeInfo info, @NonNull Selection selection) {
        String raw = base.generate(info, selection);
        return raw.replaceAll("[:*?\"|<>]", "_");
    }
}
