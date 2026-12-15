package com.aabid.animedownloader.service.kitsu;

import java.io.IOException;

public class KitsuException extends IOException {

    public KitsuException() {
    }

    public KitsuException(String message) {
        super(message);
    }

    public KitsuException(String message, Throwable cause) {
        super(message, cause);
    }
}
