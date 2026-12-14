package com.adventofcode.y2026;

import com.adventofcode.utils.GaussJordan;
import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Vector;
import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;

public class Day7 {
    private final LocationInstructions input;

    public Day7() throws IOException {
        this.input = Input.day7();
    }

    String part1() {
        return determineLocation("SHOVEL");
    }

    String part2() throws IOException {
        return determineLocation("X");
    }

    private String determineLocation(String target) {
        return solveLocation(input, target)
                .map(targetLocation -> targetLocation.x() + "," + targetLocation.y())
                .orElseThrow(() -> new IllegalStateException("Location is not uniquely determined: " + target));
    }

    private static Optional<Coordinate> solveLocation(LocationInstructions input, String target) {
        Map<String, Coordinate> knownLocations = input.directLocations();
        Coordinate knownTarget = knownLocations.get(target);
        if (knownTarget != null) {
            return Optional.of(knownTarget);
        }
        List<String> nodesInOrder = GraphSearch.dfs(
                        target,
                        node -> input.instructions().getOrDefault(node, Set.of()).stream()
                                .flatMap(instruction -> switch (instruction) {
                                    case BetweenInstruction(String first, String second) -> Stream.of(first, second);
                                    case VectorFromInstruction(String reference, _) -> Stream.of(reference);
                                    case OtherEndFromBetweenInstruction(String center, String otherEnd) ->
                                            Stream.of(center, otherEnd);
                                    default -> throw new IllegalStateException("Unknown instruction: " + instruction);
                                })
                                .distinct()
                                .map(nodeId -> new GraphSearch.NextNode<>(nodeId, 1))
                                .toList())
                .keySet()
                .stream()
                .sorted()
                .toList();
        Map<String, Integer> columns = new HashMap<>();
        for (String node : nodesInOrder) {
            if (!knownLocations.containsKey(node)) {
                columns.put(node, columns.size());
            }
        }
        int variableCount = columns.size();
        List<BigInteger[]> equations = new ArrayList<>();
        for (String node : nodesInOrder) {
            for (Object instruction : input.instructions().getOrDefault(node, Set.of())) {
                if (instruction instanceof BetweenInstruction(String first, String second)) {
                    BigInteger[] equation = newEquation(variableCount);
                    addTerm(equation, node, 2, columns, knownLocations);
                    addTerm(equation, first, -1, columns, knownLocations);
                    addTerm(equation, second, -1, columns, knownLocations);
                    equations.add(equation);
                } else if (instruction instanceof VectorFromInstruction(String reference, Vector offset) && node.compareTo(reference) <= 0) {
                    BigInteger[] equation = newEquation(variableCount);
                    equation[variableCount] = BigInteger.valueOf(offset.x());
                    equation[variableCount + 1] = BigInteger.valueOf(offset.y());
                    addTerm(equation, node, 1, columns, knownLocations);
                    addTerm(equation, reference, -1, columns, knownLocations);
                    equations.add(equation);
                }
            }
        }

        GaussJordan.Solution solution = GaussJordan.solve(equations, variableCount);
        return solution.valueOf(columns.get(target))
                .map(coordinates -> new Coordinate(coordinates.getFirst().intValueExact(), coordinates.getLast().intValueExact()));
    }

    private static BigInteger[] newEquation(int variableCount) {
        BigInteger[] equation = new BigInteger[variableCount + 2];
        Arrays.fill(equation, BigInteger.ZERO);
        return equation;
    }

    private static void addTerm(BigInteger[] equation, String node, int coefficient, Map<String, Integer> columns,
                                Map<String, Coordinate> knownLocations) {
        Coordinate known = knownLocations.get(node);
        if (known == null) {
            int column = columns.get(node);
            equation[column] = equation[column].add(BigInteger.valueOf(coefficient));
        } else {
            int x = columns.size();
            int y = x + 1;
            BigInteger factor = BigInteger.valueOf(coefficient);
            equation[x] = equation[x].subtract(factor.multiply(BigInteger.valueOf(known.x())));
            equation[y] = equation[y].subtract(factor.multiply(BigInteger.valueOf(known.y())));
        }
    }

    public record BetweenInstruction(String first, String second) {

    }

    public record VectorFromInstruction(String to, Vector offset) {

    }

    public record OtherEndFromBetweenInstruction(String center, String otherEnd) {
    }

    public record LocationInstructions(
            Set<String> allLocations,
            Map<String, Coordinate> directLocations,
            Map<String, Set<Object>> instructions
    ) {
    }
}
