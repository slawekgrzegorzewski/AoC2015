package com.adventofcode.y2019;

import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2019.input.Input;
import com.adventofcode.y2019.intcode.IntcodeComputer;
import com.adventofcode.y2019.intcode.commands.Memory;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day17 {
    private final List<Long> program;
    private final Map<Coordinate, Character> map;


    public Day17() throws IOException {
        this.program = Input.day17();
        MapCollector mapCollector = new MapCollector();
        executeProgram(new Memory<>(program, 0L),
                () -> 0L,
                output -> mapCollector.addPoint((char) output));
        map = mapCollector.map();
    }

    long part1() {
        return map.keySet().stream()
                .filter(point -> Stream.concat(Stream.of(point), point.surroundings())
                        .map(p -> map.getOrDefault(p, ' '))
                        .allMatch(c -> c == '#'))
                .mapToInt(point -> point.x() * point.y())
                .sum();
    }

    long part2() {
        List<String> fullPathExplorationInstructions = fullPathExplorationInstructions();

        Instructions shortestInstructions = null;

        for (int a = 1; a <= fullPathExplorationInstructions.size() / 2; a++) {
            for (int b = 1; b <= fullPathExplorationInstructions.size() / 2 - a; b++) {
                Instructions instructions = findInstructions(fullPathExplorationInstructions, a, b)
                        .filter(Instructions::isInMemoryLimit)
                        .orElse(null);
                if (instructions == null) continue;
                if (shortestInstructions == null || instructions.getInput().length() < shortestInstructions.getInput().length()) {
                    shortestInstructions = instructions;
                }
            }
        }
        if (shortestInstructions == null) throw new IllegalStateException("No instructions found");
        Memory<Long> memory = new Memory<>(program, 0L);
        memory.set(0, 2L);
        List<Integer> instructionsAsChars = (shortestInstructions.getInput() + "n\n")
                .chars()
                .boxed()
                .collect(Collectors.toCollection(ArrayList::new));
        long[] output = new long[1];
        executeProgram(memory, instructionsAsChars::removeFirst, value -> output[0] = value);
        return output[0];
    }

    private List<String> fullPathExplorationInstructions() {
        List<String> instructions = new ArrayList<>();
        Coordinate robotLocation = map.keySet().stream()
                .filter(point -> map.get(point) == '^')
                .findFirst()
                .orElseThrow();
        Direction robotOrientation = Direction.UP;
        RotationAndSteps rotationAndSteps;
        while ((rotationAndSteps = findMove(robotLocation, robotOrientation).orElse(null)) != null) {
            instructions.add(rotationAndSteps.rotation);
            instructions.add(rotationAndSteps.steps);
            robotOrientation = rotationAndSteps.rotation.equals("R") ? robotOrientation.turnRight() : robotOrientation.turnLeft();
            robotLocation = robotLocation.move(robotOrientation, Integer.parseInt(rotationAndSteps.steps));
        }
        return instructions;
    }

    private Optional<RotationAndSteps> findMove(Coordinate robotLocation, Direction robotOrientation) {
        Function<Coordinate, Coordinate> followFunction;
        String rotation;
        if (robotOrientation == Direction.UP || robotOrientation == Direction.DOWN) {
            char onRight = map.getOrDefault(robotLocation.right(), ' ');
            char onLeft = map.getOrDefault(robotLocation.left(), ' ');
            if (onRight == '#') {
                followFunction = Coordinate::right;
                rotation = robotOrientation == Direction.UP ? "R" : "L";
            } else if (onLeft == '#') {
                followFunction = Coordinate::left;
                rotation = robotOrientation == Direction.DOWN ? "R" : "L";
            } else {
                return Optional.empty();
            }
        } else {
            char above = map.getOrDefault(robotLocation.up(), ' ');
            char below = map.getOrDefault(robotLocation.down(), ' ');
            if (above == '#' && below == '#') throw new RuntimeException("Both valid vertical directions");
            if (above == '#') {
                followFunction = Coordinate::up;
                rotation = robotOrientation == Direction.LEFT ? "R" : "L";
            } else if (below == '#') {
                followFunction = Coordinate::down;
                rotation = robotOrientation == Direction.RIGHT ? "R" : "L";
            } else {
                return Optional.empty();
            }
        }
        int moves = 0;
        robotLocation = followFunction.apply(robotLocation);
        while (map.getOrDefault(robotLocation, ' ') == '#') {
            moves++;
            robotLocation = followFunction.apply(robotLocation);
        }
        return Optional.of(new RotationAndSteps(rotation, String.valueOf(moves)));
    }

    public Optional<Instructions> findInstructions(List<String> instructions, int aLength, int bLength) {
        String a = String.join(",", instructions.subList(0, 2 * aLength));
        String instruction = String.join(",", instructions);
        instruction = instruction.replaceAll(a, "A");
        String[] bParts = Arrays.copyOfRange(
                extractNextUnassignedSegment(instruction, "A").split(","),
                0,
                2 * bLength);
        if (bParts.length != 2 * bLength)
            return Optional.empty();
        String b = String.join(",", bParts);
        instruction = instruction.replaceAll(b, "B");
        String c = extractNextUnassignedSegment(instruction, "AB");
        instruction = instruction.replaceAll(c, "C");
        if (instruction.matches("[ABC](,[ABC])*")) {
            return Optional.of(new Instructions(instruction, a, b, c));
        }
        return Optional.empty();
    }

    private static @NonNull String extractNextUnassignedSegment(String instruction, String assignedFunctions) {
        return instruction.replaceFirst("^([" + assignedFunctions + "],)+", "")
                .replaceFirst("[" + assignedFunctions + "].*$", "")
                .replaceAll("^,+|,+$", "");
    }

    private void executeProgram(Memory<Long> memory, LongSupplier input, LongConsumer output) {
        try {
            new IntcodeComputer(false).execute(memory, input, output);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public record Instructions(String main, String a, String b, String c) {
        public boolean isInMemoryLimit() {
            return main.length() <= 20 && a.length() <= 20 && b.length() <= 20 && c.length() <= 20;
        }

        public String getInput() {
            return main + "\n" + a + "\n" + b + "\n" + c + "\n";
        }
    }

    public record RotationAndSteps(String rotation, String steps) {
    }

    public static class MapCollector {
        private final Map<Coordinate, Character> map = new HashMap<>();
        int currentRowIndex = 0;
        int currentColumnIndex = 0;

        public void addPoint(char character) {
            if (character == '\n') {
                currentRowIndex++;
                currentColumnIndex = 0;
            } else {
                map.put(new Coordinate(currentColumnIndex, currentRowIndex), character);
                currentColumnIndex++;
            }
        }

        public Map<Coordinate, Character> map() {
            return map;
        }
    }
}
