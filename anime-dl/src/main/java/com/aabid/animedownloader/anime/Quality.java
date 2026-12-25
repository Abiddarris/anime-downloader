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
package com.aabid.animedownloader.anime;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class Quality {

    @NonNull
    private final String name;

    @NonNull
    private final StreamType type;

    private final int resolution;

    @NonNull
    private final String videoStream;

    @Nullable
    private final String audioStream;

    public Quality(@NonNull String name, @NonNull StreamType type, int resolution,
                   @NonNull String videoStream, @Nullable String audioStream) {
        this.name = name;
        this.type = type;
        this.resolution = resolution;
        this.videoStream = videoStream;
        this.audioStream = audioStream;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public int getResolution() {
        return resolution;
    }

    public @NonNull StreamType getType() {
        return type;
    }

    public @NonNull String getVideoStream() {
        return videoStream;
    }

    public @Nullable String getAudioStream() {
        return audioStream;
    }

    @Override
    public String toString() {
        return name;
    }
}