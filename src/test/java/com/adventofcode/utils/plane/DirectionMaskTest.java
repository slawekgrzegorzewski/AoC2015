package com.adventofcode.utils.plane;

import org.junit.jupiter.api.Test;

import static com.adventofcode.utils.plane.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

class DirectionMaskTest {
    @Test
    void addingDirectionsLeavesTheOriginalMaskIntact() {
        DirectionMask empty = DirectionMask.empty();
        DirectionMask directions = empty.with(UP).with(RIGHT);

        assertFalse(empty.contains(UP));
        assertEquals(DirectionMask.sumOf(RIGHT, UP, RIGHT), directions);
        assertTrue(directions.contains(RIGHT));
        assertTrue(directions.contains(DirectionMask.sumOf(UP)));
        assertFalse(directions.contains(DirectionMask.sumOf(DOWN)));
    }

    @Test
    void findsTheFirstDirectionAndTheOtherDirection() {
        DirectionMask directions = DirectionMask.sumOf(UP, RIGHT);

        assertEquals(RIGHT, directions.first());
        assertEquals(UP, directions.secondDirectionOtherThan(RIGHT));
        assertThrows(IllegalArgumentException.class, () -> directions.secondDirectionOtherThan(DOWN));
    }

    @Test
    void selectsFirstDirectionInTheEstablishedOrder() {
        assertEquals(RIGHT, DirectionMask.sumOf(LEFT, RIGHT).first());
        assertEquals(LEFT, DirectionMask.sumOf(DOWN, LEFT).first());
        assertEquals(DOWN, DirectionMask.sumOf(UP, DOWN).first());
    }
}
