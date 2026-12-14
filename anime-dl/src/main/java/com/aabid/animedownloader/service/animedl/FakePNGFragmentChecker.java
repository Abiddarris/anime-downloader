package com.aabid.animedownloader.service.animedl;

import io.lindstrom.m3u8.model.MediaPlaylist;
import io.lindstrom.m3u8.model.MediaSegment;
import io.lindstrom.m3u8.parser.MediaPlaylistParser;
import io.lindstrom.m3u8.parser.PlaylistParserException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

class FakePNGFragmentChecker {

    private static final Logger log = LoggerFactory.getLogger(FakePNGFragmentChecker.class);
    private static final MediaPlaylistParser parser = new MediaPlaylistParser();
    private static final byte[] PNG_SIGNATURES = {
            (byte)0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    static boolean hasFakePNGFragment(@NonNull OkHttpClient client, @NonNull String link,
                                      @NonNull List<String> headers) throws IOException {
        Request playlistRequest = createRequest(link, headers);

        try (Response response = client.newCall(playlistRequest).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException(
                        "Failed to retrieve media playlist (HTTP " + response.code() + "): " + response.body().string()
                );
            }

            String m3u8 = response.body().string();

            MediaPlaylist playlist;
            try {
                playlist = parser.readPlaylist(m3u8);
            } catch (PlaylistParserException e) {
                throw new IOException("Unable to parse media playlist", e);
            }

            if (playlist.mediaSegments().isEmpty()) {
                throw new IOException("Media playlist contains no segments");
            }

            MediaSegment mediaSegment = playlist.mediaSegments().get(0);
            Request fragmentRequest = createRequest(mediaSegment.uri(), headers);

            try (Response fragmentResponse = client.newCall(fragmentRequest).execute()) {
                if (!fragmentResponse.isSuccessful()) {
                    throw new IOException(
                            "Failed to retrieve media segment (HTTP " + fragmentResponse.code() + "): " +
                            response.body().string()
                    );
                }

                byte[] header = fragmentResponse.body()
                        .byteStream()
                        .readNBytes(8);

                boolean isPng = Arrays.equals(header, PNG_SIGNATURES);

                if (isPng) {
                    log.info("Detected PNG signature in the first media segment");
                } else {
                    log.debug("First media segment has a valid, non-PNG header");
                }

                return isPng;
            }
        } catch (IOException e) {
            log.warn("Failed to check media playlist for PNG fragments: {}", e.getMessage());
            throw e;
        }
    }

    private static @NonNull Request createRequest(@NonNull String link, @NonNull List<String> headers) {
        Request.Builder builder = new Request.Builder()
                .url(link);

        for (String header : headers) {
            int semicolon = header.indexOf(":");
            if (semicolon == -1) {
                throw new IllegalArgumentException("Invalid header: " + header);
            }

            String name = header.substring(0, semicolon);
            String value = header.substring(semicolon + 1);

            builder.addHeader(name, value);
        }

        return builder.build();
    }

}
