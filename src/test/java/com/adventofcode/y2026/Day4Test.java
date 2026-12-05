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

class Day4Test {

    static Day4 day4;

    @BeforeAll
    public static void init() throws IOException {
        day4 = new Day4();
    }

    @Test
    void testPart1() {
        assertEquals(7993L, day4.part1());
    }

    @Test
    void testPart2() {
        assertEquals(1709L, day4.part2());
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("findInstructionsOfLength")
    void findInstructionsOfLength(String barcode, int length, boolean expectedFound) {
        assertEquals(expectedFound, Day4.findInstructionsOfLength(barcode.toCharArray(), length).isPresent());
    }

    public static Stream<Arguments> findInstructionsOfLength() {
        return Stream.of(
                Arguments.of("rgbrgbrgbr", 1, false),
                Arguments.of("rgbrgbrgbr", 2, false),
                Arguments.of("rgbrgbrgbr", 3, true),
                Arguments.of("?rv", 1, false),
                Arguments.of("?rv", 2, true),
                Arguments.of("o??v???y", 1, false),
                Arguments.of("o??v???y", 2, false),
                Arguments.of("o??v???y", 3, false),
                Arguments.of("o??v???y", 4, false),
                Arguments.of("o??v???y", 5, true),
                Arguments.of("??bg?v??", 1, false),
                Arguments.of("??bg?v??", 2, false),
                Arguments.of("??bg?v??", 3, false),
                Arguments.of("??bg?v??", 4, true),
                Arguments.of("??b?????", 1, true),
                Arguments.of("?", 1, true)
        );
    }
}
