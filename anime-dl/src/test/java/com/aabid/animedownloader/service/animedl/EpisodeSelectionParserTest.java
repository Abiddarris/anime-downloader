
package com.aabid.animedownloader.service.animedl;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EpisodeSelectionParserTest {

    // Valid selections

    @Test
    void shouldParseSingleEpisode() {
        assertArrayEquals(
                new int[]{5},
                EpisodeSelectionParser.getEpisodes("5")
        );
    }

    @Test
    void shouldParseMultipleEpisodes() {
        assertArrayEquals(
                new int[]{1, 3, 5},
                EpisodeSelectionParser.getEpisodes("1,3,5")
        );
    }

    @Test
    void shouldExpandEpisodeRange() {
        assertArrayEquals(
                new int[]{1, 2, 3, 4, 5},
                EpisodeSelectionParser.getEpisodes("1-5")
        );
    }

    @Test
    void shouldParseMixedEpisodesAndRanges() {
        assertArrayEquals(
                new int[]{1, 2, 3, 5, 7, 8, 9},
                EpisodeSelectionParser.getEpisodes("1-3,5,7-9")
        );
    }

    @Test
    void shouldParseRangeContainingSingleEpisode() {
        assertArrayEquals(
                new int[]{5},
                EpisodeSelectionParser.getEpisodes("5-5")
        );
    }

    @Test
    void shouldPreserveDuplicateEpisodes() {
        assertArrayEquals(
                new int[]{1, 2, 3, 2, 5},
                EpisodeSelectionParser.getEpisodes("1-3,2,5")
        );
    }

    @Test
    void shouldIgnoreSurroundingWhitespace() {
        assertArrayEquals(
                new int[]{1, 2, 3, 5},
                EpisodeSelectionParser.getEpisodes(" 1 - 3 , 5 ")
        );
    }

    @Test
    void shouldParsePositiveIntegerWithLeadingPlus() {
        assertArrayEquals(
                new int[]{5},
                EpisodeSelectionParser.getEpisodes("+5")
        );
    }

    // Empty input

    @Test
    void shouldRejectEmptyInput() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("")
        );
    }

    @Test
    void shouldRejectWhitespaceOnlyInput() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("   ")
        );
    }

    // Invalid comma-separated selections

    @Test
    void shouldRejectEmptyComponent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1,,3")
        );
    }

    @Test
    void shouldRejectLeadingComma() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes(",1")
        );
    }

    @Test
    void shouldRejectTrailingComma() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1,")
        );
    }

    @Test
    void shouldRejectOnlyComma() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes(",")
        );
    }

    // Invalid ranges

    @Test
    void shouldRejectRangeWithoutValues() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("-")
        );
    }

    @Test
    void shouldRejectRangeWithoutStartingEpisode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("-5")
        );
    }

    @Test
    void shouldRejectRangeWithoutEndingEpisode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("5-")
        );
    }

    @Test
    void shouldRejectRangeWithMultipleSeparators() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1-2-3")
        );
    }

    @Test
    void shouldRejectRangeWithTrailingSeparator() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1-2-")
        );
    }

    @Test
    void shouldRejectRangeWithLeadingSeparator() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("-1-2")
        );
    }

    @Test
    void shouldRejectDescendingRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("5-1")
        );
    }

    // Invalid episode numbers

    @Test
    void shouldRejectZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("0")
        );
    }

    @Test
    void shouldRejectNegativeEpisodeNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("-5")
        );
    }

    @Test
    void shouldRejectNegativeEpisodeInRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1--5")
        );
    }

    @Test
    void shouldRejectNonNumericEpisode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("abc")
        );
    }

    @Test
    void shouldRejectNonNumericRangeStart() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("abc-5")
        );
    }

    @Test
    void shouldRejectNonNumericRangeEnd() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1-abc")
        );
    }

    @Test
    void shouldRejectDecimalEpisode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1.5")
        );
    }

    @Test
    void shouldRejectIntegerOverflow() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("2147483648")
        );
    }

    @Test
    void shouldRejectIntegerOverflowInRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("1-2147483648")
        );
    }

    // Exception messages

    @Test
    void shouldIncludeInvalidNumberInExceptionMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("abc")
        );

        assertTrue(exception.getMessage().contains("abc"));
    }

    @Test
    void shouldIncludeInvalidRangeInExceptionMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> EpisodeSelectionParser.getEpisodes("5-1")
        );

        assertTrue(exception.getMessage().contains("5-1"));
    }
}
