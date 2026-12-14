package com.adventofcode.y2017;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2017.input.Input;
import com.google.common.base.Strings;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Day14 {
    private final String key;
    private final List<String> knotHashes;

    public Day14() throws IOException {
        this.key = Input.day14();
        this.knotHashes = IntStream.range(0, 128)
                .mapToObj(i -> Day10.knotHash(key + "-" + i)).toList();
    }

    long part1() {
        return knotHashes
                .stream()
                .map(this::toInts)
                .map(Arrays::stream)
                .flatMap(IntStream::boxed)
                .mapToInt(Integer::bitCount)
                .sum();
    }

    long part2() {
        char[][] diskUsageMap = CharGrid.parseLines(knotHashes.stream()
                .map(this::toInts)
                .map(ints -> Arrays.stream(ints)
                        .mapToObj(Integer::toBinaryString)
                        .map(string -> Strings.padStart(string, 32, '0'))
                        .collect(Collectors.joining()))
                .toList());
        List<Coordinate> used = new CharGrid(diskUsageMap).findAll('1');
        return GraphSearch.connectedComponents(used, point -> point.surroundings().toList()).size();
    }

    private int[] toInts(@NonNull String knotHash) {
        int[] result = new int[4];
        char[] hashChars = knotHash.toCharArray();
        for (int i = 0; i < hashChars.length; i += 8) {
            for (int j = 0; j < 8; j++) {
                int value = charToNumber(hashChars[i + j]);
                result[i / 8] |= (value << 4 * (7 - j));
            }
        }
        return result;
    }

    private static int charToNumber(char c) {
        return (c - '0') < 10 ? c - '0' : c - 'a' + 10;
    }
}
