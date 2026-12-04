package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;

public class Day4 {
    private final List<String> input;


    public Day4() throws IOException {
        this.input = Input.day4();
    }

    long part1() {
        return input.stream()
                .map(String::toCharArray)
                .mapToLong(Day4::findLengthOfMinimalInstructions)
                .sum();
    }

    long part2() {
        return findLengthOfMinimalInstructions(String.join("", input).toCharArray());
    }

    public static int findLengthOfMinimalInstructions(char[] barcode) {
        int length = 1;
        while (findInstructionsOfLength(barcode, length).isEmpty()) length++;
        return length;
    }

    public static Optional<String> findInstructionsOfLength(char[] barcode, int length) {
        StringBuilder instructionsBuilder = new StringBuilder();
        char currentChar;
        for (int i = 0; i < length; i++) {
            currentChar = '?';
            for (int j = i; j < barcode.length; j += length) {
                if (currentChar == '?') currentChar = barcode[j];
                else if (barcode[j] != '?' && currentChar != barcode[j]) return Optional.empty();
            }
            instructionsBuilder.append(currentChar);
        }
        return Optional.of(instructionsBuilder.toString());
    }

}
