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

import com.aabid.animedownloader.anime.AnimeNotFoundException;
import com.aabid.animedownloader.anime.ServerException;
import com.aabid.animedownloader.cli.converter.DownloadArchiveConverter;
import com.aabid.animedownloader.cli.converter.OutputFormatterConverter;
import com.aabid.animedownloader.cli.converter.QualitySpecConverter;
import com.aabid.animedownloader.cli.converter.ServerSpecConverter;
import com.aabid.animedownloader.service.animedl.AnilistValuesProvider;
import com.aabid.animedownloader.service.animedl.ComposableValuesProvider;
import com.aabid.animedownloader.service.animedl.DownloadArchive;
import com.aabid.animedownloader.service.animedl.DownloadException;
import com.aabid.animedownloader.service.animedl.DownloadRequest;
import com.aabid.animedownloader.service.animedl.DownloadService;
import com.aabid.animedownloader.service.animedl.EpisodeSelectionParser;
import com.aabid.animedownloader.service.animedl.InvalidCharacterSanitizerNameGenerator;
import com.aabid.animedownloader.service.animedl.KitsuValuesProvider;
import com.aabid.animedownloader.service.animedl.OutputNameGenerator;
import com.aabid.animedownloader.service.animedl.PathSeparatorSanitizerValuesProvider;
import com.aabid.animedownloader.service.animedl.ProgramServices;
import com.aabid.animedownloader.service.animedl.ProgramServicesFactory;
import com.aabid.animedownloader.service.animedl.QualitySpec;
import com.aabid.animedownloader.service.animedl.ServerSpec;
import com.aabid.animedownloader.service.animedl.SpecBasedStreamSelector;
import com.aabid.animedownloader.service.animedl.UserDefineNameGenerator;
import com.aabid.animedownloader.service.ffmpeg.FFmpegNotFoundException;
import com.aabid.animedownloader.service.ytdlp.YtDlp;
import com.aabid.animedownloader.utils.format.NewFormatter;
import org.jspecify.annotations.NonNull;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.ArrayList;
import java.util.List;

@Command(
    name = "download",
    description = "Download an anime episode from tryembed.site",
    mixinStandardHelpOptions = true,
    versionProvider = VersionProvider.class
)
public class DownloadSubcommand extends BaseSubcommand {

    @Option(
        names = {"-s", "--server"},
        description = "Server to try, in fallback order (repeatable). " +
                   "'any' (default) tries all available servers",
        defaultValue = "any",
        paramLabel = "serverId",
        converter = ServerSpecConverter.class
    )
    @NonNull
    private List<@NonNull ServerSpec> serverSpecs = new ArrayList<>();

    @Option(
        names = {"-o", "--output"},
        description = "Output file name (default: ${DEFAULT-VALUE})",
        defaultValue = "{romaji_anime_title|english_anime_title|tryembed_anime_title}" +
                       " #{episode:02}{canonical_episode_title}[ (({canonical_episode_title}))] [[{id}]].{ext}",
        converter = OutputFormatterConverter.class,
        paramLabel = "output"
    )
    private NewFormatter formatter;

    @Option(
        names = {"-Q", "--quality"},
        description = "Video resolution (e.g. any, worst, best, none, 1080p, 720p, 360p). " +
                "Can be specified multiple times for fallback (default: ${DEFAULT-VALUE})",
        defaultValue = "any",
        paramLabel = "quality",
        converter = QualitySpecConverter.class
    )
    @NonNull
    private List<@NonNull QualitySpec> qualitySpecs = new ArrayList<>();

    @Option(names = {"-S", "--simulate"}, description = "Do not download the video")
    private boolean simulate;

    @Option(
        names = {"--overwrite"},
        description = "Overwrite existing files (default: --no-overwrite)",
        defaultValue = "false",
        negatable = true
    )
    private boolean overwrite;

    @Option(
        names = {"--download-archive", "-a"},
        description = "Download only episode not listed in the archive file. Record the episodes of all downloaded episodes in it",
        converter = DownloadArchiveConverter.class
    )
    private DownloadArchive archive;

    @Parameters(index = "0", description = "AniList anime ID")
    private int animeId;

    private int[] episodes;

    public DownloadSubcommand(@NonNull ProgramServicesFactory factory) {
        super(factory);
    }

    @Parameters(
        index = "1",
        description = "Episode number"
    )
    void setEpisodes(String value) {
        try {
            episodes = EpisodeSelectionParser.getEpisodes(value);
        } catch (IllegalArgumentException e) {
            throw new CommandLine.ParameterException(getSpec().commandLine(), e.getMessage());
        }
    }

    @Override
    protected int start(@NonNull ProgramServices services) throws Exception {
        YtDlp ytDlp = services.getYtDlpService();
        if (!ytDlp.isInstalled()) {
            printError("yt-dlp is not installed or not found in PATH. Please install yt-dlp to use this feature.");
            printError("Visit https://github.com/yt-dlp/yt-dlp for installation instructions.");
            return 1;
        }

        if (!services.getFfmpeg().isInstalled()) {
            printWarning("FFmpeg is required to process streams containing fake PNG fragments. Please install FFmpeg to ensure proper stream processing.");
            printWarning("Visit https://ffmpeg.org/download.html for installation instructions.");
        }

        DownloadService service = new DownloadService(services);
        service.setArchive(archive);
        try {
            OutputNameGenerator outputNameGenerator = getOutputNameGenerator(services);

            for (int episode : episodes) {
                DownloadRequest request = new DownloadRequest.Builder()
                    .setEpisodeId(episode)
                    .setAnimeId(animeId)
                    .setStreamSelector(new SpecBasedStreamSelector(serverSpecs, qualitySpecs))
                    .setOutputNameGenerator(outputNameGenerator)
                    .setSimulate(simulate)
                    .setOverwrite(overwrite)
                    .build();
                service.download(request);
            }

            return 0;
        } catch (IllegalArgumentException | DownloadException e) {
            printError(e.getMessage());
        } catch (AnimeNotFoundException e) {
            printError(e.getMessage());
            printStackTrace(e);
        } catch (ServerException e) {
            printError(
                "Server unavailable or returned an error. " +
                "Use --verbose for more details or try switching to another server using the --server flag"
            );
            printStackTrace(e);
        } catch (FFmpegNotFoundException e) {
            printError("FFmpeg is not installed or not found in PATH. Please install FFmpeg to convert mpegts to mp4.");
            printError("Visit https://ffmpeg.org/download.html for installation instructions.");
        }
        return 1;
    }

    private @NonNull OutputNameGenerator getOutputNameGenerator(@NonNull ProgramServices services) {
        AnilistValuesProvider anilistValuesProvider = new AnilistValuesProvider(services.getAnilistService());
        KitsuValuesProvider kitsuValuesProvider = new KitsuValuesProvider(services.getKitsuService());
        ComposableValuesProvider composableValuesProvider =
                new ComposableValuesProvider(anilistValuesProvider, kitsuValuesProvider);
        PathSeparatorSanitizerValuesProvider valueProvider =
                new PathSeparatorSanitizerValuesProvider(composableValuesProvider);
        UserDefineNameGenerator userDefineNameGenerator = new UserDefineNameGenerator(formatter, valueProvider);
        return new InvalidCharacterSanitizerNameGenerator(userDefineNameGenerator);
    }
}