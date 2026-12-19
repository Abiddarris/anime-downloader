package com.aabid.animedownloader.service.animedl;

import com.aabid.animedownloader.service.anilist.AnilistID;
import org.jspecify.annotations.NonNull;

import java.io.IOException;

public class StubDownloadArchive implements DownloadArchive {

    @Override
    public boolean archived(@NonNull AnilistID id, int episode) {
        return false;
    }

    @Override
    public void store(@NonNull AnilistID id, int episode) throws IOException {
    }
}
