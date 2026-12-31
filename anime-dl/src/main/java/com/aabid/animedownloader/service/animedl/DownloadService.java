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

import com.aabid.animedownloader.anime.AnimeService;
import com.aabid.animedownloader.anime.AnimeServiceException;
import com.aabid.animedownloader.anime.Caption;
import com.aabid.animedownloader.anime.Episode;
import com.aabid.animedownloader.anime.EpisodeInfo;
import com.aabid.animedownloader.anime.Quality;
import com.aabid.animedownloader.anime.Server;
import com.aabid.animedownloader.anime.StreamType;
import com.aabid.animedownloader.net.UserAgentProvider;
import com.aabid.animedownloader.service.anilist.AnilistID;
import com.aabid.animedownloader.service.ffmpeg.FFmpeg;
import com.aabid.animedownloader.service.ffmpeg.FFmpegException;
import com.aabid.animedownloader.service.ytdlp.DownloadConfiguration;
import com.aabid.animedownloader.service.ytdlp.HttpException;
import com.aabid.animedownloader.service.ytdlp.Retries;
import com.aabid.animedownloader.service.ytdlp.YtDlp;
import com.aabid.animedownloader.service.ytdlp.YtDlpInvocationException;
import com.google.common.io.Files;
import okhttp3.OkHttpClient;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static java.nio.file.Files.delete;
import static java.nio.file.Files.exists;
import static java.nio.file.Files.move;

public class DownloadService {

    private static final Logger log = LoggerFactory.getLogger(DownloadService.class);
    private static final Set<String> VIDEO_EXTENSIONS = Set.of("avi", "mkv", "mov", "mp4", "webm", "3gp");

    private final @NonNull OkHttpClient httpClient;
    private final @NonNull FFmpeg ffmpeg;

    private final @NonNull AnimeService source;

    private final @NonNull YtDlp ytDlpService;

    private final @NonNull PrintWriter out;

    private final @NonNull UserAgentProvider userAgentProvider;

    private @NonNull DownloadArchive archive = new StubDownloadArchive();

    public DownloadService(@NonNull ProgramServices services) {
        this.source = services.getSource();
        this.ytDlpService = services.getYtDlpService();
        this.out = services.getOut();
        this.userAgentProvider = services.getUserAgentProvider();
        this.httpClient = services.getHttpClient();
        this.ffmpeg = services.getFfmpeg();
    }

    public void setArchive(DownloadArchive archive) {
        if (archive == null) {
            archive = new StubDownloadArchive();
        }
        this.archive = archive;
    }

    public void download(DownloadRequest request) throws IOException, AnimeServiceException, YtDlpInvocationException,
                                                  InterruptedException, HttpException {
        if (archive.archived(AnilistID.of(request.getAnimeId()), request.getEpisodeId())) {
            out.printf(
                "Skipping episode %d for anime %d (AniList ID): already archived%n",
                request.getEpisodeId(), request.getAnimeId()
            );
            return;
        }

        out.printf(
            "Fetching episode %d for anime %d (AniList ID)%n",
            request.getEpisodeId(), request.getAnimeId()
        );

        Episode episode = source.queryEpisode(request.getAnimeId(), request.getEpisodeId());
        EpisodeInfo episodeInfo = episode.getEpisodeInfo();

        String title = episodeInfo.getAnimeTitle();
        out.printf("Found: %sEpisode %d%n", title == null ? "" : title + " — ", request.getEpisodeId());

        Selection selection = request.getStreamSelector().select(episode);
        Quality quality = selection.getQuality();

        log.debug("Using quality: {}", quality);
        out.printf("Resolving stream link for '%s'%n", quality.getName());

        String videoStream = quality.getVideoStream();

        out.printf(
            "Fetching metadata for anime %d (AniList ID), episode %d%n",
            request.getAnimeId(), request.getEpisodeId()
        );

        String rawOutput = request.getOutputNameGenerator().generate(episodeInfo, selection);
        boolean exists = isOutputExists(rawOutput);
        if (exists && !request.isOverwrite()) {
            out.println("Output already exists. Skipping download.");
            return;
        }

        boolean hasFakePNGFragment = false;
        if (quality.getType() == StreamType.HLS) {
            try {
                hasFakePNGFragment = FakePNGFragmentChecker.hasFakePNGFragment(httpClient, videoStream, createHeaders());
            } catch (IOException e) {
                out.printf("Warning: Unable to check for fake PNG fragments.%n");
            }
        }

        String output = rawOutput.replace("%", "%%")
            .replace(DefaultValuesProvider.TEMPORARY_YTDLP_EXT_PLACEHOLDER, "%(ext)s");

        if (request.isSimulate()) {
            out.println("Would download: " +
                rawOutput.replace(DefaultValuesProvider.TEMPORARY_YTDLP_EXT_PLACEHOLDER, "<ext>"));
            return;
        }

        out.println("Downloading video...");

        Path outputPath = Path.of(output);
        Path audio = outputPath.resolveSibling("audio-" + outputPath.getFileName());
        Path video = outputPath.resolveSibling("video-" + outputPath.getFileName());

        video = invokeYtDlp(request, videoStream, video,
            "Video stream download completed successfully");

        String audioStream = quality.getAudioStream();
        if (audioStream != null) {
            out.println("Downloading audio stream...");
            audio = invokeYtDlp(
                request, audioStream, audio, "Audio stream download completed successfully"
            );
        }

        Path finalOutput = getFinalOutput(video);
        downloadSubtitle(episode, selection.getServer(), finalOutput);

        if (hasFakePNGFragment) {
            handleFakeFragment(video);
        }

        if (audioStream != null) {
            mergeStream(video, audio);
        } else {
            move(video, finalOutput, StandardCopyOption.REPLACE_EXISTING);
        }

        archive.store(AnilistID.of(request.getAnimeId()), request.getEpisodeId());
        log.debug("Archived episode {} for anime {} (AniList ID)", request.getEpisodeId(), request.getAnimeId());
    }

