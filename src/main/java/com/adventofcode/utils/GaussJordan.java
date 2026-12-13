package com.adventofcode.utils;

import java.math.BigInteger;
import java.util.*;

public final class GaussJordan {
    private GaussJordan() {
    }

    public static Solution solve(List<BigInteger[]> augmentedRows, int variableCount) {
        if (variableCount < 0) {
            throw new IllegalArgumentException("Negative variable count");
        }
        if (augmentedRows.isEmpty()) {
            return new Solution(variableCount, 1, Map.of());
        }
        int width = augmentedRows.getFirst().length;
        if (width <= variableCount) {
            throw new IllegalArgumentException("Missing right-hand side");
        }
        BigInteger[][] rows = augmentedRows.toArray(BigInteger[][]::new);
        for (int row = 0; row < rows.length; row++) {
            if (rows[row].length != width) {
                throw new IllegalArgumentException("All rows must have the same length");
            }
            rows[row] = rows[row].clone();
        }

        var pivots = reduce(rows, variableCount, Set.of());
        for (int row = pivots.size(); row < rows.length; row++) {
            for (int column = variableCount; column < width; column++) {
                if (rows[row][column].signum() != 0) {
                    throw new IllegalArgumentException("Inconsistent system of equations");
                }
            }
        }
        return new Solution(variableCount, width - variableCount, pivots);
    }

    private static Map<Integer, BigInteger[]> reduce(BigInteger[][] rows, int variableCount, Set<Integer> parameters) {
        Map<Integer, BigInteger[]> pivots = new LinkedHashMap<>();
        int pivotRow = 0;
        for (int column = 0; column < variableCount && pivotRow < rows.length; column++) {
            if (parameters.contains(column)) {
                continue;
            }
            int candidate = pivotRow;
            while (candidate < rows.length && rows[candidate][column].signum() == 0) {
                candidate++;
            }
            if (candidate == rows.length) {
                continue;
            }
            BigInteger[] pivot = rows[candidate];
            rows[candidate] = rows[pivotRow];
            rows[pivotRow] = pivot;
            for (int row = 0; row < rows.length; row++) {
                if (row != pivotRow && rows[row][column].signum() != 0) {
                    eliminate(rows[row], pivot, column);
                }
            }
            pivots.put(column, pivot);
            pivotRow++;
        }
        return pivots;
    }

    private static int soleVariable(BigInteger[] row, int variableCount) {
        int variable = -1;
        for (int column = 0; column < variableCount; column++) {
            if (row[column].signum() != 0) {
                if (variable >= 0) {
                    return -1;
                }
                variable = column;
            }
        }
        return variable;
    }

    public static final class Solution {
        private final int variableCount;
        private final int rightHandSides;
        private final Map<Integer, BigInteger[]> pivots;
        private final Map<Integer, List<Fraction>> determinedVariables;

        private Solution(int variableCount, int rightHandSides, Map<Integer, BigInteger[]> pivots) {
            this.variableCount = variableCount;
            this.rightHandSides = rightHandSides;
            this.pivots = pivots;
            Map<Integer, List<Fraction>> determined = new HashMap<>();
            pivots.forEach((variable, row) -> {
                if (soleVariable(row, variableCount) == variable) {
                    determined.put(
                            variable,
                            Arrays.stream(row, variableCount, row.length)
                                    .map(value -> new Fraction(value, row[variable])).toList());
                }
            });
            determinedVariables = Map.copyOf(determined);
        }

        public int variableCount() {
            return variableCount;
        }

        public Map<Integer, List<Fraction>> determinedVariables() {
            return determinedVariables;
        }

        public int rank() {
            return pivots.size();
        }

        public int nullity() {
            return variableCount - rank();
        }

        public boolean isUnique() {
            return nullity() == 0;
        }

        public Optional<List<Fraction>> valueOf(int variable) {
            if (variable < 0 || variable >= variableCount) {
                throw new IllegalArgumentException("Invalid variable index: " + variable);
            }
            return Optional.ofNullable(determinedVariables.get(variable));
        }

        public ParametricSolution parameterize() {
            List<Integer> parameters = new ArrayList<>();
            for (int index = 0; index < variableCount; index++) {
                if (!pivots.containsKey(index)) {
                    parameters.add(index);
                }
            }
            return expressions(parameters, pivots);
        }

