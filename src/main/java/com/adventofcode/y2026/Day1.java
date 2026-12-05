package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

import static java.util.Optional.ofNullable;

public class Day1 {
    private final long min, max;

    public Day1() throws IOException {
        int[] input = Input.day1();
        int max = Integer.MIN_VALUE;
        for (int j : input) {
            if (j > max) {
                max = j;
            }
        }
        Thing[] stats = new Thing[max + 1];
        for (int i : input) {
            if (stats[i] == null) {
                stats[i] = new Thing(i, 1);
            } else {
                stats[i] = stats[i].increment();
            }
        }
        Arrays.sort(stats, Comparator.comparing(t -> ofNullable(t).map(Thing::count).orElse(0)));
        int min = 0;
        while (ofNullable(stats[min++]).map(Thing::count).orElse(0) == 0) ;
        this.max = (long) stats[max].id() * (long) stats[max - 1].id() * (long) stats[max - 2].id();
        this.min = (long) stats[min - 1].id() * (long) stats[min].id() * (long) stats[min + 1].id();
    }

    long part1() {
        return max;
    }

    long part2() {
        return min;
    }

    public record Thing(int id, int count) {
        public Thing increment() {
            return new Thing(id, count + 1);
        }
    }
}


