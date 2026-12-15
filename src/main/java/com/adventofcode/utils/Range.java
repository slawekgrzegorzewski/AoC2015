package com.adventofcode.utils;

import java.util.Optional;

/** A non-empty, closed interval ordered by the numeric type's natural comparison. */
public sealed interface Range<T extends Number & Comparable<? super T>> permits IntegerRange, ContinuousRange {
    T from();

    T to();

    default boolean includes(T value) {
        return from().compareTo(value) <= 0 && value.compareTo(to()) <= 0;
    }

    default boolean overlaps(Range<T> other) {
        return from().compareTo(other.to()) <= 0 && other.from().compareTo(to()) <= 0;
    }

    Optional<? extends Range<T>> intersection(Range<T> other);

    /** Returns the smallest interval containing both intervals. */
    Range<T> merge(Range<T> other);
}
