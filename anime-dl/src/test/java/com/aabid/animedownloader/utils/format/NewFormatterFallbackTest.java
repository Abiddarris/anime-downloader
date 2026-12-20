package com.aabid.animedownloader.utils.format;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class NewFormatterFallbackTest {

    @Test
    void shouldUseFirstPresentValueInFallbackChain() {
        NewFormatter formatter = new NewFormatter(
            "{first|second|third}");

        assertEquals(
            "one",
            formatter.format(Map.of("first", "one", "second", "two", "third", "three"))
        );

        assertEquals(
            "two",
            formatter.format(Map.of("first", "", "second", "two", "third", "three"))
        );

        Map<String, Object> variables = new HashMap<>();
        variables.put("first", null);
        variables.put("second", "");
        variables.put("third", "three");
        assertEquals(
            "three",
            formatter.format(variables)
        );
    }

    @Test
    void shouldReturnEmptyWhenAllFallbackBranchesAreMissingOrEmpty() {
        NewFormatter formatter = new NewFormatter(
            "[[{first|second}]]");

        assertEquals(
            "[null]",
            formatter.format(Map.of())
        );

        Map<String, Object> variables = new HashMap<>();
        variables.put("first", "");
        variables.put("second", null);
        assertEquals(
            "[null]",
            formatter.format(variables)
        );
    }

    @Test
    void shouldApplyTransformationsPerBranchWithTighterBinding() {
        NewFormatter formatter = new NewFormatter(
            "{english:upper:5|romaji}");

        assertEquals(
            "FRIER",
            formatter.format(Map.of("english", "Frieren", "romaji", "Sousou no Frieren"))
        );

        assertEquals(
            "Sousou no Frieren",
            formatter.format(Map.of("english", "", "romaji", "Sousou no Frieren"))
        );
    }

    @Test
    void shouldSupportIndependentTransformationsOnEachFallbackBranch() {
        NewFormatter formatter = new NewFormatter(
            "{primary:upper|fallback:lower}");

        assertEquals(
            "ALPHA",
            formatter.format(Map.of("primary", "alpha", "fallback", "BETA"))
        );

        assertEquals(
            "beta",
            formatter.format(Map.of("primary", "", "fallback", "BETA"))
        );
    }

    @Test
    void shouldEvaluateFallbackChainAsConditionalCondition() {
        NewFormatter formatter = new NewFormatter(
            "{english|romaji}[Has title][No title]");

        assertEquals(
            "Has title",
            formatter.format(Map.of("english", "Frieren"))
        );

        assertEquals(
            "Has title",
            formatter.format(Map.of("english", "", "romaji", "Sousou no Frieren"))
        );

        assertEquals(
            "No title",
            formatter.format(Map.of("english", "", "romaji", ""))
        );
    }

    @Test
    void shouldAllowFallbackChainInsideConditionalBodyAndElseBranch() {
        NewFormatter formatter = new NewFormatter(
            "{title|fallback}[Title: {title|fallback}](Missing)");

        assertEquals(
            "Title: K-ON!!",
            formatter.format(Map.of("title", "", "fallback", "K-ON!!"))
        );

        assertEquals(
            "Missing",
            formatter.format(Map.of())
        );
    }

    @Test
    void shouldRejectEmptyFallbackBranch() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{first|}")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{|second}")
        );
    }

    @Test
    void shouldRejectFallbackExpressionWithOnlyDelimiters() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{|}")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{|||}")
        );
    }
}
