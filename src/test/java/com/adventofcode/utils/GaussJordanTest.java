package com.adventofcode.utils;

import com.adventofcode.utils.GaussJordan.Fraction;
import com.adventofcode.utils.GaussJordan.LinearExpression;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GaussJordanTest {
    @Test
    void solvesMultipleRightHandSidesWithoutChangingInput() {
        var rows = List.of(row(1, 1, 3, 4), row(1, -1, 2, 0));
        var solution = GaussJordan.solve(rows, 2);

        assertTrue(solution.isUnique());
        assertEquals(2, solution.rank());
        assertEquals(List.of(fraction(5, 2), fraction(2, 1)), solution.valueOf(0).orElseThrow());
        assertEquals(List.of(fraction(1, 2), fraction(2, 1)), solution.valueOf(1).orElseThrow());
        assertArrayEquals(row(1, 1, 3, 4), rows.getFirst());
        assertArrayEquals(row(1, -1, 2, 0), rows.getLast());
    }

    @Test
    void findsDeterminedVariableDespiteFreeVariableAndRedundantRow() {
        var solution = GaussJordan.solve(List.of(
                row(0, 0, 2, 6),
                row(1, 1, 1, 8),
                row(1, 1, 0, 5)), 3);

        assertFalse(solution.isUnique());
        assertEquals(2, solution.rank());
        assertEquals(Map.of(2, List.of(fraction(3, 1))), solution.determinedVariables());
        assertTrue(solution.valueOf(0).isEmpty());
        assertTrue(solution.valueOf(1).isEmpty());
    }

    @Test
    void rejectsInconsistentSecondRightHandSide() {
        var rows = List.of(row(1, 3, 4), row(1, 3, 5));
        assertThrows(IllegalArgumentException.class, () -> GaussJordan.solve(rows, 1));
    }

    @Test
    void emptySystemHasRankZero() {
        var solution = GaussJordan.solve(List.of(), 2);
        assertEquals(0, solution.rank());
        assertFalse(solution.isUnique());
        assertTrue(solution.determinedVariables().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> solution.valueOf(2));
    }

    @Test
    void automaticParametersPreserveFractionsAndRightHandSideOrder() {
        var solution = GaussJordan.solve(List.of(row(-2, 3, 0, -5, 1), row(0, 0, 1, 7, 8)), 3);
        assertEquals(1, solution.nullity());
        var result = solution.parameterize();
        assertEquals(List.of(1), result.parameters());
        var terms = Map.of(1, fraction(3, 2));
        assertEquals(List.of(new LinearExpression(fraction(5, 2), terms),
                new LinearExpression(fraction(-1, 2), terms)), result.expressions().get(0));
        var identity = new LinearExpression(fraction(0, 1), Map.of(1, fraction(1, 1)));
        assertEquals(List.of(identity, identity), result.expressions().get(1));
        assertEquals(List.of(new LinearExpression(fraction(7, 1), Map.of()),
                new LinearExpression(fraction(8, 1), Map.of())), result.expressions().get(2));
        assertEquals(result, solution.parameterize(List.of(1)));
    }

    @Test
    void changesParametersWithoutModifyingOriginalReduction() {
        var solution = GaussJordan.solve(List.of(row(1, 2, 3, 10), row(0, 1, 1, 4)), 3);
        var original = solution.parameterize();
        assertEquals(List.of(2), original.parameters());
        var result = solution.parameterize(List.of(1));
        assertEquals(List.of(new LinearExpression(fraction(-2, 1), Map.of(1, fraction(1, 1)))),
                result.expressions().get(0));
        assertEquals(List.of(new LinearExpression(fraction(4, 1), Map.of(1, fraction(-1, 1)))),
                result.expressions().get(2));
        assertEquals(original, solution.parameterize());
    }

    @Test
    void preservesParameterOrderAndUsesOriginalColumnIndices() {
        var solution = GaussJordan.solve(List.<BigInteger[]>of(row(1, 2, -3, 7)), 3);
        var result = solution.parameterize(List.of(2, 0));
        assertEquals(List.of(2, 0), result.parameters());
        assertEquals(List.of(new LinearExpression(fraction(7, 2),
                Map.of(0, fraction(-1, 2), 2, fraction(3, 2)))), result.expressions().get(1));
        assertThrows(UnsupportedOperationException.class, () -> result.expressions().get(1).clear());
    }

    @Test
    void rejectsDependentDeterminedAndInvalidParameters() {
        var solution = GaussJordan.solve(List.of(
                row(1, 1, 0, 0, 0, 10), row(0, 0, 1, 1, 0, 20), row(0, 0, 0, 0, 1, 7)), 5);
        assertEquals(2, solution.nullity());
        for (var indices : List.of(List.of(0, 1), List.of(1, 4), List.of(1, 1),
                List.of(1), List.of(-1, 2), List.of(1, 5))) {
            assertThrows(IllegalArgumentException.class, () -> solution.parameterize(indices), indices.toString());
        }
        assertEquals(List.of(0, 2), solution.parameterize(List.of(0, 2)).parameters());
    }

    @Test
    void handlesUniqueAndUnconstrainedSystems() {
        var unique = GaussJordan.solve(List.<BigInteger[]>of(row(2, 5)), 1);
        assertEquals(0, unique.nullity());
        assertEquals(List.of(), unique.parameterize().parameters());
        assertEquals(List.of(new LinearExpression(fraction(5, 2), Map.of())),
                unique.parameterize(List.of()).expressions().get(0));
        var empty = GaussJordan.solve(List.of(), 2).parameterize();
        assertEquals(List.of(0, 1), empty.parameters());
        assertEquals(List.of(new LinearExpression(fraction(0, 1), Map.of(0, fraction(1, 1)))),
                empty.expressions().get(0));
    }

    private static BigInteger[] row(long... values) {
        return Arrays.stream(values).mapToObj(BigInteger::valueOf).toArray(BigInteger[]::new);
    }

    private static Fraction fraction(long numerator, long denominator) {
        return new Fraction(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
    }
}
