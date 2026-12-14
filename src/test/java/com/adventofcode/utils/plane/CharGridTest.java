package com.adventofcode.utils.plane;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CharGridTest {
    @Test
    void copiesRowsIndependentlyAndUsesTheirActualWidths() {
        char[][] grid = CharGrid.parseLines(List.of(".", ".#"));
        char[][] copy = CharGrid.copyOf(grid);
        Coordinate secondColumn = new Coordinate(1, 1);
        secondColumn.setValue(copy, '.');

        assertEquals('#', secondColumn.getValue(grid).orElseThrow());
        assertEquals('.', secondColumn.getValue(copy).orElseThrow());
        assertTrue(new Coordinate(1, 0).getValue(grid).isEmpty());
    }

    @Test
    void findsMatchesInRowOrderAcrossRowsOfDifferentWidths() {
        char[][] grid = {".##".toCharArray(), {}, "#".toCharArray()};

        assertEquals(List.of(new Coordinate(1, 0), new Coordinate(2, 0), new Coordinate(0, 2)),
                new CharGrid(grid).findAll('#'));
    }
}
