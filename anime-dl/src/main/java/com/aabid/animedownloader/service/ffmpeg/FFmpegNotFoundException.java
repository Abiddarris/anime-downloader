package com.aabid.animedownloader.service.ffmpeg;

import java.io.IOException;

public class FFmpegNotFoundException extends IOException {

    public FFmpegNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
