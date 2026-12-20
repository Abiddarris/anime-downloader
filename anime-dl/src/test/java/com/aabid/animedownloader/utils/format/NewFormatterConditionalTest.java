
package com.aabid.animedownloader.utils.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class NewFormatterConditionalTest {

    @Test
    void shouldRenderContentWhenConditionIsPresent() {
        NewFormatter formatter = new NewFormatter(
                "{name}[Hello, {name}!]");

        assertEquals(
                "Hello, Alice!",
                formatter.format(Map.of("name", "Alice"))
        );
    }

    @Test
    void shouldOmitContentWhenConditionIsEmpty() {
        NewFormatter formatter = new NewFormatter(
                "Before{name}[ conditional]After");

        assertEquals(
                "BeforeAfter",
                formatter.format(Map.of("name", ""))
        );
    }

    @Test
    void shouldOmitContentWhenConditionIsNull() {
        NewFormatter formatter = new NewFormatter(
                "Before{name}[ conditional]After");

        Map<String, Object> variables = new HashMap<>();
        variables.put("name", null);
        assertEquals(
                "BeforeAfter",
                formatter.format(variables)
        );
    }

    @Test
    void shouldOmitContentWhenConditionIsMissing() {
        NewFormatter formatter = new NewFormatter(
                "Before{name}[ conditional]After");

        assertEquals(
                "BeforeAfter",
                formatter.format(Map.of())
        );
    }

    @Test
    void shouldPreserveSurroundingLiterals() {
        NewFormatter formatter = new NewFormatter(
                "Start {name}[ - {name}] End");

        assertEquals(
                "Start  - Alice End",
                formatter.format(Map.of("name", "Alice"))
        );
    }

    @Test
    void shouldEvaluateMultipleConditionsIndependently() {
        NewFormatter formatter = new NewFormatter(
                "{first}[First] {second}[Second]");

        assertEquals(
                "First ",
                formatter.format(Map.of(
                        "first", "yes",
                        "second", ""
                ))
        );
    }

    @Test
    // @Disabled("Nested conditionals are not fully supported yet")
    void shouldEvaluateNestedConditions() {
        NewFormatter formatter = new NewFormatter(
                "{first}[First{second}( and second)]");

        assertEquals(
                "First and second",
                formatter.format(Map.of(
                        "first", "yes",
                        "second", "yes"
                ))
        );

        assertEquals(
                "First",
                formatter.format(Map.of(
                        "first", "yes",
                        "second", ""
                ))
        );

        assertEquals(
                "",
                formatter.format(Map.of(
                        "first", "",
                        "second", "yes"
                ))
        );
    }

    @Test
    void shouldEvaluateConditionAfterTransformation() {
        NewFormatter formatter = new NewFormatter(
                "{name:upper}[PRESENT]");

        assertEquals(
                "PRESENT",
                formatter.format(Map.of("name", "alice"))
        );
    }

    @Test
    void shouldAllowEmptyConditionalContent() {
        NewFormatter formatter = new NewFormatter(
                "Before{name}[]After");

        assertEquals(
                "BeforeAfter",
                formatter.format(Map.of("name", "Alice"))
        );
    }

    @Test
    void shouldTreatFalseAndZeroAsPresentValues() {
        NewFormatter formatter = new NewFormatter(
                "{value}[Present]");

        assertEquals(
                "Present",
                formatter.format(Map.of("value", false))
        );

        assertEquals(
                "Present",
                formatter.format(Map.of("value", 0))
        );
    }

    @Test
    void shouldEscapeRepeatedBraces() {
        NewFormatter formatter = new NewFormatter(
                "{{name}}");

        assertEquals(
                "{name}",
                formatter.format(Map.of())
        );
    }

    @Test
    void shouldEscapeRepeatedBrackets() {
        NewFormatter formatter = new NewFormatter(
                "Before [[content]] After");

        assertEquals(
                "Before [content] After",
                formatter.format(Map.of())
        );
    }

    @Test
    void shouldRejectConditionalWithoutCondition() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new NewFormatter("[content]")
        );
    }

    @Test
    void shouldRejectUnclosedConditional() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new NewFormatter("{condition}[content")
        );
    }

    @Test
    void shouldRejectUnclosedVariable() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new NewFormatter("{condition")
        );
    }

    @Test
    void shouldRejectEmptyVariable() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new NewFormatter("{}[content]")
        );
    }

    @Test
    void shouldRejectClosingBracketWithoutOpeningBracket() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new NewFormatter("content]")
        );
    }

    @Test
    void shouldRejectClosingBraceWithoutOpeningBrace() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new NewFormatter("content}")
        );
    }

    @Test
    void shouldRenderParenthesesConditional() {
        NewFormatter formatter = new NewFormatter(
                "{name}(Hello, {name}!)"
        );

        assertEquals(
                "Hello, Alice!",
                formatter.format(Map.of("name", "Alice"))
        );
    }

    @Test
    void shouldOmitParenthesesConditionalWhenConditionIsEmpty() {
        NewFormatter formatter = new NewFormatter(
                "Before{name}( conditional)After"
        );

        assertEquals(
                "BeforeAfter",
                formatter.format(Map.of("name", ""))
        );
    }

    @Test
    void shouldAllowEmptyParenthesesConditionalContent() {
        NewFormatter formatter = new NewFormatter(
                "Before{name}()After"
        );

        assertEquals(
                "BeforeAfter",
                formatter.format(Map.of("name", "Alice"))
        );
    }

    @Test
    void shouldEvaluateNestedSquareConditionalInsideParentheses() {
        NewFormatter formatter = new NewFormatter("{first}(First{second}[ and second])");

        assertEquals(
                "First and second",
                formatter.format(Map.of(
                        "first", "yes",
                        "second", "yes"
                ))
        );

        assertEquals(
                "First",
                formatter.format(Map.of(
                        "first", "yes",
                        "second", ""
                ))
        );

        assertEquals(
                "",
                formatter.format(Map.of(
                        "first", "",
                        "second", "yes"
                ))
        );
    }

    @Test
    void shouldRejectParenthesesConditionalWithoutCondition() {
        assertThrows(IllegalArgumentException.class, () -> new NewFormatter("(content)"));
    }

    @Test
    void shouldRejectUnclosedParenthesesConditional() {
        assertThrows(IllegalArgumentException.class, () -> new NewFormatter("{condition}(content"));
    }

    @Test
    void shouldRejectClosingParenthesisWithoutOpeningParenthesis() {
        assertThrows(IllegalArgumentException.class, () -> new NewFormatter("content)"));
    }

    @Test
    void shouldRejectMismatchedConditionalDelimiters() {
        assertThrows(IllegalArgumentException.class, () -> new NewFormatter("{first}[First{second}( second]"));
    }

    @Test
    void shouldEscapeRepeatedParentheses() {
        NewFormatter formatter = new NewFormatter(
                "Before ((content)) After"
        );

        assertEquals(
                "Before (content) After",
                formatter.format(Map.of())
        );
    }

    @Test
    void shouldRenderIfBranchWhenConditionIsPresentWithElseBlock() {
        NewFormatter formatter = new NewFormatter(
            "{name}[Hello, {name}!][Hello, guest!]");

        assertEquals(
            "Hello, Alice!",
            formatter.format(Map.of("name", "Alice"))
        );
    }

    @Test
    void shouldRenderElseBranchWhenConditionIsEmptyNullOrMissing() {
        NewFormatter formatter = new NewFormatter(
            "{name}[Hello, {name}!][Hello, guest!]");

        assertEquals(
            "Hello, guest!",
            formatter.format(Map.of("name", ""))
        );

        Map<String, Object> variables = new HashMap<>();
        variables.put("name", null);
        assertEquals(
            "Hello, guest!",
            formatter.format(variables)
        );

        assertEquals(
            "Hello, guest!",
            formatter.format(Map.of())
        );
    }

    @Test
    void shouldRenderElseBlockWithParentheses() {
        NewFormatter formatter = new NewFormatter(
            "{name}({name})(Unknown)");

        assertEquals(
            "Alice",
            formatter.format(Map.of("name", "Alice"))
        );

        assertEquals(
            "Unknown",
            formatter.format(Map.of("name", ""))
        );
    }

    @Test
    void shouldAllowMixedDelimitersBetweenIfAndElseBlocks() {
        NewFormatter squareThenParen = new NewFormatter(
            "{name}[{name}](Unknown)");
        assertEquals(
            "Unknown",
            squareThenParen.format(Map.of("name", ""))
        );

        NewFormatter parenThenSquare = new NewFormatter(
            "{name}({name})[Unknown]");
        assertEquals(
            "Unknown",
            parenThenSquare.format(Map.of("name", ""))
        );
    }

    @Test
    void shouldAllowEmptyElseBlock() {
        NewFormatter formatter = new NewFormatter(
            "Before{name}[{name}][]After");

        assertEquals(
            "BeforeAliceAfter",
            formatter.format(Map.of("name", "Alice"))
        );

        assertEquals(
            "BeforeAfter",
            formatter.format(Map.of("name", ""))
        );
    }

    @Test
    void shouldEvaluateNestedConditionalInsideElseBlock() {
        NewFormatter formatter = new NewFormatter(
            "{first}[{first}]({second}[{second}][None])");

        assertEquals(
            "A",
            formatter.format(Map.of("first", "A", "second", "B"))
        );

        assertEquals(
            "B",
            formatter.format(Map.of("first", "", "second", "B"))
        );

        assertEquals(
            "None",
            formatter.format(Map.of("first", "", "second", ""))
        );
    }

    @Test
    void shouldPreserveSurroundingLiteralsWithElseBlock() {
        NewFormatter formatter = new NewFormatter(
            "Start {name}[{name}][N/A] End");

        assertEquals(
            "Start N/A End",
            formatter.format(Map.of("name", ""))
        );
    }

    @Test
    void shouldRejectUnclosedElseBlock() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{condition}[if][else")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{condition}(if)(else")
        );
    }

    @Test
    void shouldRejectExtraBlockAfterElseBlock() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new NewFormatter("{condition}[if][else][extra]")
        );
    }

}
