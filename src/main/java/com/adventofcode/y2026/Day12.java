package com.adventofcode.y2026;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
        private final List<Coordinate> exitsList;

        private RecursiveExpander(Map<String, Room> roomDefinitions) {
            this.roomDefinitions = roomDefinitions;
            Room next = this.roomDefinitions.values().iterator().next();
            midpoint = next.mundaneMode().length / 2;
            exitsList = List.of(
                    new Coordinate(midpoint, 0),
                    new Coordinate(0, midpoint),
                    new Coordinate(midpoint, 2 * midpoint),
                    new Coordinate(2 * midpoint, midpoint));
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

        private Map<Direction, Long> getExitDistances(RecursiveId recursiveId, Coordinate localCoordinate) {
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

        private Map<Node, Long> getDistances(RecursiveId recursiveId, Coordinate localCoordinate) {
            Room room = roomDefinitions.get(recursiveId.roomType());
            return recursiveId.level() == 0
                    ? distancesFromMundaneMode(room, localCoordinate)
                    : distancesFromRecursiveMode(room, recursiveId.level(), localCoordinate);
        }

        private Map<Node, Long> distancesFromMundaneMode(Room room, Coordinate entry) {
            return GraphSearch.bfs(entry, lc -> getNextMundaneNodes(lc, room.mundaneMode()))
                    .entrySet()
                    .stream()
                    .filter(e -> onEdge(room, e.getKey()))
                    .filter(e -> !e.getKey().equals(entry))
                    .collect(Collectors.toMap(
                            e -> new Node(false, direction(e.getKey(), room.mundaneMode().length - 1), e.getKey()),
                            e -> e.getValue().longValue()
                    ));
        }

        private Map<Node, Long> distancesFromRecursiveMode(Room room, int level, Coordinate localCoordinate) {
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
            Coordinate nextLocalCoordinate = node.localCoordinate().move(node.direction);
            if (!nextLocalCoordinate.isInBounds(room.recursiveMode())) {
                return Optional.empty();
            }
            return Optional.of(new GraphSearch.NextNode<>(
                    new Node(true, node.direction().opposite(), nextLocalCoordinate), 1));
        }

        private List<Coordinate> getNextMundaneNodes(Coordinate localCoordinate, char[][] mundaneMap) {
            return localCoordinate.surroundings()
                    .filter(lc -> lc.getValue(mundaneMap).filter(c -> c == '.').isPresent())
                    .toList();
        }

        private Direction direction(Coordinate key, int maxY) {
            if (key.x() == 0) return Direction.LEFT;
            if (key.y() == 0) return Direction.UP;
            if (key.y() == maxY) return Direction.DOWN;
            return Direction.RIGHT;
        }

        private static boolean onEdge(Room room, Coordinate point) {
            return point.x() == 0 || point.y() == 0 || point.x() == room.mundaneMode()[0].length - 1 || point.y() == room.mundaneMode().length - 1;
        }
    }

    public record Room(String type, char[][] recursiveMode, char[][] mundaneMode) {
    }

    private record Node(boolean entry, Direction direction, Coordinate localCoordinate) {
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
