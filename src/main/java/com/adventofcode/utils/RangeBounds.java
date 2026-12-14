package com.adventofcode.utils;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;

final class RangeBounds {
    private RangeBounds() {
    }

    static <T extends Comparable<? super T>> void validate(T from, T to) {
        Objects.requireNonNull(from);
        Objects.requireNonNull(to);
        if (from.compareTo(to) > 0) {
            throw new IllegalArgumentException("Invalid range: " + from + ".." + to);
        }
    }

    static <T extends Number & Comparable<? super T>, R extends Range<T>> Optional<R> intersection(
            Range<T> first, Range<T> other, BiFunction<T, T, R> create) {
        if (!first.overlaps(other)) {
            return Optional.empty();
        }
        T from = first.from().compareTo(other.from()) >= 0 ? first.from() : other.from();
        T to = first.to().compareTo(other.to()) <= 0 ? first.to() : other.to();
        return Optional.of(create.apply(from, to));
    }

    static <T extends Number & Comparable<? super T>, R extends Range<T>> R merge(
            Range<T> first, Range<T> other, BiFunction<T, T, R> create) {
        T from = first.from().compareTo(other.from()) <= 0 ? first.from() : other.from();
        T to = first.to().compareTo(other.to()) >= 0 ? first.to() : other.to();
        return create.apply(from, to);
    }
}
