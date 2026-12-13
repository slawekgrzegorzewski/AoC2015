package com.adventofcode.y2026.input;

import com.adventofcode.y2026.Day7;
import com.adventofcode.y2026.Day8;
import com.adventofcode.y2026.Day10;
import com.adventofcode.y2026.Day12;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    public static char[][] day3() throws IOException {
        List<String> fileLines = getInputFromFile("/y2026/day3");
        return linesToCharMap(fileLines);
    }

    public static char[][] linesToCharMap(List<String> fileLines) {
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

    public static Day7.LocationInstructions day7() throws IOException {
        Pattern DIRECT_LOCATION = Pattern.compile("([A-Z]+) is at ([0-9]+),([0-9]+)");
        Pattern BETWEEN = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");
        Pattern VECTOR_FROM = Pattern.compile("([A-Z]+) is ([+-]*[0-9]+),([+-]*[0-9]+) from ([A-Z]+)");
        Set<String> allLocations = new HashSet<>();
        Map<String, Day7.DirectLocation> directLocations = new HashMap<>();
        Map<String, Set<Object>> instructions = new HashMap<>();
        for (String line : getInputFromFile("/y2026/day7")) {
            Matcher directLocationMatcher = DIRECT_LOCATION.matcher(line);
            if (directLocationMatcher.matches()) {
                String id = directLocationMatcher.group(1);
                allLocations.add(id);
                directLocations.put(
                        id,
                        new Day7.DirectLocation(
                                Integer.parseInt(directLocationMatcher.group(2)),
                                Integer.parseInt(directLocationMatcher.group(3))));
                continue;
            }
            Matcher betweenMatcher = BETWEEN.matcher(line);
            if (betweenMatcher.matches()) {
                String center = betweenMatcher.group(1);
                String oneEnd = betweenMatcher.group(2);
                String otherEnd = betweenMatcher.group(3);
                allLocations.add(center);
                allLocations.add(oneEnd);
                allLocations.add(otherEnd);
                instructions.computeIfAbsent(center, _ -> new HashSet<>())
                        .add(new Day7.BetweenInstruction(oneEnd, otherEnd));
                instructions.computeIfAbsent(oneEnd, _ -> new HashSet<>())
                        .add(new Day7.OtherEndFromBetweenInstruction(center, otherEnd));
                instructions.computeIfAbsent(otherEnd, _ -> new HashSet<>())
                        .add(new Day7.OtherEndFromBetweenInstruction(center, oneEnd));
                continue;
            }
            Matcher vectorMatcher = VECTOR_FROM.matcher(line);
            if (vectorMatcher.matches()) {
                String from = vectorMatcher.group(1);
                String to = vectorMatcher.group(4);
                allLocations.add(from);
                allLocations.add(to);
                int x = Integer.parseInt(vectorMatcher.group(2));
                int y = Integer.parseInt(vectorMatcher.group(3));
                instructions.computeIfAbsent(from, _ -> new HashSet<>())
                        .add(new Day7.VectorFromInstruction(to, x, y));
                instructions.computeIfAbsent(to, _ -> new HashSet<>())
                        .add(new Day7.VectorFromInstruction(from, -x, -y));
                continue;
            }
            throw new IllegalStateException(line + " doesn't match any pattern");
        }
        return new Day7.LocationInstructions(allLocations, directLocations, instructions);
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
        return linesToCharMap(fileLines);
    }

    public static List<Day10.RegionMap> day10() throws IOException {
        List<String> inputFromFile = getInputFromFile("/y2026/day10");
        List<Day10.RegionMap> result = new ArrayList<>();
        List<String> map = new ArrayList<>();
        for (String line : inputFromFile) {
            if ("".equals(line)) {
                result.add(new Day10.RegionMap(linesToCharMap(map)));
                map.clear();
            } else {
                map.add(line);
            }
        }
        if (!map.isEmpty()) {
            result.add(new Day10.RegionMap(linesToCharMap(map)));
        }
        return result;
    }

    public static List<String> day11() throws IOException {
        return getInputFromFile("/y2026/day11");
    }

    public static Map<String, Day12.Room> day12() throws IOException {
        Map<String, Day12.Room> rooms = new HashMap<>();
        List<String> lines = getInputFromFile("/y2026/day12");
        String roomType = null;
        List<String> recursiveModeLines = new ArrayList<>();
        List<String> mundaneModeLines = new ArrayList<>();
        boolean recursiveSection = true;
        for (String line : lines) {
            if (line.isBlank()) {
                if (!recursiveSection) {
                    rooms.put(
                            roomType,
                            new Day12.Room(roomType, linesToCharMap(recursiveModeLines), linesToCharMap(mundaneModeLines))
                    );
                    roomType = null;
                    recursiveModeLines.clear();
                    mundaneModeLines.clear();
                    recursiveSection = true;
                }
                if (!recursiveModeLines.isEmpty()) {
                    recursiveSection = false;
                }
                continue;
            }
            if (roomType == null) {
                roomType = line.substring(6, 7);
            } else {
                (recursiveSection ? recursiveModeLines : mundaneModeLines).add(line);
            }
        }
        rooms.put(
                roomType,
                new Day12.Room(roomType, linesToCharMap(recursiveModeLines), linesToCharMap(mundaneModeLines))
        );
        return rooms;
    }
}
