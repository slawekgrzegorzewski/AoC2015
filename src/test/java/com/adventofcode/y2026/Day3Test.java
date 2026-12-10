package com.adventofcode.y2026;


import com.adventofcode.y2026.input.Input;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day3Test {


    static Day3 day3;

    @BeforeAll
    public static void init() throws IOException {
        day3 = new Day3();
    }

    @Test
    void testPart1() throws IOException {
        assertEquals(264L, day3.part1());
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("part1TaskCases")
    void part1Task(String map, int expectedResult) {
        assertEquals(expectedResult, new Day3(Input.linesToCharMap(Arrays.asList(map.split("\n")))).part1());
    }

    public static Stream<Arguments> part1TaskCases() {
        return Stream.of(
                Arguments.of(
                        """
                                #...#
                                .....
                                .....
                                .....
                                #...#""",
                        1),
                Arguments.of(
                        """
                                .#..#
                                .....
                                .....
                                .#..#
                                .....""",
                        1),
                Arguments.of(
                        """
                                .....
                                .....
                                .##..
                                .##..
                                .....""",
                        1),
                Arguments.of(
                        """
                                #.###
                                .##.#
                                ##.##
                                .#.#.
                                .##.#""",
                        1),
                Arguments.of(
                        """
                                #..#
                                .##.
                                .##.
                                #..#""",
                        2),
                Arguments.of(
                        """
                                #...#
                                .....
                                ..#.#
                                .....
                                #.#.#""",
                        2),
                Arguments.of(
                        """
                                #...#..
                                .......
                                ..#...#
                                .......
                                #...#..
                                .......
                                ..#...#""",
                        2),
                Arguments.of(
                        """
                                .##..
                                .##.#
                                .....
                                #.##.
                                ..##.""",
                        2),
                Arguments.of(
                        """
                                #.#.#
                                .....
                                #.#.#
                                .....
                                #.#.#""",
                        5),
                Arguments.of(
                        """
                                #####
                                #####
                                #####
                                #####
                                #####""",
                        30
                )
        );
    }

    @Test
    void testPart2() throws IOException {
        assertEquals(941L, day3.part2());
    }

    @Disabled
    @ParameterizedTest
    @MethodSource("part2TaskCases")
    void part2Task(String map, int expectedResult) {
        assertEquals(expectedResult, new Day3(Input.linesToCharMap(Arrays.asList(map.split("\n")))).part2());
    }

    public static Stream<Arguments> part2TaskCases() {
        return Stream.of(
                Arguments.of("""
                                #...#
                                .....
                                .....
                                .....
                                #...#""",
                        1),
                Arguments.of("""
                                .#...
                                ....#
                                .....
                                #....
                                ...#.""",
                        1),
                Arguments.of("""
                                ..#..
                                .....
                                #...#
                                .....
                                ..#..""",
                        1),
                Arguments.of("""
                                ....#..
                                .......
                                #......
                                .......
                                ......#
                                .......
                                ..#....""",
                        1),
                Arguments.of("""
                                #..#..#
                                .......
                                .......
                                #..#..#
                                .......
                                .......
                                #..#..#""",
                        6),
                Arguments.of("""
                                ..#....
                                ....#..
                                .#....#
                                ...#...
                                #....#.
                                ..#....
                                ....#..""",
                        6),
                Arguments.of("""
                                #.###
                                .##.#
                                ##.##
                                .#.#.
                                .##.#""",
                        5),
                Arguments.of("""
                                #######
                                #######
                                #######
                                #######
                                #######
                                #######
                                #######""",
                        196)
        );
    }
}
