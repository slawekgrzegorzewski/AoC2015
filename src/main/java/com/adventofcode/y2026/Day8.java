package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;

public class Day8 {
    private final Parameters parameters;


    public Day8() throws IOException {
        this.parameters = Input.day8();
    }

    String part1() {
        return generatePassword(parameters);
    }

    String part2() {
        return generatePassword(
                new Parameters(
                        parameters.seed(),
                        parameters.passwordStart() + 100000000000000L,
                        parameters.passwordLength()));
    }

    private String generatePassword(Parameters parameters) {
        char[] password = new char[parameters.passwordLength()];
        long from = parameters.passwordStart() - 1;
        buildPassword(from, from + password.length - 1, parameters.seed(), 0, 1, password);
        return new String(password);
    }

    private void buildPassword(long from, long to, String seed, int targetIndex, int targetStep, char[] password) {
        int seedLength = seed.length();
        while (from <= to && from < seedLength) {
            password[targetIndex] = seed.charAt((int) from);
            from++;
            targetIndex += targetStep;
        }

        while (from <= to) {
            long rangeNumber = currentRangeNumber(from, seedLength);
            long rangeStart = rangeFirstIndex(rangeNumber, seedLength);
            long rangeEnd = rangeStart + rangeNumber - 1;
            long end = Math.min(to, rangeEnd);
            int length = Math.toIntExact(end - from + 1);
            long sourceFrom = 2 * rangeNumber - 2 - (end - rangeStart);

            buildPassword(
                    sourceFrom,
                    sourceFrom + length - 1,
                    seed,
                    targetIndex + (length - 1) * targetStep,
                    -targetStep,
                    password);

            from = end + 1;
            targetIndex += length * targetStep;
        }
    }

    private static int currentRangeNumber(long index, int initialOffset) {
        return (int) Math.ceil((Math.sqrt(8 * (index - initialOffset + 1) + 1) - 1) / 2);
    }

    private static long rangeFirstIndex(long rangeNumber, int initialOffset) {
        return Math.divideExact(rangeNumber * (rangeNumber - 1), 2) + initialOffset;
    }

    public record Parameters(String seed, long passwordStart, int passwordLength) {
    }
}
