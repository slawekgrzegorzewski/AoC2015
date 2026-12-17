package com.adventofcode.y2019;

import com.adventofcode.y2018.Day23;
import com.adventofcode.y2019.input.Input;
import com.adventofcode.y2019.intcode.IntcodeComputer;
import com.adventofcode.y2019.intcode.commands.Memory;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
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
        long count = 0;
        int[] firstIndex = new int[50];
        Arrays.fill(firstIndex, -1);
        for (int y = 0; y < 50; y++) {
            for (int x = (y == 0 ? 0 : firstIndex[y - 1]); x < 50; x++) {
                long l = checkPoint(input, x, y, output);
                if (l == 1) {
                    if (firstIndex[y] == -1) {
                        firstIndex[y] = x;
                    }
                    count++;
                } else if (firstIndex[y] > -1) {
                    break;
                }
            }
        }
        return count;
    }

    long part2() {
        ArrayDeque<Integer> input = new ArrayDeque<>();
        List<Long> output = new ArrayList<>();
        int squareSize = 100;
        List<Integer> firstIndex = new ArrayList<>(squareSize * squareSize);
        for (int y = squareSize - 1; ; y++) {
            int rowIndex = y - squareSize + 1;
            int startFrom = rowIndex == 0 ? 0 : firstIndex.get(rowIndex - 1);
            for (int x = startFrom; ; x++) {
                long l = checkPoint(input, x, y, output);
                if (l == 1) {
                    firstIndex.add(x);
                    if (checkPoint(input, x + squareSize - 1, rowIndex, output) == 1) {
                        return x * 10000L + rowIndex;
                    }
                    break;
                }
                if (firstIndex.size() == y) {
                    firstIndex.add(x);
                }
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
