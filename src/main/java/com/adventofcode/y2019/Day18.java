package com.adventofcode.y2019;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2019.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day18 {
    private final CharGrid map;
    private final Pattern DOOR_PATTERN = Pattern.compile("[A-Z]");
    private final Pattern KEY_PATTERN = Pattern.compile("[a-z]");


    public Day18() throws IOException {
        this.map = Input.day18();
    }

    long part1() {
        Map<Character, Map<BfsNode, Integer>> eachLocationDistances = new HashMap<>();
        List<Coordinate> keys = map.findAll(KEY_PATTERN);
        bfsAndAddAll(map.findAll(Pattern.compile("[@A-Z]")), eachLocationDistances);
        bfsAndAddAll(keys, eachLocationDistances);
        return GraphSearch.aStar(
                new DijkstraNode(map.find('@').orElseThrow(), "@", new HashSet<>(), new HashSet<>()),
                n -> n.ownedKeys.size() == keys.size(),
                n -> dijkstraNextNodes(n, eachLocationDistances),
                part1MstHeuristic(eachLocationDistances)
        ).orElseThrow().cost();
    }

    long part2() {
        Map<Character, Map<BfsNode, Integer>> eachLocationDistances = new HashMap<>();
        Coordinate entryLocation = map.find('@').orElseThrow();
        correctMapData(entryLocation);
        List<Coordinate> entries = map.findAll(Pattern.compile("[!@$%]"));
        List<Coordinate> keys = map.findAll(KEY_PATTERN);
        bfsAndAddAll(map.findAll(Pattern.compile("[!@$%A-Z]")), eachLocationDistances);
        bfsAndAddAll(keys, eachLocationDistances);
        return GraphSearch.aStar(
                new SplitDijkstraNode(entries, List.of("!", "@", "$", "%"), new HashSet<>(), new HashSet<>()),
                n -> n.ownedKeys.size() == keys.size(),
                n -> splitDijkstraNextNodes(n, eachLocationDistances),
                part2MstHeuristic(eachLocationDistances)
        ).orElseThrow().cost();
    }
    private void correctMapData(Coordinate entryLocation) {
        map.setValue(entryLocation.leftUp(), '!');
        map.setValue(entryLocation.rightUp(), '@');
        map.setValue(entryLocation.leftDown(), '$');
        map.setValue(entryLocation.rightDown(), '%');
        map.setValue(entryLocation, '#');
        map.setValue(entryLocation.left(), '#');
        map.setValue(entryLocation.up(), '#');
        map.setValue(entryLocation.down(), '#');
        map.setValue(entryLocation.right(), '#');
    }

    private void bfsAndAddAll(List<Coordinate> nodes, Map<Character, Map<BfsNode, Integer>> eachLocationDistances) {
        for (Coordinate node : nodes) {
            eachLocationDistances.put(
                    map.getValue(node).orElseThrow(),
                    GraphSearch.bfs(new BfsNode(node, map.getValue(node).map(Objects::toString).orElseThrow(), new HashSet<>(), new HashSet<>()),
                                    this::bfsNextNodes)
                            .entrySet()
                            .stream()
                            .filter(entry -> !entry.getKey().symbol().equals("."))
                            .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    Map.Entry::getValue
                            )));
        }
    }

    private List<BfsNode> bfsNextNodes(BfsNode n) {
        return n.coordinate().surroundings()
                .filter(this::isNotWall)
                .map(n1 -> {
                    Set<String> doorsOnTheWay = map.getValue(n1)
                            .map(String::valueOf)
                            .filter(element -> DOOR_PATTERN.matcher(element).matches())
                            .map(element -> {
                                Set<String> doorsList = new HashSet<>(n.doorsOnTheWay());
                                doorsList.add(element);
                                return doorsList;
                            })
                            .orElseGet(() -> new HashSet<>(n.doorsOnTheWay()));
                    Set<String> keysOnTheWay = map.getValue(n1)
                            .map(String::valueOf)
                            .filter(element -> KEY_PATTERN.matcher(element).matches())
                            .map(element -> {
                                Set<String> keysList = new HashSet<>(n.keysOnTheWay());
                                keysList.add(element);
                                return keysList;
                            })
                            .orElseGet(() -> new HashSet<>(n.keysOnTheWay()));
                    return new BfsNode(n1, map.getValue(n1).map(Objects::toString).orElseThrow(), doorsOnTheWay, keysOnTheWay);
                })
                .toList();
    }

    private List<GraphSearch.NextNode<DijkstraNode>> dijkstraNextNodes(DijkstraNode currentNode, Map<Character, Map<BfsNode, Integer>> eachLocationDistances) {
        return eachLocationDistances.get(currentNode.symbol.charAt(0))
                .entrySet()
                .stream()
                .filter(accessibleNodes -> !accessibleNodes.getKey().symbol.equals("."))
                .filter(accessibleNodes -> opensAllDoors(currentNode.ownedKeys(), Set.of(), new HashSet<>(accessibleNodes.getKey().doorsOnTheWay)))
                .map(accessibleNodes -> {
                    BfsNode bfsNode = accessibleNodes.getKey();
                    Set<String> newDoorsOpened = new HashSet<>(currentNode.doorsOpened);
                    Set<String> newOwnedKeys = new HashSet<>(currentNode.ownedKeys);
                    if (opensAllDoors(currentNode.ownedKeys(), currentNode.doorsOpened(), bfsNode.doorsOnTheWay)) {
                        newDoorsOpened.addAll(bfsNode.doorsOnTheWay());
                        newOwnedKeys.addAll(bfsNode.keysOnTheWay());
                    }
                    String currentSymbol = bfsNode.symbol;
                    if (DOOR_PATTERN.matcher(currentSymbol).matches()) {
                        newDoorsOpened.add(currentSymbol);
                    }
                    if (KEY_PATTERN.matcher(currentSymbol).matches()) {
                        newOwnedKeys.add(currentSymbol);
                    }
                    return new GraphSearch.NextNode<>(
                            new DijkstraNode(bfsNode.coordinate, bfsNode.symbol, newDoorsOpened, newOwnedKeys),
                            accessibleNodes.getValue());
                })
                .toList();
    }

    private List<GraphSearch.NextNode<SplitDijkstraNode>> splitDijkstraNextNodes(SplitDijkstraNode currentNode, Map<Character, Map<BfsNode, Integer>> eachLocationDistances) {
        List<GraphSearch.NextNode<SplitDijkstraNode>> nextNodes = new ArrayList<>();
        for (int i1 = 0; i1 < 4; i1++) {
            int i = i1;
            eachLocationDistances.get(currentNode.symbols().get(i).charAt(0))
                    .entrySet()
                    .stream()
                    .filter(accessibleNodes -> !accessibleNodes.getKey().symbol.equals("."))
                    .filter(accessibleNodes -> opensAllDoors(currentNode.ownedKeys(), Set.of(), new HashSet<>(accessibleNodes.getKey().doorsOnTheWay)))
                    .map(accessibleNodes -> {
                        BfsNode bfsNode = accessibleNodes.getKey();
                        Set<String> newDoorsOpened = new HashSet<>(currentNode.doorsOpened);
                        Set<String> newOwnedKeys = new HashSet<>(currentNode.ownedKeys);
                        if (opensAllDoors(currentNode.ownedKeys(), currentNode.doorsOpened(), bfsNode.doorsOnTheWay)) {
                            newDoorsOpened.addAll(bfsNode.doorsOnTheWay());
                            newOwnedKeys.addAll(bfsNode.keysOnTheWay());
                        }
                        String currentSymbol = bfsNode.symbol;
                        if (DOOR_PATTERN.matcher(currentSymbol).matches()) {
                            newDoorsOpened.add(currentSymbol);
                        }
                        if (KEY_PATTERN.matcher(currentSymbol).matches()) {
                            newOwnedKeys.add(currentSymbol);
                        }
                        List<Coordinate> currentCoordinatesCopy = new ArrayList<>(currentNode.coordinates());
                        List<String> currentSymbolsCopy = new ArrayList<>(currentNode.symbols());
                        currentCoordinatesCopy.set(i, bfsNode.coordinate);
                        currentSymbolsCopy.set(i, bfsNode.symbol);
                        return new GraphSearch.NextNode<>(
                                new SplitDijkstraNode(currentCoordinatesCopy, currentSymbolsCopy, newDoorsOpened, newOwnedKeys),
                                accessibleNodes.getValue());
                    })
                    .collect(Collectors.toCollection(() -> nextNodes));
        }
        return nextNodes;
    }

    private boolean opensAllDoors(Set<String> keys, Set<String> doorsToIgnore, Set<String> doors) {
        return doors.stream().filter(Predicate.not(doorsToIgnore::contains)).map(String::toLowerCase).allMatch(keys::contains);
    }

    private boolean isNotWall(Coordinate c) {
        return map.getValue(c).map(String::valueOf).filter(value -> !value.equals("#")).isPresent();
    }

    private static java.util.function.ToLongFunction<DijkstraNode> part1MstHeuristic(Map<Character, Map<BfsNode, Integer>> eachLocationDistances) {
        int[][] distances = relaxedKeyDistances(eachLocationDistances);
        int[] reachableKeys = reachableKeyMasks(distances);
        Map<Integer, Long> mstCosts = new HashMap<>();
        return node -> {
            char position = node.symbol().charAt(0);
            int remaining = reachableKeys[position] & ~keyMask(node.ownedKeys());
            return estimateMst(position, remaining, distances, mstCosts);
        };
    }

    private static java.util.function.ToLongFunction<SplitDijkstraNode> part2MstHeuristic(
            Map<Character, Map<BfsNode, Integer>> eachLocationDistances) {
        int[][] distances = relaxedKeyDistances(eachLocationDistances);
        int[] reachableKeys = reachableKeyMasks(distances);
        Map<Integer, Long> mstCosts = new HashMap<>();
        return node -> {
            int owned = keyMask(node.ownedKeys());
            int counted = 0;
            long total = 0;
            for (String symbol : node.symbols()) {
                char position = symbol.charAt(0);
                int remaining = reachableKeys[position] & ~owned;
                if ((counted & remaining) != 0) {
                    // Summing estimates requires disjoint robot regions.
                    return 0;
                }
                total += estimateMst(position, remaining, distances, mstCosts);
                counted |= remaining;
            }
            return total;
        };
    }

    private static int[][] relaxedKeyDistances(Map<Character, Map<BfsNode, Integer>> eachLocationDistances) {
        int[][] distances = new int['z' + 1][26];
        for (int[] row : distances) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        eachLocationDistances.forEach((source, destinations) -> destinations.forEach((node, distance) -> {
            char target = node.symbol().charAt(0);
            if (target >= 'a' && target <= 'z') {
                distances[source][target - 'a'] = distance;
            }
        }));
        return distances;
    }

    private static int[] reachableKeyMasks(int[][] distances) {
        int[] reachableKeys = new int[distances.length];
        for (int position = 0; position < distances.length; position++) {
            for (int key = 0; key < distances[position].length; key++) {
                if (distances[position][key] != Integer.MAX_VALUE) {
                    reachableKeys[position] |= 1 << key;
                }
            }
        }
        return reachableKeys;
    }

    private static int keyMask(Set<String> keys) {
        int mask = 0;
        for (String key : keys) {
            mask |= 1 << (key.charAt(0) - 'a');
        }
        return mask;
    }

    private static long estimateMst(char position, int remainingKeys, int[][] distances, Map<Integer, Long> mstCosts) {
        if (remainingKeys == 0) {
            return 0;
        }
        int closest = Integer.MAX_VALUE;
        for (int keys = remainingKeys; keys != 0; keys &= keys - 1) {
            int key = Integer.numberOfTrailingZeros(keys);
            closest = Math.min(closest, distances[position][key]);
        }
        return closest + mstCosts.computeIfAbsent(remainingKeys, keys -> mstCost(keys, distances));
    }

    private static long mstCost(int remaining, int[][] distances) {
        List<Integer> keys = new ArrayList<>(Integer.bitCount(remaining));
        for (int mask = remaining; mask != 0; mask &= mask - 1) {
            keys.add(Integer.numberOfTrailingZeros(mask));
        }
        return GraphSearch.minimumSpanningTree(keys, from -> {
            int[] distancesFrom = distances['a' + from];
            var neighbors = new ArrayList<GraphSearch.NextNode<Integer>>(keys.size() - 1);
            for (int to : keys) {
                if (to != from && distancesFrom[to] != Integer.MAX_VALUE) {
                    neighbors.add(new GraphSearch.NextNode<>(to, distancesFrom[to]));
                }
            }
            return neighbors;
        }).orElseThrow().cost();
    }


    public record SplitDijkstraNode(List<Coordinate> coordinates, List<String> symbols, Set<String> doorsOpened,
                                    Set<String> ownedKeys) {
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            SplitDijkstraNode dijkstraNode = (SplitDijkstraNode) o;
            return Objects.equals(coordinates, dijkstraNode.coordinates) && Objects.equals(ownedKeys, dijkstraNode.ownedKeys);
        }

        @Override
        public int hashCode() {
            return Objects.hash(coordinates, ownedKeys);
        }
    }

    public record DijkstraNode(Coordinate coordinate, String symbol, Set<String> doorsOpened, Set<String> ownedKeys) {
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            DijkstraNode dijkstraNode = (DijkstraNode) o;
            return Objects.equals(coordinate, dijkstraNode.coordinate) && Objects.equals(ownedKeys, dijkstraNode.ownedKeys);
        }

        @Override
        public int hashCode() {
            return Objects.hash(coordinate, ownedKeys);
        }
    }

    public record BfsNode(Coordinate coordinate, String symbol, Set<String> doorsOnTheWay, Set<String> keysOnTheWay) {
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            BfsNode bfsNode = (BfsNode) o;
            return Objects.equals(coordinate, bfsNode.coordinate);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(coordinate);
        }
    }

}
