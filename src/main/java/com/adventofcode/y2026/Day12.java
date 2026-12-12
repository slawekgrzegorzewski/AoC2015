package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day12 {
    private final Map<String, Room> input;

    private enum Direction {
        LEFT, RIGHT, UP, DOWN
    }

    public Day12() throws IOException {
        this.input = Input.day12();
    }

    long part1() {
        Map<String, Map<Direction, Map<Direction, Integer>>> mundanePasses = input.values().stream()
                .collect(Collectors.toMap(
                        room -> room.type,
                        room -> {
                            List<LocalCoordinate> exitsList = new ArrayList<>();
                            for (int y = 0; y < room.mundaneMode.length; y++) {
                                char[] line = room.mundaneMode[y];
                                for (int x = 0; x < line.length; x++) {
                                    if ((y == 0 || y == room.mundaneMode.length - 1 || x == 0 || x == line.length - 1) && room.mundaneMode[y][x] == '.') {
                                        exitsList.add(new LocalCoordinate(x, y));
                                    }
                                }
                            }
                            Map<Direction, Map<Direction, Integer>> passes = exitsList.stream()
                                    .collect(Collectors.toMap(
                                            entry -> direction(entry, room.mundaneMode().length - 1),
                                            entry -> distancesFromEntry(room, entry)
                                    ));
                            passes
                                    .entrySet()
                                    .removeIf(e -> e.getValue().isEmpty());
                            return passes;
                        }));
        Map<String, Object> graphs = new HashMap<>();
        recurse("T", graphs, mundanePasses);
        return 0L;
    }

    private void recurse(String type, Map<String, Object> graphs, Map<String, Map<Direction, Map<Direction, Integer>>> mundanePasses) {
        String roomCode = type.substring(type.length() - 1);
        if (type.length() < 9) {
            Room room = input.get(roomCode);
            for (int y = 0; y < room.recursiveMode().length; y++) {
                char[] line = room.recursiveMode()[y];
                for (int x = 0; x < line.length; x++) {
                    recurse(type + room.recursiveMode()[y][x], graphs, mundanePasses);
                }
            }
        } else {
            Room room = input.get(roomCode);
            System.out.println("a");
        }
    }

    private Direction direction(LocalCoordinate key, int maxY) {
        if (key.x() == 0) return Direction.LEFT;
        if (key.y() == 0) return Direction.UP;
        if (key.y() == maxY) return Direction.DOWN;
        return Direction.RIGHT;
    }

    private Map<Direction, Integer> distancesFromEntry(Room room, LocalCoordinate entry) {
        Map<LocalCoordinate, Integer> distances = new HashMap<>();
        Set<LocalCoordinate> visited = new HashSet<>();
        ArrayDeque<LocalCoordinate> toVisit = new ArrayDeque<>();
        visited.add(entry);
        toVisit.add(entry);
        distances.put(entry, 0);
        while (!toVisit.isEmpty()) {
            LocalCoordinate localCoordinate = toVisit.removeFirst();
            List<LocalCoordinate> nextNodes = getNextNodes(localCoordinate, room.mundaneMode());
            for (LocalCoordinate nextNode : nextNodes) {
                if (visited.add(nextNode)) {
                    toVisit.addLast(nextNode);
                    distances.put(nextNode, distances.get(localCoordinate) + 1);
                }
            }
        }
        return distances.entrySet().stream()
                .filter(e ->
                        (e.getKey().x() == 0 || e.getKey().y() == 0 || e.getKey().x() == room.mundaneMode()[0].length - 1 || e.getKey().y() == room.mundaneMode().length - 1)
                                && !e.getKey().equals(entry))
                .filter(e -> e.getValue() > 0)
                .collect(Collectors.toMap(
                        e -> direction(e.getKey(), room.mundaneMode().length - 1),
                        Map.Entry::getValue
                ));
    }

    private List<LocalCoordinate> getNextNodes(LocalCoordinate localCoordinate, char[][] map) {
        return Stream.of(localCoordinate.up(), localCoordinate.down(), localCoordinate.left(), localCoordinate.right())
                .filter(lc -> get(map, lc).filter(c -> c == '.').isPresent())
                .toList();
    }

    private Optional<Character> get(char[][] map, LocalCoordinate localCoordinate) {
        if (localCoordinate.x() >= 0 && localCoordinate.y() >= 0 && localCoordinate.x() < map[0].length && localCoordinate.y() < map.length) {
            return Optional.of(map[localCoordinate.y()][localCoordinate.x()]);
        }
        return Optional.empty();
    }

    long part2() {
        return 0L;
    }

    public record Room(String type, char[][] recursiveMode, char[][] mundaneMode) {
    }

    public record LocalCoordinate(int x, int y) {
        LocalCoordinate up() {
            return new LocalCoordinate(x, y - 1);
        }

        LocalCoordinate down() {
            return new LocalCoordinate(x, y + 1);
        }

        LocalCoordinate left() {
            return new LocalCoordinate(x - 1, y);
        }

        LocalCoordinate right() {
            return new LocalCoordinate(x + 1, y);
        }

    }
}
