package com.adventofcode.y2026;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;

public class Day10 {
    private static final List<Direction> DIRECTIONS = List.of(Direction.RIGHT, Direction.LEFT, Direction.UP, Direction.DOWN);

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

        return GraphSearch.aStar(
                        robots,
                        shelters::equals,
                        positions -> nextPositions(region, positions),
                        positions -> calculateHeuristic(region, positions, shelters))
                .map(result -> toDirections(region, result.path()));
    }

    private static List<GraphSearch.NextNode<List<Coordinate>>> nextPositions(RegionMap region, List<Coordinate> positions) {
        List<GraphSearch.NextNode<List<Coordinate>>> neighbors = new ArrayList<>(DIRECTIONS.size());
        for (Direction direction : DIRECTIONS) {
            List<Coordinate> next = region.moveRobots(positions, command(direction));
            if (!next.equals(positions)) {
                neighbors.add(new GraphSearch.NextNode<>(next, 1));
            }
        }
        return neighbors;
    }

    private static String toDirections(RegionMap region, List<List<Coordinate>> path) {
        StringBuilder directions = new StringBuilder(path.size() - 1);
        for (int i = 1; i < path.size(); i++) {
            directions.append(directionBetween(region, path.get(i - 1), path.get(i)));
        }
        return directions.toString();
    }

    private static char directionBetween(RegionMap region, List<Coordinate> from, List<Coordinate> to) {
        for (Direction direction : DIRECTIONS) {
            char command = command(direction);
            if (region.moveRobots(from, command).equals(to)) {
                return command;
            }
        }
        throw new IllegalStateException("No direction connects consecutive robot positions");
    }

    private static char command(Direction direction) {
        return switch (direction) {
            case RIGHT -> 'R';
            case LEFT -> 'L';
            case UP -> 'U';
            case DOWN -> 'D';
        };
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
                        for (Direction direction : DIRECTIONS) {
                            Coordinate next = coordinate.move(direction);
                            if (next.getValue(map).filter(c -> c != '#').isPresent()) {
                                pointTransitions.put(command(direction), next);
                            }
                        }

                        transitions.put(coordinate, pointTransitions);
                    }
                }
            }
            Map<Coordinate, Map<Coordinate, Integer>> sheltersDistances = new HashMap<>();
            CharGrid grid = new CharGrid(map);
            List<Coordinate> robots = grid.findAll('@');
            List<Coordinate> shelters = grid.findAll('S');
            for (Coordinate shelter : shelters) {
                sheltersDistances.put(shelter, GraphSearch.bfs(shelter, coordinate -> transitions.get(coordinate).values()));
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
}
