package com.aabid.animedownloader.service.animedl;

import com.aabid.animedownloader.anime.EpisodeInfo;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public class ComposableValuesProvider implements ValuesProvider {

    @NonNull
    private ValuesProvider[] valuesProviders;

    public ComposableValuesProvider(@NonNull ValuesProvider... valuesProviders) {
        this.valuesProviders = valuesProviders;
    }

    @Override
    public @NonNull Map<String, Object> getValues(@NonNull EpisodeInfo info, @NonNull Selection selection) {
        Map<String, Object> combinedValues = new HashMap<>();
        for (ValuesProvider provider: valuesProviders) {
            combinedValues.putAll(provider.getValues(info, selection));
        }
        return combinedValues;
    }
}
