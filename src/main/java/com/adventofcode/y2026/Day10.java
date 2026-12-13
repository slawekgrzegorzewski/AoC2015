package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;

import static java.util.Optional.empty;
import static java.util.Optional.of;

public class Day10 {
    private final List<RegionMap> regions;


    public Day10() throws IOException {
        this.regions = Input.day10();
    }

    long part1() {
        return regions.stream()
                .mapToLong(Day10::regionPaths)
                .reduce(1, (a, b) -> a * b);
    }

    private static int regionPaths(RegionMap region) {
        return region.robotToShelter()
                .entrySet()
                .stream()
                .mapToInt(robotShelter -> region.sheltersDistances().get(robotShelter.getValue()).get(robotShelter.getKey()))
                .sum();
    }

    long part2() {
        return regions.stream()
                .mapToLong(region -> findPath(region).orElseThrow().length())
                .reduce(1, (a, b) -> a * b);
    }

    public Optional<String> findPath(RegionMap region) {
        List<Coordinate> robots = new ArrayList<>();
        List<Coordinate> shelters = new ArrayList<>();
        region.robotToShelter()
                .forEach((robot, shelter) -> {
                    robots.add(robot);
                    shelters.add(shelter);
                });

        PriorityQueue<AStarNode> openSet = new PriorityQueue<>();
        Map<List<Coordinate>, Integer> bestGCost = new HashMap<>();

        int initialH = calculateHeuristic(region, robots, shelters);
        openSet.add(new AStarNode(robots, "", 0, initialH));
        bestGCost.put(robots, 0);

        while (!openSet.isEmpty()) {
            AStarNode current = openSet.poll();
            List<Coordinate> currentPositions = current.positions();

            if (current.gCost() > bestGCost.getOrDefault(currentPositions, Integer.MAX_VALUE)) {
                continue;
            }

            if (currentPositions.equals(shelters)) {
                return Optional.of(current.path());
            }

            int nextG = current.gCost() + 1;

            for (char direction : new char[]{'R', 'L', 'U', 'D'}) {
                List<Coordinate> nextPositions = region.moveRobots(currentPositions, direction);
                if (nextPositions.equals(currentPositions)) {
                    continue;
                }
                if (nextG < bestGCost.getOrDefault(nextPositions, Integer.MAX_VALUE)) {
                    bestGCost.put(nextPositions, nextG);
                    int h = calculateHeuristic(region, nextPositions, shelters);
                    openSet.add(new AStarNode(
                            nextPositions,
                            current.path() + direction,
                            nextG,
                            nextG + h
                    ));
                }
            }
        }
        return Optional.empty();
    }

    private int calculateHeuristic(RegionMap region, List<Coordinate> current, List<Coordinate> targets) {
        int maxDist = 0;
        for (int i = 0; i < current.size(); i++) {
            int dist = region.sheltersDistances().get(targets.get(i)).getOrDefault(current.get(i), Integer.MIN_VALUE);
            if (dist > maxDist) {
                maxDist = dist;
            }
        }
        return maxDist;
    }

    public record Coordinate(int x, int y) {
        public Coordinate up() {
            return new Coordinate(x, y - 1);
        }

        public Coordinate down() {
            return new Coordinate(x, y + 1);
        }

        public Coordinate left() {
            return new Coordinate(x - 1, y);
        }

        public Coordinate right() {
            return new Coordinate(x + 1, y);
        }
    }

