package com.aabid.animedownloader.utils.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class NewFormatterIntegerPaddingTest {

    @ParameterizedTest
    @CsvSource({
        "2, '8', '08'",
        "3, '8', '008'",
        "2, '12', '12'",
        "2, '120', '120'",
        "2, '-3', '-3'",
        "3, '-3', '-  03'",
        "2, '-120', '-120'",
        "2, 'OVA', 'OVA'",
        "2, 'Special', 'Special'",
        "2, '12.5', '12.5'",
        "2, '08', '08'",
        "2, '', ''"
    })
    void appliesZeroPaddingToIntegersAndLeavesNonNumericValuesIntact(
        int width,
        String input,
        String expected
    ) {
        IntegerPaddingTransformation transformation = new IntegerPaddingTransformation(width);
        assertEquals(expected, transformation.apply(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{episode:02:upper}",
        "{episode:upper:02}",
        "{episode:02:lower}",
        "{episode:lower:02}",
        "{episode:02:>4}",
        "{episode:>4:02}",
        "{episode:02:<4}",
        "{episode:<4:02}",
        "{episode:02:20}",
        "{episode:20:02}"
    })
    void rejectsIntegerPaddingCombinedWithOtherTransforms(String template) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter(template).format(Map.of("episode", "8"))
        );

        assertNotNull(exception.getMessage());
        assertTrue(
            exception.getMessage().toLowerCase().contains("padding")
                || exception.getMessage().toLowerCase().contains("transformation"),
            "Unexpected error message: " + exception.getMessage()
        );
    }

    @Test
    void rejectsDuplicateIntegerPaddingInSameBranch() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{episode:02:03}").format(Map.of("episode", "8"))
        );
    }

    @Test
    void allowsIntegerPaddingInOneBranchAndTransformsInFallbackBranch() {
        NewFormatter formatter = new NewFormatter("{episode:02|special:upper}");
        String paddedEpisode = formatter.format(Map.of("episode", "8", "special", "ova"));
        String upperFallback = formatter.format(Map.of("episode", "", "special", "ova"));

        assertEquals("08", paddedEpisode);
        assertEquals("OVA", upperFallback);
    }
}