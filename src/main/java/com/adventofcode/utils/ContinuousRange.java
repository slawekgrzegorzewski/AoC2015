package com.adventofcode.utils;

import java.math.BigDecimal;
import java.util.Optional;

/** A closed interval with Float, Double, or BigDecimal endpoints. */
public record ContinuousRange<T extends Number & Comparable<? super T>>(T from, T to) implements Range<T> {
    public ContinuousRange {
        RangeBounds.validate(from, to);
        if (!isContinuousEndpoint(from) || !isContinuousEndpoint(to)) {
            throw new IllegalArgumentException("Expected floating-point or decimal endpoints other than NaN: " + from + ".." + to);
        }
    }

    @Override
    public Optional<ContinuousRange<T>> intersection(Range<T> other) {
        return RangeBounds.intersection(this, other, ContinuousRange::new);
    }

    @Override
    public ContinuousRange<T> merge(Range<T> other) {
        return RangeBounds.merge(this, other, ContinuousRange::new);
    }

    private static boolean isContinuousEndpoint(Number value) {
        return switch (value) {
            case Float floating -> !floating.isNaN();
            case Double floating -> !floating.isNaN();
            case BigDecimal _ -> true;
            default -> false;
        };
    }
}
