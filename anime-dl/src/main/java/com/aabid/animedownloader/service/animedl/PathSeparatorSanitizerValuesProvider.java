package com.aabid.animedownloader.service.animedl;

import com.aabid.animedownloader.anime.EpisodeInfo;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public class PathSeparatorSanitizerValuesProvider implements ValuesProvider {

    private final @NonNull ValuesProvider base;

    public PathSeparatorSanitizerValuesProvider(@NonNull ValuesProvider base) {
        this.base = base;
    }

    @Override
    public @NonNull Map<String, Object> getValues(@NonNull EpisodeInfo info, @NonNull Selection selection) {
        Map<String, Object> values = base.getValues(info, selection);
        Map<String, Object> sanitizedValues = new HashMap<>();
        for (String key : values.keySet()) {
            Object obj = values.get(key);
            if (obj == null) {
                sanitizedValues.put(key, null);
                continue;
            }

            String raw = obj.toString();
            String sanitizedValue = raw.replaceAll("[\\\\/]", "_");
            sanitizedValues.put(key, sanitizedValue);
        }
        return sanitizedValues;
    }
}
