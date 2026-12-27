package io.github.logeshlodi.jenkins;

import static java.util.Objects.requireNonNull;

import java.util.List;

/**
 * Swaps two strings in two ways: with a temporary variable, and without one (a common
 * interview puzzle).
 *
 * <p>This is the small application that every pipeline in this repository builds, tests,
 * packages and runs. Jenkins is the topic; the code only has to be real enough to show a
 * build that compiles, a test report, an archived jar and a program that runs.
 *
 * <p>What changed from the 2022 version, and why:
 * <ul>
 *   <li>The class lived in the default package. Classes in the default package cannot be
 *       imported by other packages, so it now lives in {@code io.github.logeshlodi.jenkins}.</li>
 *   <li>The two strings were instance fields that both methods changed. The second demo
 *       therefore started from the result of the first one. Each method now takes its
 *       input and returns a new {@link Pair}, so the methods do not depend on each other
 *       and are easy to test.</li>
 *   <li>Both methods printed instead of returning a value, so nothing could be asserted.
 *       Printing now happens only in {@link #main(String[])}.</li>
 *   <li>{@code withoutThirdVariable} is now {@code swapWithoutThirdVariable}, so both
 *       methods start with the verb.</li>
 *   <li>{@code null} input used to become the text {@code "null"} through string
 *       concatenation. It is now rejected with a clear message.</li>
 * </ul>
 */
public final class SwapStringExample {

    /** The two values after a swap. A record keeps the result immutable. */
    public record Pair(String first, String second) {

        public Pair {
            requireNonNull(first, "first must not be null");
            requireNonNull(second, "second must not be null");
        }

        @Override
        public String toString() {
            return first + " " + second;
        }
    }

    private SwapStringExample() {
        // Only static methods: no instances needed.
    }

    /**
     * The classic swap: keep one value in a temporary variable while the other moves.
     * Easy to read and works for any type, so this is the version to use in real code.
     */
    public static Pair swapWithTemp(String first, String second) {
        String firstValue = requireNonNull(first, "first must not be null");
        String secondValue = requireNonNull(second, "second must not be null");

        String temp = firstValue;
        firstValue = secondValue;
        secondValue = temp;

        return new Pair(firstValue, secondValue);
    }

    /**
     * The interview puzzle: swap without a third variable by joining the strings and cutting
     * them apart again. It builds a new, longer string on the way, so it is slower and uses
     * more memory than {@link #swapWithTemp(String, String)}. It shows how
     * {@link String#substring} works, not how to swap in production.
     */
    public static Pair swapWithoutThirdVariable(String first, String second) {
        String firstValue = requireNonNull(first, "first must not be null");
        String secondValue = requireNonNull(second, "second must not be null");

        firstValue = firstValue + secondValue;   // "LogeshLodi"
        // "Logesh": everything before the old secondValue
        secondValue = firstValue.substring(0, firstValue.length() - secondValue.length());
        // "Lodi": everything after the old firstValue
        firstValue = firstValue.substring(secondValue.length());

        return new Pair(firstValue, secondValue);
    }

    /** The lines that {@link #main(String[])} prints, kept separate so a test can check them. */
    static List<String> demo(String first, String second) {
        return List.of(
                "Before:                   " + new Pair(first, second),
                "Swap with temp:           " + swapWithTemp(first, second),
                "Swap without third value: " + swapWithoutThirdVariable(first, second));
    }

    /**
     * Prints both swaps. With two arguments it swaps those, otherwise the original example
     * values: {@code java -jar target/learn-jenkins-pipelines.jar Hello World}.
     */
    public static void main(String[] args) {
        String first = args.length == 2 ? args[0] : "Logesh";
        String second = args.length == 2 ? args[1] : "Lodi";
        demo(first, second).forEach(System.out::println);
    }
}
