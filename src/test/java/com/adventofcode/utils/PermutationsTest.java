package com.adventofcode.utils;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalLong;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PermutationsTest {
    @Test
    void considersTheOriginalOrderAndSkipsUndefinedScores() {
        List<String> original = List.of("A", "B", "C");
        var extrema = Utils.Permutations.findExtrema(original, order -> switch (order.getFirst()) {
            case "A" -> OptionalLong.of(order.equals(original) ? 5 : 6);
            case "B" -> OptionalLong.of(10);
            default -> OptionalLong.empty();
        }).orElseThrow();

        assertEquals(new Utils.Permutations.ScoredPermutation<>(original, 5), extrema.minimum());
        assertEquals(10, extrema.maximum().score());
        assertEquals("B", extrema.maximum().values().getFirst());
    }
}
