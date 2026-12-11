package com.adventofcode.y2026.input;

import com.adventofcode.y2026.Day7;
import com.adventofcode.y2026.Day8;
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

    public record Center(Node firstEnd) implements Relation {

        @Override
        public Optional<Coordinate> otherSideLocation(Coordinate thisNodeLocation) {
            if (firstEnd.location == null) return Optional.empty();
            return Optional.of(
                    new Coordinate(
                            2 * thisNodeLocation.x() - firstEnd.location.x(),
                            2 * thisNodeLocation.y() - firstEnd.location.y()));
        }
    }

    public record Side(Node otherEnd) implements Relation {
        @Override
        public Optional<Coordinate> otherSideLocation(Coordinate thisNodeLocation) {
            if (otherEnd.location == null) return Optional.empty();
            return Optional.of(
                    new Coordinate(
                            Math.divideExact(thisNodeLocation.x() + otherEnd.location.x(), 2),
                            Math.divideExact(thisNodeLocation.y() + otherEnd.location.y(), 2)));
        }
    }

    public record Vector(int x, int y) implements Relation {

        @Override
        public Optional<Coordinate> otherSideLocation(Coordinate thisNodeLocation) {
            return Optional.of(
                    new Coordinate(
                            thisNodeLocation.x() + x,
                            thisNodeLocation.y() + y));
        }
    }

    public static void day7b() throws IOException {
        Pattern DIRECT_LOCATION = Pattern.compile("([A-Z]+) is at ([0-9]+),([0-9]+)");
        Pattern BETWEEN = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");
        Pattern VECTOR_FROM = Pattern.compile("([A-Z]+) is ([+-]*[0-9]+),([+-]*[0-9]+) from ([A-Z]+)");
        List<String> inputFromFile = getInputFromFile("/y2026/day7");
        int previousSize = 0;
        int size = inputFromFile.size();
        while (size != previousSize) {
            previousSize = size;
            inputFromFile = optimizeBetween(inputFromFile, BETWEEN);
            inputFromFile = optimizeVectors(inputFromFile, VECTOR_FROM);
            size = inputFromFile.size();
        }

        Files.write(Path.of("src/main/resources/y2026/day7a"), inputFromFile);

        Map<String, Node> nodesById = new HashMap<>();
        for (String line : inputFromFile) {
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
                from.connections.put(new Vector(-x, -y), to);
                to.connections.put(new Vector(x, y), from);
                continue;
            }
            throw new IllegalStateException(line + " doesn't match any pattern");
        }
        List<Node> centersWithVectorToSide = nodesById.values().stream()
                .filter(candidate -> {
                    Set<Node> vectorTargets = candidate.connections.entrySet().stream()
                            .filter(connection -> connection.getKey() instanceof Vector)
                            .map(Map.Entry::getValue)
                            .collect(Collectors.toSet());
                    return candidate.connections.entrySet().stream()
                            .anyMatch(connection -> connection.getKey() instanceof Center center
                                    && (vectorTargets.contains(center.firstEnd())
                                    || vectorTargets.contains(connection.getValue())));
                })
                .sorted(Comparator.comparing(candidate -> candidate.id))
                .toList();
        System.out.println("Centra z wektorem do własnego boku "
                + centersWithVectorToSide.stream().map(center -> center.id).toList());

        calculateDistances(nodesById);
        Node node = nodesById.get("X");
        Set<Node> visited = new HashSet<>();
        visited.add(node);
        Deque<Node> toVisit = new ArrayDeque<>();
        toVisit.addLast(node);
        while (!toVisit.isEmpty()) {
            node = toVisit.removeFirst();
            visited.add(node);
//            System.out.println(node.id + " lokalizacja " + (node.location == null ? "nieznana" : (node.location.x + "," + node.location.y)));
//            System.out.println("\tma połączenia do:");
            node.connections.entrySet()
                    .stream()
                    .peek(e -> {
                        String description = switch (e.getKey()) {
                            case Side s -> "bok z centrum " + e.getValue().id + " i drugim bokiem " + s.otherEnd.id;
                            case Center c -> "centrum z bokami " + c.firstEnd.id + " i " + e.getValue().id;
                            case Vector v -> "wektor " + v.x + "," + v.y + " do " + e.getValue().id;
                            default -> throw new RuntimeException();
                        };
//                        System.out.println("\t\t" + description);
                    })
                    .filter(e -> !visited.contains(e.getValue()))
                    .filter(e -> !toVisit.contains(e.getValue()))
                    .forEach(e -> toVisit.addLast(e.getValue()));
        }
        Map<Coordinate, List<Node>> collect = nodesById.values()
                .stream()
                .filter(n -> n.location != null)
                .collect(Collectors.groupingBy(
                        n -> n.location,
                        Collectors.toList()
                ));
        collect.entrySet()
                .stream()
                .filter(e -> e.getValue().size()>1)
                .forEach(e -> {
                    System.out.println("Lokacja: " + e.getKey() +"\n\tMa węzły:");
                    e.getValue().forEach(
                            n -> System.out.println("\t" + n.id)
                    );
                });
        exportDay7Graph(Path.of("./graph"), nodesById);
    }

    private static @NonNull List<String> optimizeVectors(List<String> inputFromFile, Pattern VECTOR_FROM) {
        List<String> newLines = new ArrayList<>();
        List<Set<String>> aliases = new ArrayList<>();
        Map<String, Map<Coordinate, List<String>>> vectorAgregations = new HashMap<>();
        for (String line : inputFromFile) {
            Matcher vectorMatcher = VECTOR_FROM.matcher(line);
            if (vectorMatcher.matches()) {
                String from = vectorMatcher.group(1);
                String to = vectorMatcher.group(4);
                int x = Integer.parseInt(vectorMatcher.group(2));
                int y = Integer.parseInt(vectorMatcher.group(3));
                vectorAgregations.computeIfAbsent(from, _ -> new HashMap<>())
                        .computeIfAbsent(new Coordinate(x, y), _ -> new ArrayList<>())
                        .add(to);
                vectorAgregations.computeIfAbsent(to, _ -> new HashMap<>())
                        .computeIfAbsent(new Coordinate(-x, -y), _ -> new ArrayList<>())
                        .add(from);
            }
        }
        for (Map.Entry<String, Map<Coordinate, List<String>>> e : vectorAgregations.entrySet()) {
            for (Map.Entry<Coordinate, List<String>> e1 : e.getValue().entrySet()) {
                if (e1.getValue().size() > 1) {
                    Set<String> any = aliases.stream().filter(set -> set.stream().anyMatch(e2 -> e1.getValue().contains(e2))).findAny()
                            .orElseGet(() -> {
                                HashSet<String> a = new HashSet<>();
                                aliases.add(a);
                                return a;
                            });
                    any.addAll(e1.getValue());
                }
            }
        }
        for (String line : inputFromFile) {
            newLines.add(replaceAliases(line, aliases));
        }
        newLines = newLines.stream().distinct().toList();
        return newLines;
    }

    private static List<String> optimizeBetween(List<String> inputFromFile, Pattern BETWEEN) {
        Map<String, Map<String, List<String>>> betweenAgregations = new HashMap<>();
        for (String line : inputFromFile) {
            Matcher betweenMatcher = BETWEEN.matcher(line);
            if (betweenMatcher.matches()) {
                String center = betweenMatcher.group(1);
                String oneEnd = betweenMatcher.group(2);
                String otherEnd = betweenMatcher.group(3);
                betweenAgregations.computeIfAbsent(center, _ -> new HashMap<>()).computeIfAbsent(oneEnd, _ -> new ArrayList<>()).add(otherEnd);
                betweenAgregations.get(center).computeIfAbsent(otherEnd, _ -> new ArrayList<>()).add(oneEnd);
                betweenAgregations.computeIfAbsent(oneEnd, _ -> new HashMap<>()).computeIfAbsent(otherEnd, _ -> new ArrayList<>()).add(center);
                betweenAgregations.computeIfAbsent(otherEnd, _ -> new HashMap<>()).computeIfAbsent(oneEnd, _ -> new ArrayList<>()).add(center);
            }
        }
//        SG lokalizacja nieznana
//        ma połączenia do:
//        bok z centrum GKFBN i drugim bokiem JHCBHS
//        bok z centrum WHCWDW i drugim bokiem JHCBHS
        List<Set<String>> aliases = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<String>>> e : betweenAgregations.entrySet()) {
            for (Map.Entry<String, List<String>> e1 : e.getValue().entrySet()) {
                if (e1.getValue().size() > 1) {
                    Set<String> aliasSet = aliases.stream()
                            .filter(set -> set.stream().anyMatch(e2 -> e1.getValue().contains(e2)))
                            .findAny()
                            .orElseGet(() -> {
                                HashSet<String> a = new HashSet<>();
                                aliases.add(a);
                                return a;
                            });
                    aliasSet.addAll(e1.getValue());
                }
            }
        }
        List<String> newLines = new ArrayList<>();
        for (String line : inputFromFile) {
            newLines.add(replaceAliases(line, aliases));
        }
        aliases.clear();
        return newLines.stream().distinct().toList();
    }

    private static String replaceAliases(String line, List<Set<String>> aliases) {
        for (Set<String> alias : aliases) {
            List<String> list = alias.stream().sorted().toList();
            String replacement =
                    alias.contains("X")
                            ? "X"
                            : alias.contains("SHOVEL")
                            ? "SHOVEL"
                            : list.getFirst();
            List<String> toReplace = list.stream().filter(e -> !e.equals(replacement)).toList();
            for (String s : toReplace) {
                line = line.replaceAll("\\b" + s + "\\b", replacement);
            }
        }
        return line;
    }

    public static void exportDay7Graph(Path output, Map<String, Node> nodesById) throws IOException {
        Node start = nodesById.get("X");
        if (start == null) {
            throw new IllegalArgumentException("Graph does not contain node X");
        }
        exportGraph(List.of(start), output, start);
    }

    public static void exportGraph(Collection<Node> nodes, Path output) throws IOException {
        exportGraph(nodes, output, null);
    }

    private static void exportGraph(Collection<Node> nodes, Path output, Node start) throws IOException {
        Map<String, Node> nodesById = new TreeMap<>();
        Deque<Node> pending = new ArrayDeque<>(nodes);
        while (!pending.isEmpty()) {
            Node node = pending.removeFirst();
            if (nodesById.putIfAbsent(node.id, node) == null) {
                pending.addAll(node.connections.values());
            }
        }

        StringBuilder dot = new StringBuilder("""
                digraph {
                  graph [layout=neato, overlap=false, sep="+18", splines=curved, outputorder=edgesfirst, pad=0.25];
                  node [shape=box, style="rounded,filled", fillcolor="#f5f8fc", color="#64748b",
                        fontcolor="#0f172a", fontname="Helvetica", fontsize=12, margin="0.14,0.08"];
                  edge [arrowsize=0.65, penwidth=0.9, fontname="Helvetica", fontsize=9];
                """);
        for (Node node : nodesById.values()) {
            String label = node.id;
            if (node.location != null) {
                label += "\n(" + node.location.x() + ", " + node.location.y() + ")";
            }
            dot.append("  ").append(quoteDot(node.id))
                    .append(" [label=").append(quoteDot(label));
            if (node == start) {
                dot.append(", fillcolor=\"#fde68a\", color=\"#92400e\", penwidth=2");
            }
            dot.append("];\n");
        }
        for (Node node : nodesById.values()) {
            String source = quoteDot(node.id);
            node.connections.entrySet().stream()
                    .map(edge -> {
                        Relation relation = edge.getKey();
                        String label = quoteDot(relationLabel(relation));
                        String color = quoteDot(relationColor(relation));
                        return "  " + source + " -> " + quoteDot(edge.getValue().id)
                                + " [label=" + label + ", tooltip=" + label + ", color=" + color
                                + ", fontcolor=" + color + "];\n";
                    })
                    .sorted()
                    .forEach(dot::append);
        }
        Files.writeString(output, dot.append("}\n"));
    }

    private static String relationColor(Relation relation) {
        return switch (relation) {
            case Vector ignored -> "#2563a6";
            case Center ignored -> "#8052a1";
            case Side ignored -> "#237f6f";
            default -> "#64748b";
        };
    }

    private static String relationLabel(Relation relation) {
        return switch (relation) {
            case Center center -> "Center (" + center.firstEnd.id + ")";
            case Side side -> "Side (" + side.otherEnd.id + ")";
            case Vector vector -> "Vector (" + vector.x + ", " + vector.y + ")";
            default -> relation.toString();
        };
    }

    private static String quoteDot(String text) {
        return "\"" + text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\n", "\\n") + "\"";
    }

    private static void calculateDistances(Map<String, Node> nodesById) {
        Set<Node> nodesWithKnownLocation = nodesById.values().stream().filter(n -> n.location != null).collect(Collectors.toCollection(HashSet::new));
        Set<Node> nodesWithUnknownLocation = nodesById.values().stream().filter(n -> n.location == null).collect(Collectors.toCollection(HashSet::new));
        while (!nodesWithUnknownLocation.isEmpty()) {
            int size = nodesWithKnownLocation.size();
            Set<Node> newLocations = new HashSet<>();
            for (Node node : nodesWithKnownLocation) {
                node.connections.forEach((r, other) -> {
                    if (other.location == null) {
                        Optional<Coordinate> coordinate = r.otherSideLocation(node.location);
                        if (coordinate.isPresent()) {
                            other.location = coordinate.get();
                            newLocations.add(other);
                            nodesWithUnknownLocation.remove(other);
                        }
                    }
                });
            }
            nodesWithKnownLocation.addAll(newLocations);
            if (size == nodesWithKnownLocation.size()) break;
        }
        System.out.println("done");
    }

    public static Day8.Parameters day8() throws IOException {
        List<String> inputFromFile = getInputFromFile("/y2026/day8");
        return new Day8.Parameters(
                inputFromFile.get(0).replace("Seed: ", ""),
                Integer.parseInt(inputFromFile.get(1).replace("Password start: ", "")),
                Integer.parseInt(inputFromFile.get(2).replace("Password length: ", ""))
        );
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
