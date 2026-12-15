package com.adventofcode.utils;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RangeTest {
    @Test
    void includesSharedEndpointInIntersection() {
        IntegerRange<Integer> first = new IntegerRange<>(-2, 0);
        IntegerRange<Integer> second = new IntegerRange<>(0, 3);

        assertTrue(first.overlaps(second));
        assertFalse(first.isAdjacentTo(second));
        assertEquals(Optional.of(new IntegerRange<>(0, 0)), first.intersection(second));
        assertEquals(new IntegerRange<>(-2, 3), first.merge(second));
    }

    @Test
    void countsIntegersUpToAnInclusiveLimit() {
        var range = new IntegerRange<>(-2, 3);

        assertTrue(range.includes(-2));
        assertTrue(range.includes(3));
        assertFalse(range.includes(4));
        assertEquals(0, range.countElements(-3));
        assertEquals(1, range.countElements(-2));
        assertEquals(3, range.countElements(0));
        assertEquals(6, range.countElements(3));
        assertEquals(6, range.countElements(4));
        assertEquals(6, range.countElements());

        var wide = new IntegerRange<>(Long.MIN_VALUE, Long.MAX_VALUE);
        assertEquals(2, wide.countElements(Long.MIN_VALUE + 1));
        assertThrows(ArithmeticException.class, wide::countElements);
    }

    @Test
    void checksAdjacencyWithoutWrappingAtLongLimits() {
        IntegerRange<Long> min = new IntegerRange<>(Long.MIN_VALUE, Long.MIN_VALUE);
        IntegerRange<Long> max = new IntegerRange<>(Long.MAX_VALUE, Long.MAX_VALUE);
        IntegerRange<Long> beforeMax = new IntegerRange<>(0L, Long.MAX_VALUE - 1);

        assertTrue(beforeMax.isAdjacentTo(max));
        assertTrue(max.isAdjacentTo(beforeMax));
        assertFalse(min.isAdjacentTo(max));
        assertTrue(beforeMax.intersection(max).isEmpty());
        assertEquals(BigInteger.ONE.shiftLeft(64), min.merge(max).size());
    }

    @Test
    void keepsByteAndShortEndpointsInTheirOriginalTypes() {
        var bytes = new IntegerRange<>((byte) 0, (byte) 5);
        var shorts = new IntegerRange<>((short) 0, (short) 300);

        assertEquals(new IntegerRange<>((byte) 0, (byte) 7), bytes.merge(new IntegerRange<>((byte) 6, (byte) 7)));
        assertEquals(Optional.of(new IntegerRange<>((short) 200, (short) 300)),
                shorts.intersection(new IntegerRange<>((short) 200, (short) 400)));
    }

    @Test
    void supportsFractionalAndInfiniteEndpoints() {
        Range<Float> floats = new ContinuousRange<>(-0.75f, 0.5f);
        Range<Double> doubles = new ContinuousRange<>(Double.NEGATIVE_INFINITY, 0.25);

        assertTrue(floats.includes(-0.75f));
        assertTrue(doubles.includes(0.25));
        assertFalse(doubles.includes(0.5));
        assertEquals(Optional.of(new ContinuousRange<>(0.25f, 0.5f)), floats.intersection(new ContinuousRange<>(0.25f, 2.5f)));
        assertEquals(new ContinuousRange<>(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY),
                doubles.merge(new ContinuousRange<>(0.125, Double.POSITIVE_INFINITY)));
    }

    @Test
    void preservesPrecisionBeyondTheBuiltInNumericTypes() {
        BigInteger start = BigInteger.ONE.shiftLeft(100);
        BigInteger end = start.add(BigInteger.ONE);
        var integers = new IntegerRange<>(start, end);

        assertEquals(Optional.of(new IntegerRange<>(end, end)),
                integers.intersection(new IntegerRange<>(end, end.add(BigInteger.TWO))));
        assertTrue(integers.isAdjacentTo(new IntegerRange<>(end.add(BigInteger.ONE), end.add(BigInteger.TWO))));
        assertEquals(BigInteger.TWO, integers.size());

        BigDecimal lower = new BigDecimal("1.0000000000000000000000000001");
        BigDecimal upper = new BigDecimal("1.0000000000000000000000000002");
        BigDecimal scaledUpper = new BigDecimal("1.00000000000000000000000000020");
        Range<BigDecimal> decimals = new ContinuousRange<>(lower, upper);

        assertFalse(new ContinuousRange<>(lower, lower).overlaps(new ContinuousRange<>(upper, upper)));
        assertEquals(Optional.of(new ContinuousRange<>(scaledUpper, upper)),
                decimals.intersection(new ContinuousRange<>(scaledUpper, BigDecimal.TWO)));
    }

    @Test
    void rejectsReversedOrNaNEndpoints() {
        assertThrows(IllegalArgumentException.class, () -> new IntegerRange<>(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new ContinuousRange<>(0.5, 0.25));
        assertThrows(IllegalArgumentException.class, () -> new ContinuousRange<>(Float.NaN, 0.5f));
        assertThrows(IllegalArgumentException.class, () -> new ContinuousRange<>(0.5, Double.NaN));
    }

    @Test
    void rejectsNumericTypesFromTheOtherRangeDomain() {
        assertThrows(IllegalArgumentException.class, () -> new IntegerRange<>(0.25, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new ContinuousRange<>(0, 1));
    }
}
