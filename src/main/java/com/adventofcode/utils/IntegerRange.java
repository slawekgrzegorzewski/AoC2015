package com.adventofcode.utils;

import java.math.BigInteger;
import java.util.Optional;

public record IntegerRange<T extends Number & Comparable<? super T>>(T from, T to) implements Range<T> {
    public IntegerRange {
        RangeBounds.validate(from, to);
        if (!isIntegerType(from) || !isIntegerType(to)) {
            throw new IllegalArgumentException("Expected integer endpoints: " + from + ".." + to);
        }
    }

    @Override
    public Optional<IntegerRange<T>> intersection(Range<T> other) {
        return RangeBounds.intersection(this, other, IntegerRange::new);
    }

    @Override
    public IntegerRange<T> merge(Range<T> other) {
        return RangeBounds.merge(this, other, IntegerRange::new);
    }

    public boolean isAdjacentTo(IntegerRange<T> other) {
        return (to.compareTo(other.from) < 0 && immediatelyPrecedes(to, other.from))
                || (other.to.compareTo(from) < 0 && immediatelyPrecedes(other.to, from));
    }

    public int countElements(T upperLimit) {
        if (upperLimit.compareTo(from) < 0) {
            return 0;
        }
        T upperBound = upperLimit.compareTo(to) < 0 ? upperLimit : to;
        return sizeUpTo(upperBound).intValueExact();
    }

    public int countElements() {
        return size().intValueExact();
    }


    public BigInteger size() {
        return sizeUpTo(to);
    }

    private BigInteger sizeUpTo(T upperBound) {
        return asBigInteger(upperBound).subtract(asBigInteger(from)).add(BigInteger.ONE);
    }

    private static boolean isIntegerType(Number value) {
        return value instanceof Byte || value instanceof Short || value instanceof Integer
                || value instanceof Long || value instanceof BigInteger;
    }

    private static boolean immediatelyPrecedes(Number earlier, Number later) {
        return asBigInteger(earlier).add(BigInteger.ONE).equals(asBigInteger(later));
    }

    private static BigInteger asBigInteger(Number value) {
        return value instanceof BigInteger integer ? integer : BigInteger.valueOf(value.longValue());
    }
}
