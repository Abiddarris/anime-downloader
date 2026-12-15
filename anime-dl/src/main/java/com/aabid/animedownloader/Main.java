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
package com.aabid.animedownloader;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.aabid.animedownloader.anime.AnimeService;
import com.aabid.animedownloader.cli.AnimeDlCommand;
import com.aabid.animedownloader.cli.SubcommandFactory;
import com.aabid.animedownloader.net.StaticUserAgentProvider;
import com.aabid.animedownloader.net.UserAgentProvider;
import com.aabid.animedownloader.service.anilist.AnilistService;
import com.aabid.animedownloader.service.animedl.ProgramConfiguration;
import com.aabid.animedownloader.service.animedl.ProgramServices;
import com.aabid.animedownloader.service.ffmpeg.FFmpeg;
import com.aabid.animedownloader.service.kitsu.KitsuService;
import com.aabid.animedownloader.service.tryembed.TryEmbedService;
import com.aabid.animedownloader.service.ytdlp.YtDlp;
import com.aabid.animedownloader.utils.program.DefaultProgramInvoker;
import com.aabid.animedownloader.utils.program.ProgramInvoker;

import okhttp3.OkHttpClient;
import picocli.CommandLine;
import tools.jackson.databind.ObjectMapper;

/**
 * Main entry point for the Anime-Downloader application.
 * Initializes services and handles command line execution.
 */
public class Main {

    private static final String USER_AGENT = "Mozilla/5.0 (X11; Linux x86_64; rv:152.0) Gecko/20100101 Firefox/152.0";

    public static void main(String[] args) {
        SubcommandFactory factory = new SubcommandFactory(Main::newProgramServices);
        CommandLine commandLine = new CommandLine(new AnimeDlCommand(), factory);

        int code = commandLine.execute(args);
        System.exit(code);
    }

    private static ProgramServices newProgramServices(ProgramConfiguration configuration) {
        ExecutorService service = Executors.newCachedThreadPool();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> service.shutdown()));

        ProgramInvoker ytDlpInvoker = new DefaultProgramInvoker("yt-dlp", service);
        YtDlp ytDlpService = new YtDlp(ytDlpInvoker);

        ProgramInvoker ffmpegInvoker = new DefaultProgramInvoker("ffmpeg", service);
        FFmpeg ffmpeg = new FFmpeg(ffmpegInvoker);

        OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(configuration.getConnectTimeout(), TimeUnit.MILLISECONDS)
            .readTimeout(configuration.getReadTimeout(), TimeUnit.MILLISECONDS)
            .writeTimeout(configuration.getWriteTimeout(), TimeUnit.MILLISECONDS)
            .build();

        ObjectMapper mapper = new ObjectMapper();
        UserAgentProvider userAgentProvider = new StaticUserAgentProvider(USER_AGENT);
        AnimeService source = new TryEmbedService(client, mapper, userAgentProvider);

        AnilistService anilistService = new AnilistService(client, mapper);
        KitsuService kitsuService = new KitsuService(client, mapper);

        return new ProgramServices(
            anilistService, source, ytDlpService,
            configuration.getOut(), configuration.getErr(),
            userAgentProvider, client, ffmpeg, kitsuService
        );
    }
}