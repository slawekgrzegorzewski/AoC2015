package com.adventofcode.utils.plane;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CoordinateTest {
    @Test
    void surroundings8StartsAtUpperLeftAndProceedsClockwise() {
        assertEquals(List.of(
                new Coordinate(-1, -1), new Coordinate(0, -1), new Coordinate(1, -1),
                new Coordinate(1, 0), new Coordinate(1, 1), new Coordinate(0, 1),
                new Coordinate(-1, 1), new Coordinate(-1, 0)),
                Coordinate.zero().surroundings8());
    }

    @Test
    void readsOnlyNeighborsWithCellsAtAGridCorner() {
        char[][] grid = CharGrid.parseLines(List.of("ab", "cd"));

        assertEquals(List.of('b', 'd', 'c'), Coordinate.zero().surroundings8().stream()
                .flatMap(neighbor -> neighbor.getValue(grid).stream())
                .toList());
    }
}
