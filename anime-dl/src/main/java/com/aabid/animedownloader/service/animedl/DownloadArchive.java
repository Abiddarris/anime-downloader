package com.aabid.animedownloader.service.animedl;

import com.aabid.animedownloader.service.anilist.AnilistID;
import org.jspecify.annotations.NonNull;

import java.io.IOException;

public interface DownloadArchive {

    boolean archived(@NonNull AnilistID id, int episode);

    void store(@NonNull AnilistID id, int episode) throws IOException;

}
