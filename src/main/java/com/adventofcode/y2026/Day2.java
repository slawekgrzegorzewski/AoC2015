package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;

public class Day2 {
    private final char[] input;

    public Day2() throws IOException {
        this.input = Input.day2();
    }

    public Day2(char[] input) {
        this.input = input;
    }

    long part1() {
        int currentIndex = 0;
        int rounds = 0;
        for (char nextStop : input) {
            int nextIndex = getCharIndex(nextStop);
            if (currentIndex >= nextIndex) {
                rounds++;
            }
            currentIndex = nextIndex;
        }
        return rounds * 6L + currentIndex;
    }

    long part2() {
        int minIndex = 6;
        for (char nextStop : input) {
            if (nextStop != 'r') {
                int nextStopIndex = getCharIndex(nextStop);
                if (nextStopIndex < minIndex) {
                    minIndex = nextStopIndex;
                    if (minIndex == 1) {
                        break;
                    }
                }
            }
        }
        return 6L * input.length - (6 - minIndex);
    }

    private static int getCharIndex(char c) {
        return switch (c) {
            case 'r' -> 0;
            case 'o' -> 1;
            case 'y' -> 2;
            case 'g' -> 3;
            case 'b' -> 4;
            case 'v' -> 5;
            default -> throw new IllegalStateException("Unexpected value: " + c);
        };
    }
}
