package com.adventofcode.y2026;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day6Test {

    static Day6 day6;

    @BeforeAll
    public static void init() throws IOException {
        day6 = new Day6();
    }

    @Test
    void testPart1() {
        assertEquals(1365L, day6.part1());
    }

    @Test
    void testPart2() {
        assertEquals("35,51", day6.part2());
    }
}