    private boolean isOutputExists(String output) {
        for (String extension : VIDEO_EXTENSIONS) {
            Path path = Path.of(output.replace(DefaultValuesProvider.TEMPORARY_YTDLP_EXT_PLACEHOLDER, extension));
            if (exists(path)) {
                return true;
            }
        }

        return false;
    }

    private void handleFakeFragment(Path video) throws IOException {
        Path tempVideo = resolveTempFileFor(video);
        move(video, tempVideo);

        out.println("Converting mpegts to mp4...");

        try {
            ffmpeg.convertMpegtsToMp4(tempVideo, video);
        } catch (FFmpegException e) {
            try {
                move(tempVideo, video);
            } catch (FileAlreadyExistsException ignored) {
            }
            throw e;
        }

        delete(tempVideo);
    }

    private void mergeStream(@NonNull Path video, @NonNull Path audio) throws IOException {
        out.println("Merging video and audio stream...");

        Path finalOutput = getFinalOutput(video);
        try {
            ffmpeg.mergeAudioAndVideoStream(video, audio, finalOutput);
        } catch (FFmpegException e) {
            delete(finalOutput);
            throw e;
        }

        delete(video);
        delete(audio);
    }

    private static @NonNull Path getFinalOutput(@NonNull Path video) {
        return video.resolveSibling(video.getFileName().toString().substring("video-".length()));
    }

    private static @NonNull Path resolveTempFileFor(Path video) {
        Path tempVideo = video.resolveSibling(video.getFileName().toString() + ".tmp");
        for (int i = 0; exists(tempVideo); i++) {
            tempVideo = video.resolveSibling(video.getFileName().toString() + ".tmp" + i);
        }

        return tempVideo;
    }

    private void downloadSubtitle(@NonNull Episode episode, @NonNull Server server, @NonNull Path video)
            throws IOException, AnimeServiceException {
        List<@NonNull Caption> captions = server.getCaptions();
        if (captions.isEmpty()) {
            log.debug("No subtitle available");
            return;
        }

        out.println("Downloading subtitle...");
        for (Caption caption : captions) {
            String name = Files.getNameWithoutExtension(video.toString()) +
                "." + caption.getId() + "." + caption.getFormat();
            Path dest = video.resolveSibling(name);

            byte[] data = episode.downloadCaption(caption);

            log.debug("Writing {} subs to {}", caption.getName(), dest);
            java.nio.file.Files.write(dest, data);
        }

    }

    private Path invokeYtDlp(DownloadRequest request, String url, Path dest,
                             @NonNull String downloadCompleteMessage) throws IOException, YtDlpInvocationException,
             InterruptedException, HttpException {
        List<String> headers = createHeaders();

        DownloadConfiguration configuration = new DownloadConfiguration.Builder()
            .setHeaders(headers)
            .setOverwrite(request.isOverwrite())
            .setFragmentRetries(Retries.infinite())
            .setBuffersize(1024 * 16)
            .build();

        DownloadProgressPrinter printer = new DownloadProgressPrinter(out, downloadCompleteMessage);
        return ytDlpService.download(configuration, url, dest, printer);
    }

    private @NonNull List<String> createHeaders() {
        List<String> headers = new ArrayList<>();
        headers.add("User-Agent: " + userAgentProvider.getUserAgent());
        headers.add("Accept: */*");
        headers.add("Accept-Language: en-US,en;q=0.9");
        // headers.add("Accept-Encoding: gzip, deflate, br, zstd");
        headers.add("Origin: https://tryembed.site");
        headers.add("Referer: https://tryembed.site/");
        headers.add("Connection: keep-alive");
        headers.add("Sec-Fetch-Dest: empty");
        headers.add("Sec-Fetch-Mode: cors");
        headers.add("Sec-Fetch-Site: cross-site");
        headers.add("TE: trailers");
        return headers;
    }


}
