package com.adventofcode.y2026;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day5Test {

    static Day5 day5;

    @BeforeAll
    public static void init() throws IOException {
        day5 = new Day5();
    }

    @Test
    void testPart1() {
        assertEquals(18787L, day5.part1());
    }

    @Test
    void testPart2() {
        assertEquals(41068008L, day5.part2());
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("taskDescriptionArguments")
    void taskDescription(List<String> buttonsPressed, List<Integer> expectedValues) {
        int value = 0;
        for (int i = 0; i < buttonsPressed.size(); i++) {
            value = Day5.performButtonPress(value, buttonsPressed.get(i));
            assertEquals(expectedValues.get(i), value);
        }
    }

    public static Stream<Arguments> taskDescriptionArguments() {
        return Stream.of(
                Arguments.of(List.of("9", "oct", "bksp"), List.of(9, 11, 1)),
                Arguments.of(List.of("9", "/2", "/2"), List.of(9, 4, 2)),
                Arguments.of(List.of("9", "/2"), List.of(9, 4)),
                Arguments.of(List.of("9", "oct", "/2"), List.of(9, 11, 5))
        );
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("replaceDigitsArguments")
    void replaceDigits(int value, int from, int to, int expectedValue) {
        int result = Day5.replaceDigits(value, from, to);
        assertEquals(expectedValue, result);
    }

    public static Stream<Arguments> replaceDigitsArguments() {
        return Stream.of(
                Arguments.of(1234, 1, 9, 9234),
                Arguments.of(1234, 2, 9, 1934),
                Arguments.of(1234, 3, 9, 1294),
                Arguments.of(1234, 4, 9, 1239),
                Arguments.of(1234, 7, 9, 1234),
                Arguments.of(0, 0, 9, 9)
        );
    }

}
