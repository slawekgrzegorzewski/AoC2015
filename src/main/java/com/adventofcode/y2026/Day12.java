package com.adventofcode.y2026;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day12 {
    private final Map<String, Room> roomDefinitions;

    public Day12() throws IOException {
        this.roomDefinitions = Input.day12();
    }

    long part1() {
        return new RecursiveExpander(roomDefinitions)
                .getPasses(new RecursiveId(9, "T"))
                .get(Direction.LEFT)
                .get(Direction.RIGHT);
    }

    private static class RecursiveExpander {
        private final Map<String, Room> roomDefinitions;
        private final Map<RecursiveId, Passes> recursiveLevelPasses = new HashMap<>();
        private final int midpoint;
        private final List<LocalCoordinate> exitsList;

        private RecursiveExpander(Map<String, Room> roomDefinitions) {
            this.roomDefinitions = roomDefinitions;
            Room next = this.roomDefinitions.values().iterator().next();
            midpoint = next.mundaneMode().length / 2;
            exitsList = List.of(
                    new LocalCoordinate(midpoint, 0),
                    new LocalCoordinate(0, midpoint),
                    new LocalCoordinate(midpoint, 2 * midpoint),
                    new LocalCoordinate(2 * midpoint, midpoint));
        }

        public Passes getPasses(RecursiveId recursiveId) {
            if (!recursiveLevelPasses.containsKey(recursiveId)) {
                expand(recursiveId);
            }
            return recursiveLevelPasses.get(recursiveId);
        }

        private void expand(RecursiveId recursiveId) {
            recursiveLevelPasses.put(
                    recursiveId,
                    new Passes(exitsList.stream()
                            .collect(Collectors.toMap(
                                    localCoordinate -> direction(localCoordinate, 2 * midpoint),
                                    localCoordinate -> getExitDistances(recursiveId, localCoordinate)
                            ))));
        }

        private Map<Direction, Long> getExitDistances(RecursiveId recursiveId, LocalCoordinate localCoordinate) {
            return getDistances(recursiveId, localCoordinate)
                    .entrySet()
                    .stream()
                    .filter(
                            e -> e.getKey().isExit(2 * midpoint))
                    .filter(e -> !e.getKey().localCoordinate().equals(localCoordinate))
                    .collect(Collectors.toMap(
                            e -> e.getKey().direction(),
                            Map.Entry::getValue));
        }

        private Map<Node, Long> getDistances(RecursiveId recursiveId, LocalCoordinate localCoordinate) {
            Room room = roomDefinitions.get(recursiveId.roomType());
            return recursiveId.level() == 0
                    ? distancesFromMundaneMode(room, localCoordinate)
                    : distancesFromRecursiveMode(room, recursiveId.level(), localCoordinate);
        }

        private Map<Node, Long> distancesFromMundaneMode(Room room, LocalCoordinate entry) {
            return GraphSearch.dijkstra(entry, lc -> getNextMundaneNodes(lc, room.mundaneMode()))
                    .entrySet()
                    .stream()
                    .filter(e -> onEdge(room, e.getKey()))
                    .filter(e -> !e.getKey().equals(entry))
                    .collect(Collectors.toMap(
                            e -> new Node(false, direction(e.getKey(), room.mundaneMode().length - 1), e.getKey()),
                            Map.Entry::getValue
                    ));
        }

        private Map<Node, Long> distancesFromRecursiveMode(Room room, int level, LocalCoordinate localCoordinate) {
            return GraphSearch.dijkstra(
                    new Node(true, direction(localCoordinate, 2 * midpoint), localCoordinate),
                    node -> {
                        RecursiveId nextRecursionId = new RecursiveId(
                                level - 1,
                                "" + room.recursiveMode()[node.localCoordinate().y()][node.localCoordinate().x()]);
                        return getNextRecursiveNodes(room, node, nextRecursionId);
                    });
        }

        private List<GraphSearch.NextNode<Node>> getNextRecursiveNodes(Room room, Node node, RecursiveId nextRecursionId) {
            return node.entry
                    ? getInternalTransitions(nextRecursionId, node)
                    : moveToAdjacentRoom(room, node).map(List::of).orElse(List.of());
        }

        private List<GraphSearch.NextNode<Node>> getInternalTransitions(RecursiveId recursionId, Node node) {
            return getPasses(recursionId)
                    .get(node.direction)
                    .entrySet()
                    .stream()
                    .map(e -> new GraphSearch.NextNode<>(
                            new Node(false, e.getKey(), node.localCoordinate()),
                            e.getValue()))
                    .toList();
        }

        private Optional<GraphSearch.NextNode<Node>> moveToAdjacentRoom(Room room, Node node) {
            LocalCoordinate nextLocalCoordinate = node.localCoordinate().direction(node.direction);
            return get(room.recursiveMode(), nextLocalCoordinate)
                    .map(_ -> new GraphSearch.NextNode<>(
                            new Node(true, node.direction().opposite(), nextLocalCoordinate),
                            1));
        }

        private List<GraphSearch.NextNode<LocalCoordinate>> getNextMundaneNodes(LocalCoordinate localCoordinate, char[][] mundaneMap) {
            return Stream.of(localCoordinate.up(), localCoordinate.down(), localCoordinate.left(), localCoordinate.right())
                    .filter(lc -> get(mundaneMap, lc).filter(c -> c == '.').isPresent())
                    .map(lc -> new GraphSearch.NextNode<>(lc, 1))
                    .toList();
        }

        private Direction direction(LocalCoordinate key, int maxY) {
            if (key.x() == 0) return Direction.LEFT;
            if (key.y() == 0) return Direction.UP;
            if (key.y() == maxY) return Direction.DOWN;
            return Direction.RIGHT;
        }

        private static boolean onEdge(Room room, LocalCoordinate point) {
            return point.x() == 0 || point.y() == 0 || point.x() == room.mundaneMode()[0].length - 1 || point.y() == room.mundaneMode().length - 1;
        }

        private Optional<Character> get(char[][] map, LocalCoordinate localCoordinate) {
            if (localCoordinate.x() >= 0 && localCoordinate.y() >= 0 && localCoordinate.x() < map[0].length && localCoordinate.y() < map.length) {
                return Optional.of(map[localCoordinate.y()][localCoordinate.x()]);
            }
            return Optional.empty();
        }
    }

    public record Room(String type, char[][] recursiveMode, char[][] mundaneMode) {
    }

    private enum Direction {
        LEFT, RIGHT, UP, DOWN;

        public Direction opposite() {
            return switch (this) {
                case RIGHT -> LEFT;
                case LEFT -> RIGHT;
                case UP -> DOWN;
                case DOWN -> UP;
            };
        }
    }

    public record LocalCoordinate(int x, int y) {

        LocalCoordinate direction(Direction direction) {
            return switch (direction) {
                case UP -> up();
                case DOWN -> down();
                case LEFT -> left();
                case RIGHT -> right();
            };
        }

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

    private record Node(boolean entry, Direction direction, LocalCoordinate localCoordinate) {
        boolean isExit(int maxCoordinate) {
            return !entry && switch (direction) {
                case LEFT -> localCoordinate.x() == 0;
                case RIGHT -> localCoordinate.x() == maxCoordinate;
                case UP -> localCoordinate.y() == 0;
                case DOWN -> localCoordinate.y() == maxCoordinate;
            };
        }
    }

    private record RecursiveId(int level, String roomType) {

    }

    private record Passes(Map<Direction, Map<Direction, Long>> passes) {

        public Map<Direction, Long> get(Direction direction) {
            return passes.get(direction);
        }
    }

}