        public ParametricSolution parameterize(List<Integer> parameters) {
            if (parameters.size() != nullity()) {
                throw new IllegalArgumentException("Expected " + nullity() + " parameters");
            }
            Set<Integer> selected = new HashSet<>();
            for (Integer index : parameters) {
                if (index == null || index < 0 || index >= variableCount || !selected.add(index)) {
                    throw new IllegalArgumentException("Invalid or duplicate parameter: " + index);
                }
            }
            if (Collections.disjoint(selected, pivots.keySet())) {
                return expressions(parameters, pivots);
            }

            BigInteger[][] rows = pivots.values().stream().map(BigInteger[]::clone).toArray(BigInteger[][]::new);
            var newPivots = reduce(rows, variableCount, selected);
            if (newPivots.size() != rank()) {
                throw new IllegalArgumentException("Parameters cannot vary independently: " + parameters);
            }
            return expressions(parameters, newPivots);
        }

        private ParametricSolution expressions(List<Integer> parameters, Map<Integer, BigInteger[]> basis) {
            Map<Integer, List<LinearExpression>> result = new HashMap<>();
            for (int parameter : parameters) {
                var identity = new LinearExpression(Fraction.ZERO, Map.of(parameter, Fraction.ONE));
                result.put(parameter, Collections.nCopies(rightHandSides, identity));
            }
            basis.forEach((variable, row) -> {
                Map<Integer, Fraction> coefficients = new HashMap<>();
                for (int parameter : parameters) {
                    if (row[parameter].signum() != 0) {
                        coefficients.put(parameter, new Fraction(row[parameter].negate(), row[variable]));
                    }
                }
                var terms = Map.copyOf(coefficients);
                result.put(
                        variable,
                        Arrays.stream(row, variableCount, row.length)
                                .map(value -> new LinearExpression(new Fraction(value, row[variable]), terms)).toList());
            });
            return new ParametricSolution(parameters, result);
        }
    }

    public record LinearExpression(Fraction constant, Map<Integer, Fraction> coefficients) {
        public LinearExpression {
            coefficients = Map.copyOf(coefficients);
        }
    }

    public record ParametricSolution(List<Integer> parameters, Map<Integer, List<LinearExpression>> expressions) {
        public ParametricSolution {
            parameters = List.copyOf(parameters);
            Map<Integer, List<LinearExpression>> copy = new HashMap<>();
            expressions.forEach((index, values) -> copy.put(index, List.copyOf(values)));
            expressions = Map.copyOf(copy);
        }
    }

    private static void eliminate(BigInteger[] row, BigInteger[] pivot, int column) {
        BigInteger commonFactor = pivot[column].gcd(row[column]);
        BigInteger rowFactor = pivot[column].divide(commonFactor);
        BigInteger pivotFactor = row[column].divide(commonFactor);
        BigInteger rowDivisor = BigInteger.ZERO;
        for (int index = 0; index < row.length; index++) {
            row[index] = row[index].multiply(rowFactor).subtract(pivot[index].multiply(pivotFactor));
            rowDivisor = rowDivisor.gcd(row[index]);
        }
        if (rowDivisor.compareTo(BigInteger.ONE) > 0) {
            for (int index = 0; index < row.length; index++) {
                row[index] = row[index].divide(rowDivisor);
            }
        }
    }

    public record Fraction(BigInteger numerator, BigInteger denominator) {
        private static final Fraction ZERO = new Fraction(BigInteger.ZERO, BigInteger.ONE);
        private static final Fraction ONE = new Fraction(BigInteger.ONE, BigInteger.ONE);

        public Fraction {
            if (denominator.signum() == 0) {
                throw new ArithmeticException("Zero denominator");
            }
            BigInteger commonFactor = numerator.gcd(denominator);
            if (denominator.signum() < 0) {
                commonFactor = commonFactor.negate();
            }
            numerator = numerator.divide(commonFactor);
            denominator = denominator.divide(commonFactor);
        }

        public int intValueExact() {
            if (!denominator.equals(BigInteger.ONE)) {
                throw new ArithmeticException("Fraction is not an integer: " + this);
            }
            return numerator.intValueExact();
        }
    }
}
