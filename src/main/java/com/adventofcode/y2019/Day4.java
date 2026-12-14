package com.adventofcode.y2019;

import com.adventofcode.utils.IntegerRange;
import com.adventofcode.y2019.input.Input;

import java.io.IOException;
import java.util.stream.IntStream;

public class Day4 {
    private final IntegerRange<Integer> range;


    public Day4() throws IOException {
        this.range = Input.day4();
    }

    long part1() {
        return countValidPasswords(false);
    }

    long part2() {
        return countValidPasswords(true);
    }

    private long countValidPasswords(boolean part2) {
        return IntStream.rangeClosed(range.from(), range.to())
                .filter(number -> isValid(digitsOf(number), part2))
                .count();
    }

    private int[] digitsOf(int i) {
        int[] digits = new int[6];
        for (int position = digits.length - 1; position >= 0; position--) {
            digits[position] = i % 10;
            i /= 10;
        }
        return digits;
    }

    private boolean isValid(int[] digits, boolean part2) {
        int groupLength = 1;
        boolean anyGroupSatisfied = false;
        for (int position = 1; position <= digits.length; position++) {
            if(position < digits.length) {
                if (digits[position - 1] > digits[position]) {
                    return false;
                }
                if (digits[position - 1] == digits[position]) {
                    groupLength++;
                    continue;
                }
            }
            if (part2 ? groupLength == 2 : groupLength >= 2) {
                anyGroupSatisfied = true;
            }
            groupLength = 1;
        }
        return anyGroupSatisfied;
    }
}
