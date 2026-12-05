package com.adventofcode.y2026;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day2Test {

    static Day2 day2;

    @BeforeAll
    public static void init() throws IOException {
        day2 = new Day2();
    }

    @Test
    void testPart1() {
        assertEquals(3716L, day2.part1());
    }

    @Test
    void testPart2() {
        assertEquals(6217L, day2.part2());
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("part1CasesSource")
    void part1Cases(String input, long expectedDistance) {
        assertEquals(expectedDistance, new Day2(input.toCharArray()).part1());
    }

    public static Stream<Arguments> part1CasesSource() {
        return Stream.of(
                Arguments.of("obbvb", 16),
                Arguments.of("roygbv", 11),
                Arguments.of("vbgyor", 30),
                Arguments.of("vvvvvv", 35)
        );
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("part2CasesSource")
    void part2Cases(String input, long expectedDistance) {
        assertEquals(expectedDistance, new Day2(input.toCharArray()).part2());
    }

    public static Stream<Arguments> part2CasesSource() {
        return Stream.of(
                Arguments.of("vrvbvg", 33),
                Arguments.of("groovyyoyo", 55),
                Arguments.of("roygbvroygbvroygbv", 103)
        );
    }
}
