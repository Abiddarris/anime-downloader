package com.aabid.animedownloader.service.anilist;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public class AnilistID {

    private final int anilistId;

    private AnilistID(final int anilistId) {
        Preconditions.checkArgument(anilistId >= 0, "anilistId can not be negative.");

        this.anilistId = anilistId;
    }

    public int getAnilistId() {
        return anilistId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AnilistID anilistID = (AnilistID) o;
        return anilistId == anilistID.anilistId;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(anilistId);
    }

    @Override
    public String toString() {
        return String.valueOf(anilistId);
    }

    @NonNull
    public static AnilistID of(int id) {
        return new AnilistID(id);
    }
}
