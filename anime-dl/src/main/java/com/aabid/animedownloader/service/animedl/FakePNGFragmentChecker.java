package com.aabid.animedownloader.service.animedl;

import io.lindstrom.m3u8.model.MediaPlaylist;
import io.lindstrom.m3u8.model.MediaSegment;
import io.lindstrom.m3u8.parser.MediaPlaylistParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

class FakePNGFragmentChecker {

    private static final byte[] PNG_SIGNATURES = {
            (byte)0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    static boolean hasFakePNGFragment(@NonNull OkHttpClient client, @NonNull String link,
                                      @NonNull List<String> headers) throws IOException {
        Request request = createRequest(link, headers);
        try (Response response = client.newCall(request).execute()) {
            String m3u8 = response.body().string();

            MediaPlaylistParser parser = new MediaPlaylistParser();
            MediaPlaylist playlist = parser.readPlaylist(m3u8);
            MediaSegment mediaSegment = playlist.mediaSegments().get(0);
            Request fragment = createRequest(mediaSegment.uri(), headers);
            try (Response fragmentResponse = client.newCall(fragment).execute()) {
                byte[] bytes = fragmentResponse.body().byteStream().readNBytes(8);
                return Arrays.equals(bytes, PNG_SIGNATURES);
            }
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

        Request request = builder.build();
        return request;
    }

}
