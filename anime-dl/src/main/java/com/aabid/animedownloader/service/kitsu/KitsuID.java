package com.aabid.animedownloader.service.kitsu;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public class KitsuID {

    private final int kitsuId;

    private KitsuID(final int kitsuId) {
        Preconditions.checkArgument(kitsuId >= 0, "kitsuId can not be negative.");

        this.kitsuId = kitsuId;
    }

    public int getKitsuId() {
        return kitsuId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        KitsuID kitsuID = (KitsuID) o;
        return kitsuId == kitsuID.kitsuId;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(kitsuId);
    }

    @Override
    public String toString() {
        return String.valueOf(kitsuId);
    }

    @NonNull
    public static KitsuID of(int id) {
        return new KitsuID(id);
    }
}
