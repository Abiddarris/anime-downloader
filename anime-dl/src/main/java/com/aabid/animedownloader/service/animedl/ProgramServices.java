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

import java.io.PrintWriter;

import com.aabid.animedownloader.service.ffmpeg.FFmpeg;
import com.aabid.animedownloader.service.kitsu.KitsuService;
import okhttp3.OkHttpClient;
import org.jspecify.annotations.NonNull;

import com.aabid.animedownloader.anime.AnimeService;
import com.aabid.animedownloader.net.UserAgentProvider;
import com.aabid.animedownloader.service.anilist.AnilistService;
import com.aabid.animedownloader.service.ytdlp.YtDlp;

/**
 * Container class for holding all program services.
 * Provides access to anime source service, YtDlp service, and Anilist service.
 */
public class ProgramServices {

    @NonNull
    private AnimeService source;

    @NonNull
    private YtDlp ytDlpService;

    @NonNull
    private AnilistService anilistService;

    @NonNull
    private PrintWriter out;

    @NonNull
    private PrintWriter err;

    @NonNull
    private UserAgentProvider userAgentProvider;

    @NonNull
    private OkHttpClient httpClient;

    @NonNull
    private final FFmpeg ffmpeg;

    @NonNull
    private final KitsuService kitsuService;

    public ProgramServices(
            @NonNull AnilistService anilistService, @NonNull AnimeService source,
            @NonNull YtDlp ytDlpService, @NonNull PrintWriter out, @NonNull PrintWriter err,
            @NonNull UserAgentProvider userAgentProvider, @NonNull OkHttpClient httpClient,
            @NonNull FFmpeg ffmpeg, @NonNull KitsuService kitsuService) {
        this.anilistService = anilistService;
        this.source = source;
        this.ytDlpService = ytDlpService;
        this.out = out;
        this.err = err;
        this.userAgentProvider = userAgentProvider;
        this.httpClient = httpClient;
        this.ffmpeg = ffmpeg;
        this.kitsuService = kitsuService;
    }

    @NonNull
    public AnimeService getSource() {
        return source;
    }

    @NonNull
    public YtDlp getYtDlpService() {
        return ytDlpService;
    }

    @NonNull
    public AnilistService getAnilistService() {
        return anilistService;
    }

    @NonNull
    public PrintWriter getOut() {
        return out;
    }

    @NonNull
    public PrintWriter getErr() {
        return err;
    }

    @NonNull
    public UserAgentProvider getUserAgentProvider() {
        return userAgentProvider;
    }

    public @NonNull OkHttpClient getHttpClient() {
        return httpClient;
    }

    public @NonNull FFmpeg getFfmpeg() {
        return ffmpeg;
    }

    public @NonNull KitsuService getKitsuService() {
        return kitsuService;
    }
}