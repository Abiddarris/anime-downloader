package com.aabid.animedownloader.service.animedl;

import com.aabid.animedownloader.service.anilist.AnilistID;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

public class FileDownloadArchive implements DownloadArchive {

    private final Path file;
    private final Set<ArchiveEntry> entries = new HashSet<>();

    public FileDownloadArchive(Path file) throws IOException {
        this.file = file;

        if (Files.isDirectory(file)) {
            throw new IOException(file + " is a directory");
        }

        if (!Files.exists(file)) {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.createFile(file);

            return;
        }

        byte[] data = Files.readAllBytes(file);
        if (data.length == 0) {
            return;
        }

        if (data[data.length - 1] != '\n') {
            Files.writeString(file, "\n", StandardOpenOption.APPEND);
        }

        String[] lines = new String(data, StandardCharsets.UTF_8).split("\n");
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }

            String[] components = line.split(" ");
            if (components.length != 2) {
                throw new IllegalArgumentException(
                    "Invalid archive entry, expected '<anilistId> <episode>' but got: '" + line + "'"
                );
            }

            AnilistID anilistId = AnilistID.of(parseComponent(components[0], "anilistId"));
            int episode = parseComponent(components[1], "episode");

            entries.add(new ArchiveEntry(anilistId, episode));
        }
    }

    private static int parseComponent(String val, String componentName) {
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Invalid " + componentName + ": '" + val + "' is not a valid integer", e
            );
        }
    }

    @Override
    public boolean archived(@NonNull AnilistID id, int episode) {
        return entries.contains(new ArchiveEntry(id, episode));
    }

    @Override
    public synchronized void store(@NonNull AnilistID id, int episode) throws IOException {
        if (!entries.add(new ArchiveEntry(id, episode))) {
            return;
        }

        Files.writeString(file, id + " " + episode + "\n", StandardOpenOption.APPEND);
    }

    private record ArchiveEntry(@NonNull AnilistID id, int episode) {}
}
