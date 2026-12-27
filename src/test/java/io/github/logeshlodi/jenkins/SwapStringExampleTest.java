package io.github.logeshlodi.jenkins;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import io.github.logeshlodi.jenkins.SwapStringExample.Pair;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests for {@link SwapStringExample}. Jenkins reads the XML report these tests leave in
 * target/surefire-reports and shows it as the build's Test Result page.
 */
class SwapStringExampleTest {

    /** A swap method, so every case can run against both of them. */
    @FunctionalInterface
    interface Swap {
        Pair apply(String first, String second);
    }

    static Stream<Named<Swap>> swaps() {
        return Stream.of(
                Named.of("with temp", SwapStringExample::swapWithTemp),
                Named.of("without third variable", SwapStringExample::swapWithoutThirdVariable));
    }

    static Stream<Arguments> cases() {
        // Each case: first, second. The empty string and equal values are the edge cases
        // where the substring trick could go wrong; "ab"/"b" overlaps at the join.
        String[][] values = {
            {"Logesh", "Lodi"},
            {"Hello", "World"},
            {"", "Jenkins"},
            {"Jenkins", ""},
            {"", ""},
            {"same", "same"},
            {"ab", "b"},
            {"b", "ab"},
            {"நன்றி", "धन्यवाद"},
        };
        return swaps().flatMap(swap -> Stream.of(values)
                .map(pair -> Arguments.of(swap, pair[0], pair[1])));
    }

    @ParameterizedTest(name = "{0}: \"{1}\" and \"{2}\"")
    @MethodSource("cases")
    @DisplayName("swaps the two values")
    void swapsTheTwoValues(Swap swap, String first, String second) {
        Pair result = swap.apply(first, second);

        assertThat(result.first()).isEqualTo(second);
        assertThat(result.second()).isEqualTo(first);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"first, Lodi", "second, Logesh"})
    @DisplayName("rejects null instead of printing the text \"null\"")
    void rejectsNull(String nullArgument, String other) {
        String first = "first".equals(nullArgument) ? null : other;
        String second = "second".equals(nullArgument) ? null : other;

        assertThatNullPointerException()
                .isThrownBy(() -> SwapStringExample.swapWithTemp(first, second))
                .withMessage(nullArgument + " must not be null");
        assertThatNullPointerException()
                .isThrownBy(() -> SwapStringExample.swapWithoutThirdVariable(first, second))
                .withMessage(nullArgument + " must not be null");
    }

    @Test
    @DisplayName("each demo starts from the original values")
    void demoStartsEachSwapFromTheOriginalValues() {
        // In the 2022 version the second swap started from the first swap's result.
        assertThat(SwapStringExample.demo("Logesh", "Lodi")).containsExactly(
                "Before:                   Logesh Lodi",
                "Swap with temp:           Lodi Logesh",
                "Swap without third value: Lodi Logesh");
    }
}
