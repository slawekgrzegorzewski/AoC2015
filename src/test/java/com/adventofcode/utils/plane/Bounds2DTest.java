package com.adventofcode.utils.plane;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Bounds2DTest {
    @Test
    void enclosesAllPointsAndCountsBothEdges() {
        Bounds2D bounds = Bounds2D.enclosing(List.of(new Coordinate(1, -3), new Coordinate(-2, 0), new Coordinate(4, -1)));

        assertEquals(new Bounds2D(-2, -3, 4, 0), bounds);
        assertEquals(7, bounds.width());
        assertEquals(4, bounds.height());
        assertEquals(new Bounds2D(-4, -5, 6, 2), bounds.expand(2));
    }

    @Test
    void countsOneCellForASinglePointAndHandlesWideBounds() {
        Bounds2D point = Bounds2D.enclosing(List.of(new Coordinate(3, 5)));
        Bounds2D wide = new Bounds2D(Integer.MIN_VALUE, 0, Integer.MAX_VALUE, 0);

        assertEquals(1, point.width());
        assertEquals(1, point.height());
        assertEquals(1L << 32, wide.width());
        assertThrows(ArithmeticException.class, () -> wide.expand(1));
    }

    @Test
    void rejectsEmptyOrInvertedBounds() {
        assertThrows(IllegalArgumentException.class, () -> Bounds2D.enclosing(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Bounds2D(0, 3, 1, 2));
    }
}
