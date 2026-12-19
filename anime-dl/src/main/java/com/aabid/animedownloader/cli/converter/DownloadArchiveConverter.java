package com.aabid.animedownloader.cli.converter;

import com.aabid.animedownloader.service.animedl.DownloadArchive;
import com.aabid.animedownloader.service.animedl.FileDownloadArchive;
import picocli.CommandLine;

import java.nio.file.Path;

public class DownloadArchiveConverter implements CommandLine.ITypeConverter<DownloadArchive> {

    @Override
    public DownloadArchive convert(String value) throws Exception {
        return new FileDownloadArchive(Path.of(value));
    }
}
