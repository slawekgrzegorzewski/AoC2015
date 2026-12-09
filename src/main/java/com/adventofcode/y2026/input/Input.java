package com.adventofcode.y2026.input;

import com.adventofcode.y2026.Day8;

import java.io.IOException;
import java.util.*;

import static com.adventofcode.utils.Utils.getInputFromFile;

public class Input {

    public static int[] day1() throws IOException {
        return getInputFromFile("/y2026/day1")
                .stream()
                .mapToInt(Integer::parseInt)
                .toArray();
    }

    public static char[] day2() throws IOException {
        return getInputFromFile("/y2026/day2").getFirst().toCharArray();
    }

    public static char[][] readCharMap() throws IOException {
        List<String> fileLines = getInputFromFile("/y2026/day3");
        return readCharMap(fileLines);
    }

    public static char[][] readCharMap(List<String> fileLines) {
        char[][] map = new char[fileLines.size()][fileLines.getFirst().length()];
        for (int i = 0; i < fileLines.size(); i++) {
            map[i] = fileLines.get(i).toCharArray();
        }
        return map;
    }

    public static List<String> day4() throws IOException {
        return getInputFromFile("/y2026/day4");
    }

    public static List<String> day5() throws IOException {
        return Arrays.stream(getInputFromFile("/y2026/day5")
                        .getFirst()
                        .split("(?U)\\s+"))
                .map(s -> s.substring(1, s.length() - 1))
                .toList();
    }

    public static Map<Integer, Set<Integer>> day6() throws IOException {
        Map<Integer, Set<Integer>> connections = new HashMap<>();
        getInputFromFile("/y2026/day6")
                .stream()
                .map(line -> line.split("-"))
                .forEach(parts -> {
                    int from = Integer.parseInt(parts[0]);
                    List<Integer> toElements = Arrays.stream(parts[1].split(",")).map(Integer::parseInt).toList();
                    Set<Integer> fromNeighbours = connections.computeIfAbsent(from, HashSet::new);
                    for (int to : toElements) {
                        fromNeighbours.add(to);
                        connections.computeIfAbsent(to, HashSet::new).add(from);
                    }
                });
        return connections;
    }

    public static List<String> day7() throws IOException {
        return getInputFromFile("/y2026/day7");
    }

    public static Day8.Parameters day8() throws IOException {
        List<String> inputFromFile = getInputFromFile("/y2026/day8");
        return new Day8.Parameters(
                inputFromFile.get(0).replace("Seed: ", ""),
                Integer.parseInt(inputFromFile.get(1).replace("Password start: ", "")),
                Integer.parseInt(inputFromFile.get(2).replace("Password length: ", ""))
        );
    }

    public static char[][] day9() throws IOException {
        List<String> fileLines = getInputFromFile("/y2026/day9");
        return readCharMap(fileLines);
    }

    public static List<String> day10() throws IOException {
        return getInputFromFile("/y2026/day10");
    }

    public static List<String> day11() throws IOException {
        return getInputFromFile("/y2026/day11");
    }

    public static List<String> day12() throws IOException {
        return getInputFromFile("/y2026/day12");
    }
}