    public record RegionMap(Map<Coordinate, Coordinate> robotToShelter,
                            Map<Coordinate, Map<Character, Coordinate>> transitions,
                            Map<Coordinate, Map<Coordinate, Integer>> sheltersDistances) {

        public RegionMap {
            robotToShelter = Map.copyOf(robotToShelter);
            transitions = copyNestedMap(transitions);
            sheltersDistances = copyNestedMap(sheltersDistances);
        }

        private static <K, L, V> Map<K, Map<L, V>> copyNestedMap(
                Map<K, Map<L, V>> source
        ) {
            Map<K, Map<L, V>> copy = new HashMap<>();
            source.forEach((key, inner) -> copy.put(key, Map.copyOf(inner)));
            return Map.copyOf(copy);
        }

        public RegionMap(char[][] map) {
            Map<Coordinate, Map<Character, Coordinate>> transitions = new HashMap<>();
            for (int y = 0; y < map.length; y++) {
                char[] line = map[y];
                for (int x = 0; x < line.length; x++) {
                    Coordinate coordinate = new Coordinate(x, y);
                    if (map[y][x] != '#') {
                        Map<Character, Coordinate> pointTransitions = new HashMap<>();
                        Coordinate up = coordinate.up();
                        if (get(map, up).filter(c -> c != '#').isPresent()) {
                            pointTransitions.put('U', up);
                        }
                        Coordinate down = coordinate.down();
                        if (get(map, down).filter(c -> c != '#').isPresent()) {
                            pointTransitions.put('D', down);
                        }
                        Coordinate left = coordinate.left();
                        if (get(map, left).filter(c -> c != '#').isPresent()) {
                            pointTransitions.put('L', left);
                        }
                        Coordinate right = coordinate.right();
                        if (get(map, right).filter(c -> c != '#').isPresent()) {
                            pointTransitions.put('R', right);
                        }

                        transitions.put(coordinate, pointTransitions);
                    }
                }
            }
            Map<Coordinate, Map<Coordinate, Integer>> sheltersDistances = new HashMap<>();
            List<Coordinate> robots = find(map, '@');
            List<Coordinate> shelters = find(map, 'S');
            for (Coordinate shelter : shelters) {
                Map<Coordinate, Integer> distances = new HashMap<>();
                distances.put(shelter, 0);
                ArrayDeque<Coordinate> toVisit = new ArrayDeque<>();
                toVisit.addLast(shelter);
                while (!toVisit.isEmpty()) {
                    Coordinate coordinate = toVisit.removeFirst();
                    int coordinateChildrenDistance = distances.get(coordinate) + 1;
                    for (Coordinate next : transitions.get(coordinate).values()) {
                        if (distances.containsKey(next)) continue;
                        toVisit.add(next);
                        distances.put(next, coordinateChildrenDistance);
                    }
                }
                sheltersDistances.put(shelter, distances);
            }
            Map<Coordinate, Coordinate> robotsToShelters = new HashMap<>();
            for (Coordinate robot : robots) {
                for (Coordinate shelter : shelters) {
                    if (sheltersDistances.get(shelter).containsKey(robot)) {
                        if (robotsToShelters.containsKey(robot)) throw new RuntimeException();
                        robotsToShelters.put(robot, shelter);
                    }
                }
            }
            if (robotsToShelters.size() != robots.size()) throw new IllegalStateException();
            this(robotsToShelters, transitions, sheltersDistances);
        }

        public List<Coordinate> moveRobots(List<Coordinate> robots, char direction) {
            return robots.stream()
                    .map(robot -> transitions.get(robot).getOrDefault(direction, robot))
                    .toList();
        }
    }

    private static List<Coordinate> find(char[][] map, char value) {
        List<Coordinate> result = new ArrayList<>();
        for (int y = 0; y < map.length; y++) {
            char[] line = map[y];
            for (int x = 0; x < line.length; x++) {
                if (line[x] == value) {
                    result.add(new Coordinate(x, y));
                }
            }
        }
        return result;
    }

    private static Optional<Character> get(char[][] map, Coordinate c) {
        int x = c.x();
        int y = c.y();
        if (x >= 0 && y >= 0 && x < map[0].length && y < map.length) {
            return of(map[y][x]);
        }
        return empty();
    }

    public record AStarNode(List<Coordinate> positions, String path, int gCost, int fCost)
            implements Comparable<AStarNode> {
        @Override
        public int compareTo(AStarNode other) {
            if (this.fCost != other.fCost) {
                return Integer.compare(this.fCost, other.fCost);
            }
            return Integer.compare(other.gCost, this.gCost);
        }
    }
}
