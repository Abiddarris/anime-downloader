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
package com.aabid.animedownloader.service.tryembed;

import com.aabid.animedownloader.anime.AnimeNotFoundException;
import com.aabid.animedownloader.anime.Caption;
import com.aabid.animedownloader.anime.EpisodeInfo;
import com.aabid.animedownloader.anime.Server;
import com.aabid.animedownloader.anime.ServerException;
import com.aabid.animedownloader.anime.ServerInfo;
import com.aabid.animedownloader.anime.StreamType;
import com.aabid.animedownloader.service.tryembed.ApiResponse.Provider;
import com.aabid.animedownloader.service.tryembed.ApiResponse.StreamQuality;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

class EpisodeConstructor {

    private static final Logger log = LoggerFactory.getLogger(EpisodeConstructor.class);

    @NonNull
    static EpisodeInfo createEpisodeInfo(@NonNull ApiResponse response) throws AnimeNotFoundException {
        checkIfAnimeReallyExists(response);
        return new EpisodeInfo(response.meta.anilist_id, response.meta.episode, response.animeTitle);
    }

    private static void checkIfAnimeReallyExists(@NonNull ApiResponse response) throws AnimeNotFoundException {
        if (response.animeTitle != null || response.selectedProvider != null) {
            return;
        }

        if (response.outro == null && response.intro == null && response.posterUrl == null) {
            throw new AnimeNotFoundException(response.meta.anilist_id);
        }
    }

    @NonNull
    static List<ServerInfo> createServers(List<Provider> providers) {
        return providers.stream()
            .map(EpisodeConstructor::createServer)
            .toList();
    }

    @NonNull
    private static ServerInfo createServer(@NonNull Provider provider) {
        return new ServerInfo(provider.id, provider.name);
    }

    @NonNull
    static Server createServer(@NonNull ServerInfo server, @NonNull Provider provider)
            throws IOException, ServerException {
        return switch (provider.status) {
            case FAILED -> {
                throw new ServerException("Server '" + server.getId() + "' returned a failure status");
            }
            case IDLE -> {
                throw new ServerException("Server '" + server.getId() + "' is not ready (Unexpected IDLE status)");
            }
            case READY -> new TryEmbedServer(
                server, createQualities(provider.qualities),
                getStreamType(provider.type), createCaptions(provider.captions)
            );
        };
    }

    private static @NonNull StreamType getStreamType(@Nullable String type) {
        if (type == null) {
            return StreamType.UNKNOWN;
        }

        if (type.equalsIgnoreCase("hls")) {
            return StreamType.HLS;
        } else if (type.equalsIgnoreCase("mp4")) {
            return StreamType.MP4;
        } else {
            return StreamType.UNKNOWN;
        }
    }

    @NonNull
    private static List<@NonNull Caption> createCaptions(@NonNull List<ApiResponse.Caption> captions) {
        Set<String> usedIds = new HashSet<>();
        return captions.stream()
                .map(caption -> EpisodeConstructor.createCaption(caption, usedIds))
                .toList();
    }

    @NonNull
    private static Caption createCaption(ApiResponse.Caption caption, Set<String> usedIds) {
        String lang = caption.lang;
        for (int i = 2; usedIds.contains(lang); i++) {
            lang = caption.lang + "." + i;
        }

        usedIds.add(lang);  

        return new Caption(
            caption.label, lang, caption.url, caption.format
        );
    }

    @NonNull
    private static List<TryEmbedQuality> createQualities(@NonNull List<StreamQuality> qualities) {
        return qualities.stream()
                .map(EpisodeConstructor::createQuality)
                .filter(Predicate.not(Objects::isNull))
                .toList();
    }

    @Nullable
    private static TryEmbedQuality createQuality(@NonNull StreamQuality quality) {
        if (quality.token == null && quality.fallbackToken == null) {
            return new DirectQuality(quality.name, quality.directUrl);
        }
        return new TokenBasedQuality(quality.name, quality.token, quality.fallbackToken);
    }

    @Nullable
    static ServerInfo getReadyServer(List<ServerInfo> servers, ApiResponse response) {
        if (response.selectedProvider == null) {
            return null;
        }

        return servers.stream()
            .filter(server -> response.selectedProvider.id.equals(server.getId()))
            .findFirst()
            .orElse(null);
    }

}
