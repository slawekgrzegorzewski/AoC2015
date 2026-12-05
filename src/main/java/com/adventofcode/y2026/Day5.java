package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day5 {

    private final List<String> availableButtons;

    public Day5() throws IOException {
        this.availableButtons = Input.day5();
    }

    long part1() {
        Set<Integer> possibleValues = new HashSet<>();
        for (String button1 : availableButtons) {
            int value1 = performButtonPress(0, button1);
            possibleValues.add(value1);
            for (String button2 : availableButtons) {
                int value2 = performButtonPress(value1, button2);
                possibleValues.add(value2);
                for (String button3 : availableButtons) {
                    possibleValues.add(performButtonPress(value2, button3));
                }
            }
        }
        return possibleValues.stream().mapToLong(Long::valueOf).sum();
    }

    long part2() {
        Set<Integer> checkedValues = new HashSet<>();
        ArrayDeque<Integer> valuesToCheck = new ArrayDeque<>();
        checkedValues.add(0);
        valuesToCheck.add(0);
        while (!valuesToCheck.isEmpty()) {
            int value = valuesToCheck.removeFirst();
            for (String button : availableButtons) {
                int newValue = performButtonPress(value, button);
                if (checkedValues.add(newValue)) {
                    valuesToCheck.add(newValue);
                }
            }
        }
        return checkedValues.stream().mapToLong(Long::valueOf).sum();
    }

    public static int performButtonPress(int value, String button) {
        int previousValue = value;
        value = switch (button.length()) {
            case 1 -> value < 1000 ? value * 10 + (button.charAt(0) - '0') : value;
            case 2 -> button.charAt(0) == '*'
                    ? value * (button.charAt(1) - '0')
                    : value / (button.charAt(1) - '0');
            case 3 -> value < 4096 ? convertToOctal(value) : value;
            case 4 -> button.charAt(0) == 'b'
                    ? value / 10 :
                    replaceDigits(value, button.charAt(0) - '0', button.charAt(3) - '0');
            default -> throw new IllegalArgumentException("Invalid button length: " + button.length());
        };
        return value > 9999 ? previousValue : value;
    }

    public static int replaceDigits(int value, int from, int to) {
        if (from == to)
            return value;
        int newValue = 0;
        int multiplier = 1;
        do {
            int digit = value % 10;
            newValue += (digit == from ? to : digit) * multiplier;
            value /= 10;
            multiplier *= 10;
        } while (value > 0);
        return newValue;
    }

    private static int convertToOctal(int value) {
        int octal = 0;
        int multiplier = 1;
        while (value > 0) {
            octal += value % 8 * multiplier;
            value /= 8;
            multiplier *= 10;
        }
        return octal;
    }
}
