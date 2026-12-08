package com.adventofcode.y2026.input;

import com.adventofcode.y2026.Day7;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
        return day3(fileLines);
    }

    public static char[][] day3(List<String> fileLines) {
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

    public static Day7.LocationInstructions day7a() throws IOException {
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
                continue;
            }
            throw new IllegalStateException(line + " doesn't match any pattern");
        }
        return new Day7.LocationInstructions(allLocations, directLocations, instructions);
    }

    public record Coordinate(int x, int y) {

    }

    public static class Node {
        public Node(String id, Coordinate location) {
            this.id = id;
            this.location = location;
            connections = new HashMap<>();
        }

        String id;
        Coordinate location;
        Map<Relation, Node> connections;
    }

    public interface Relation {
        Optional<Coordinate> otherSideLocation(Coordinate thisNodeLocation);
    }

    public static class Center implements Relation {
        private final Node firstEnd;

        public Center(Node firstEnd) {
            this.firstEnd = firstEnd;
        }

        @Override
        public Optional<Coordinate> otherSideLocation(Coordinate thisNodeLocation) {
            if (firstEnd.location == null) return Optional.empty();
            return Optional.of(
                    new Coordinate(
                            2 * thisNodeLocation.x() - firstEnd.location.x(),
                            2 * thisNodeLocation.y() - firstEnd.location.y()));
        }
    }

    public static class Side implements Relation {
        private final Node otherEnd;

        public Side(Node otherEnd) {
            this.otherEnd = otherEnd;
        }

        @Override
        public Optional<Coordinate> otherSideLocation(Coordinate thisNodeLocation) {
            if (otherEnd.location == null) return Optional.empty();
            return Optional.of(
                    new Coordinate(
                            Math.divideExact(thisNodeLocation.x() + otherEnd.location.x(), 2),
                            Math.divideExact(thisNodeLocation.y() + otherEnd.location.y(), 2)));
        }
    }

    public static class Vector implements Relation {
        private final int x;
        private final int y;

        public Vector(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public Optional<Coordinate> otherSideLocation(Coordinate thisNodeLocation) {
            return Optional.of(
                    new Coordinate(
                            thisNodeLocation.x() + x,
                            thisNodeLocation.y() + y));
        }
    }

    public static void day7b() throws IOException {
        Map<String, Node> nodesById = new HashMap<>();
        Pattern DIRECT_LOCATION = Pattern.compile("([A-Z]+) is at ([0-9]+),([0-9]+)");
        Pattern BETWEEN = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");
        Pattern VECTOR_FROM = Pattern.compile("([A-Z]+) is ([+-]*[0-9]+),([+-]*[0-9]+) from ([A-Z]+)");
        for (String line : getInputFromFile("/y2026/day7")) {
            Matcher directLocationMatcher = DIRECT_LOCATION.matcher(line);
            if (directLocationMatcher.matches()) {
                String id = directLocationMatcher.group(1);
                Coordinate location = new Coordinate(
                        Integer.parseInt(directLocationMatcher.group(2)),
                        Integer.parseInt(directLocationMatcher.group(3)));
                nodesById.computeIfAbsent(id, nodeId -> new Node(nodeId, null)).location = location;
                continue;
            }
            Matcher betweenMatcher = BETWEEN.matcher(line);
            if (betweenMatcher.matches()) {
                Node center = nodesById.computeIfAbsent(betweenMatcher.group(1), nodeId -> new Node(nodeId, null));
                Node oneEnd = nodesById.computeIfAbsent(betweenMatcher.group(2), nodeId -> new Node(nodeId, null));
                Node otherEnd = nodesById.computeIfAbsent(betweenMatcher.group(3), nodeId -> new Node(nodeId, null));
                center.connections.put(new Center(oneEnd), otherEnd);
                center.connections.put(new Center(otherEnd), oneEnd);
                oneEnd.connections.put(new Side(otherEnd), center);
                otherEnd.connections.put(new Side(oneEnd), center);
                continue;
            }
            Matcher vectorMatcher = VECTOR_FROM.matcher(line);
            if (vectorMatcher.matches()) {
                Node from = nodesById.computeIfAbsent(vectorMatcher.group(1), nodeId -> new Node(nodeId, null));
                Node to = nodesById.computeIfAbsent(vectorMatcher.group(4), nodeId -> new Node(nodeId, null));
                int x = Integer.parseInt(vectorMatcher.group(2));
                int y = Integer.parseInt(vectorMatcher.group(3));
                from.connections.put(new Vector(x, y), to);
                to.connections.put(new Vector(-x, -y), from);
                continue;
            }
            throw new IllegalStateException(line + " doesn't match any pattern");
        }
        Set<Node> nodesWithKnownLocation = nodesById.values().stream().filter(n -> n.location != null).collect(Collectors.toCollection(HashSet::new));
        Set<Node> nodesWithUnknownLocation = nodesById.values().stream().filter(n -> n.location == null).collect(Collectors.toCollection(HashSet::new));
        while(!nodesWithUnknownLocation.isEmpty()){
            Set<Node> newLocations = new HashSet<>();
            for (Node node : nodesWithKnownLocation) {
                node.connections.forEach((r, other) -> {
                    if(other.location == null) {
                        Optional<Coordinate> coordinate = r.otherSideLocation(node.location);
                        if(coordinate.isPresent()){
                            other.location = coordinate.get();
                            newLocations.add(other);
                            nodesWithUnknownLocation.remove(other);
                        }
                    }
                });
            }
            nodesWithKnownLocation.addAll(newLocations);
        }
        System.out.println("");
    }

    public static List<String> day8() throws IOException {
        return getInputFromFile("/y2026/day8");
    }

    public static List<String> day9() throws IOException {
        return getInputFromFile("/y2026/day9");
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
