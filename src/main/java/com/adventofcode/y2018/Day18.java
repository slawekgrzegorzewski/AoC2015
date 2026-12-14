package com.adventofcode.y2018;

import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.Utils;
import com.adventofcode.y2018.input.Input;

import java.io.IOException;
import java.util.function.Supplier;

public class Day18 {
    private final char[][] map;

    public Day18() throws IOException {
        this.map = Input.day18();
    }

    long part1() {
        return simulateNMinutes(10);
    }

    long part2() {
        return simulateNMinutes(1000000000);
    }

    private long simulateNMinutes(int i) {
        char[][] map = CharGrid.copyOf(this.map);
        char[][] copy = CharGrid.copyOf(map);
        Utils.LoopFinder.LoopInfo<Long> loopInfo = new Utils.LoopFinder<>(
                new Supplier<Long>() {
                    int currentIndex = 0;

                    @Override
                    public Long get() {
                        minute(map, copy, currentIndex % 2 == 1);
                        return evaluate(currentIndex++ % 2 == 1 ? map : copy);
                    }
                },
                result -> result,
                5)
                .findLoop()
                .orElseThrow();

        return i + 1 < loopInfo.loopStart()
                ? loopInfo.analyzedList().get(i - 1)
                : loopInfo.analyzedList().get(loopInfo.loopStart() + (i - loopInfo.loopStart() - 1) % loopInfo.loopSize());
    }

    private static long evaluate(char[][] map) {
        int woods = 0, lumberyard = 0;
        for (char[] chars : map) {
            for (char c : chars) {
                if (c == '|') woods++;
                if (c == '#') lumberyard++;
            }
        }
        return (long) woods * lumberyard;
    }

    private void minute(char[][] map, char[][] workingCopy, boolean reverse) {
        char[][] source = reverse ? workingCopy : map;
        char[][] target = reverse ? map : workingCopy;
        for (int i = 0; i < source.length; i++) {
            for (int j = 0; j < source[i].length; j++) {
                int woods = 0, lumberyards = 0;
                for (Coordinate neighbor : new Coordinate(j, i).surroundings8()) {
                    char value = neighbor.getValue(source).orElse('.');
                    if (value == '|') woods++;
                    if (value == '#') lumberyards++;
                }
                if (source[i][j] == '.' && woods >= 3) target[i][j] = '|';
                else if (source[i][j] == '|' && lumberyards >= 3) target[i][j] = '#';
                else if (source[i][j] == '#' && (woods < 1 || lumberyards < 1)) target[i][j] = '.';
                else target[i][j] = source[i][j];
            }
        }
    }
}
