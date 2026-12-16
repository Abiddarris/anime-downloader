
package com.aabid.animedownloader.service.animedl;

import java.util.ArrayList;
import java.util.List;

public class EpisodeSelectionParser {

    public static int[] getEpisodes(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Episode selection cannot be empty");
        }

        List<Integer> episodes = new ArrayList<>();
        String[] components = text.strip().split(",", -1);

        for (int i = 0; i < components.length; i++) {
            String component = components[i].strip();
            if (component.isEmpty()) {
                throw new IllegalArgumentException(
                        "Missing episode number or range after ',' at position " + (i + 1)
                );
            }

            String[] range = component.split("-", -1);
            if (range.length == 0) {
                throw new IllegalArgumentException("Expecting value before and after '-'");
            }

            if (range.length == 1) {
                if (component.contains("-")) {
                    throw new IllegalArgumentException("Expecting end value after '-'");
                }
                episodes.add(parseEpisode(range[0]));
                continue;
            }

            if (range.length != 2) {
                throw new IllegalArgumentException(
                        "Invalid episode range '" + component
                                + "': expected exactly one '-' separator"
                );
            }

            if (range[0].isBlank()) {
                throw new IllegalArgumentException(
                        "Missing starting episode in range '" + component + "'"
                );
            }

            if (range[1].isBlank()) {
                throw new IllegalArgumentException(
                        "Missing ending episode in range '" + component + "'"
                );
            }

            int start = parseEpisode(range[0]);
            int end = parseEpisode(range[1]);

            if (end < start) {
                throw new IllegalArgumentException(
                        "Invalid episode range '" + component
                                + "': ending episode must be greater than or equal to starting episode"
                );
            }

            for (int episode = start; episode <= end; episode++) {
                episodes.add(episode);
            }
        }

        return episodes.stream()
                .mapToInt(Integer::intValue)
                .toArray();
    }

    private static int parseEpisode(String value) {
        value = value.strip();

        try {
            int episode = Integer.parseInt(value);
            if (episode <= 0) {
                throw new IllegalArgumentException("Episode number must be greater than zero, but got '" + value + "'");
            }
            return episode;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid episode number '" + value + "': expected a positive integer",
                    e
            );
        }
    }
}
