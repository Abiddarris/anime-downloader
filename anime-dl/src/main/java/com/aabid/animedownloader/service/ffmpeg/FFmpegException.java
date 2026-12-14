package com.aabid.animedownloader.service.ffmpeg;

import java.io.IOException;

public class FFmpegException extends IOException {

    public FFmpegException(String message) {
        super(message);
    }

    public FFmpegException(String message, Throwable cause) {
        super(message, cause);
    }
}
