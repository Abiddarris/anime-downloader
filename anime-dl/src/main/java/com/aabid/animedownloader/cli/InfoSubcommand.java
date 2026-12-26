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
package com.aabid.animedownloader.cli;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.aabid.animedownloader.anime.StreamType;
import com.aabid.animedownloader.utils.CellStyle;
import com.aabid.animedownloader.utils.TableUI;
import com.abiddarris.common.utils.ListBuilder;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aabid.animedownloader.anime.AnimeNotFoundException;
import com.aabid.animedownloader.anime.AnimeService;
import com.aabid.animedownloader.anime.AnimeServiceException;
import com.aabid.animedownloader.anime.Episode;
import com.aabid.animedownloader.anime.Quality;
import com.aabid.animedownloader.anime.Server;
import com.aabid.animedownloader.anime.ServerInfo;
import com.aabid.animedownloader.service.animedl.ProgramServices;
import com.aabid.animedownloader.service.animedl.ProgramServicesFactory;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(
    name = "info",
    description = "Fetch and display available servers and qualities for an episode",
    mixinStandardHelpOptions = true,
    versionProvider = VersionProvider.class
)
public class InfoSubcommand extends BaseSubcommand {

    private static final Logger log = LoggerFactory.getLogger(InfoSubcommand.class);

    @Parameters(index = "0", description = "AniList anime ID")
    private int animeId;

    @Parameters(index = "1", description = "Episode number")
    private int episodeId;

    public InfoSubcommand(@NonNull ProgramServicesFactory factory) {
        super(factory);
    }

    @Override
    protected int start(@NonNull ProgramServices services) throws Exception {
        try {
            return printEpisodeInfo(services);
        } catch (AnimeNotFoundException e) {
            printError(e.getMessage());
            printStackTrace(e);
        } catch (AnimeServiceException e) {
            printError(
                "Failed to fetch episode information. " +
                "Use --verbose for more details or try again later."
            );
            printStackTrace(e);
        }

        return -1;
    }

    private int printEpisodeInfo(ProgramServices services) throws IOException, AnimeServiceException {
        PrintWriter out = services.getOut();
        AnimeService anime = services.getSource();

        Episode episode = anime.queryEpisode(animeId, episodeId);

        @SuppressWarnings("null")
        List<Server> servers = episode.getServers()
                .stream()
                .map(server -> fetchServer(episode, server))
                .filter(Objects::nonNull)
                .toList();

        Map<Server, List<Quality>> qualities = fetchQualities(episode, servers);
        TableUI tableUI = new TableUI();
        CellStyle headerStyle = new CellStyle();
        headerStyle.getBorder().setBorderBottom("-");

        tableUI.setText(0, 0, "No", headerStyle);
        tableUI.setText(0, 1, "Server Name", headerStyle);
        tableUI.setText(0, 2, "Server Id", headerStyle);
        tableUI.setText(0, 3, "Quality", headerStyle);
        tableUI.setText(0, 4, "Type", headerStyle);
        tableUI.setText(0, 5, "Subtitles", headerStyle);

        int no = 0;
        for (Server server : qualities.keySet()) {
            ServerInfo serverInfo = server.getInfo();
            for (Quality quality : qualities.get(server)) {
                no++;

                String subtitle = server.getCaptions()
                    .stream()
                    .map(caption -> String.format("%s [%s]", caption.getName(), caption.getId()))
                    .collect(Collectors.joining("\n"));

                tableUI.setText(no, 0, String.valueOf(no));
                tableUI.setText(no, 1, serverInfo.getName());
                tableUI.setText(no, 2, serverInfo.getId());
                tableUI.setText(no, 3, quality.getName());
                tableUI.setText(no, 4, getTypeName(quality.getType()));
                tableUI.setText(no, 5, subtitle);
            }
        }
        out.println(tableUI);

        return 0;
    }

    private String getTypeName(@NonNull StreamType type) {
        return switch(type) {
            case HLS -> "HLS";
            case MP4 -> "MP4";
            case UNKNOWN -> "Unknown";
        };
    }

    private Map<Server, List<Quality>> fetchQualities(Episode episode, List<Server> servers) throws IOException, AnimeServiceException {
        Map<Server, List<Quality>> serverQualities = new LinkedHashMap<>();
        for (Server server : servers) {
            serverQualities.put(server, episode.resolveQualities(server));
        }
        return serverQualities;
    }

    @Nullable
    private Server fetchServer(@NonNull Episode episode, @NonNull ServerInfo server) {
        try {
            return episode.fetchServer(server);
        } catch (IOException | AnimeServiceException e) {
            log.warn("Failed to fetch qualities for server: {}", server.getId());
            log.debug("Detailed Stacktrace: ", e);
            return null;
        }
    }

}
