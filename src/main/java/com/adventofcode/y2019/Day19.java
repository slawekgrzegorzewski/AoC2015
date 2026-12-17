package com.adventofcode.y2019;

import com.adventofcode.y2019.input.Input;
import com.adventofcode.y2019.intcode.IntcodeComputer;
import com.adventofcode.y2019.intcode.commands.Memory;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

public class Day19 {
    private final List<Long> program;

    public Day19() throws IOException {
        this.program = Input.day19();
    }

    long part1() {
        ArrayDeque<Integer> input = new ArrayDeque<>();
        List<Long> output = new ArrayList<>();
        int lastStartIndex = -1, lastEndIndex = -1;
        long count = 0;
        for (int y = 0; y < 50; y++) {
            if (lastStartIndex == -1) {
                for (int x = 0; x < 50; x++) {
                    long l = checkPoint(input, x, y, output);
                    if (l == 1) {
                        if (lastStartIndex == -1)
                            lastStartIndex = x;
                        else lastEndIndex = x;
                    } else if (lastStartIndex >= 0) {
                        break;
                    }
                }
                if (lastStartIndex >= 0) {
                    if (lastEndIndex < 0) {
                        lastEndIndex = lastStartIndex;
                    }
                    count += lastEndIndex - lastStartIndex + 1;
                }
            } else {
                while (lastStartIndex < 50 && checkPoint(input, lastStartIndex, y, output) == 0) lastStartIndex++;
                lastEndIndex = Math.max(lastEndIndex, lastStartIndex);
                while (lastEndIndex < 50 && checkPoint(input, lastEndIndex, y, output) == 1) lastEndIndex++;
                if (lastStartIndex == 50 && lastEndIndex == 50) {
                    lastStartIndex = -1;
                    lastEndIndex = -1;
                }
                if (lastStartIndex >= 0 && lastEndIndex >= 0) {
                    count += lastEndIndex - lastStartIndex;
                }
            }
        }
        return count;
    }

    long part2() {
        ArrayDeque<Integer> input = new ArrayDeque<>();
        List<Long> output = new ArrayList<>();
        int squareSize = 100;
        int lastStart = -1;
        boolean checkingRowIsOfAtLeastSquareSize = false;
        for (int y = squareSize - 1; ; y++) {
            int rowIndex = y - squareSize + 1;
            if (lastStart != -1) {
                lastStart--;
            }
            while (checkPoint(input, ++lastStart, y, output) == 0) ;
            if (!checkingRowIsOfAtLeastSquareSize) {
                checkingRowIsOfAtLeastSquareSize = checkPoint(input, lastStart + squareSize - 1, y, output) == 1;
                if (!checkingRowIsOfAtLeastSquareSize) {
                    y += squareSize - 1;
                    continue;
                }
            }
            if (checkPoint(input, lastStart + squareSize - 1, rowIndex, output) == 1) {
                return lastStart * 10000L + rowIndex;
            }
        }
    }

    private long checkPoint(ArrayDeque<Integer> input, int x, int y, List<Long> output) {
        input.clear();
        output.clear();
        input.addLast(x);
        input.addLast(y);
        executeProgram(new Memory<>(program, 0L),
                input::removeFirst,
                output::add);
        return output.getLast();
    }

    private void executeProgram(Memory<Long> memory, LongSupplier input, LongConsumer output) {
        try {
            new IntcodeComputer(false).execute(memory, input, output);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
