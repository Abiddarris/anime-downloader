/*
 * Copyright 2026 Aabid Darris
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.aabid.animedownloader.service.animedl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.aabid.animedownloader.service.anilist.AnilistID;
import com.aabid.animedownloader.service.kitsu.KitsuEpisode;
import com.aabid.animedownloader.service.kitsu.KitsuID;
import com.aabid.animedownloader.service.kitsu.KitsuService;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aabid.animedownloader.anime.EpisodeInfo;
import com.aabid.animedownloader.service.anilist.AnimeMetadata;

/**
 * Kitsu-backed values provider for output filename template expansion.
 */
public class KitsuValuesProvider implements ValuesProvider {

    private static Logger log = LoggerFactory.getLogger(AnilistValuesProvider.class);

    @NonNull
    private final KitsuService kitsuService;

    public KitsuValuesProvider(@NonNull KitsuService kitsuService) {
        this.kitsuService = kitsuService;
    }

    @Override
    @NonNull
    public Map<String, Object> getValues(@NonNull EpisodeInfo info, @NonNull Selection selection) {
        Map<String, Object> values = new HashMap<>();
        try {
            KitsuID kitsuID = kitsuService.toKitsuID(AnilistID.of(info.getAnilistId()));
            KitsuEpisode kitsuEpisode = kitsuService.queryEpisode(kitsuID, info.getEpisode());

            values.put("canonical_episode_title", kitsuEpisode.getCanonicalTitle());
        } catch (IOException e) {
            log.warn("Failed to fetch anime metadata from kitsu: {}", e.getMessage());
            log.debug("Failed to fetch anime metadata from kitsu", e);
        }

        return values;
    }
}
