package com.adventofcode.y2019;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2019.input.Input;
import com.adventofcode.y2019.intcode.IntcodeComputer;
import com.adventofcode.y2019.intcode.commands.Memory;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

import static com.adventofcode.y2019.Day15.CellType.WALL;
import static java.util.function.Predicate.not;

public class Day15 {
    private static final List<Direction> MOVE_ORDER = List.of(Direction.UP, Direction.DOWN, Direction.RIGHT, Direction.LEFT);
    private final List<Long> program;
    private final Map<Coordinate, Integer> distances;

    public Day15() throws IOException {
        this.program = Input.day15();
        this.distances = findDistances();
    }

    long part1() {
        return distances.get(Coordinate.zero());
    }

    long part2() {
        return distances
                .values()
                .stream()
                .max(Integer::compare)
                .orElseThrow();
    }

    private @NonNull Map<Coordinate, Integer> findDistances() {
        Explorer explorer = new Explorer();
        executeProgram(new Memory<>(program, 0L), explorer::nextMove, explorer::currentCellType);
        Coordinate oxygenCell = explorer.map.entrySet().stream().filter(entry -> entry.getValue().type == CellType.OXYGEN_SYSTEM).findFirst().orElseThrow().getKey();
        return shortestDistances(explorer.map, oxygenCell);
    }

    public static class Explorer {
        private final Map<Coordinate, Cell> map = new HashMap<>();
        private Coordinate current = Coordinate.zero();

        public Explorer() {
            Cell startCell = new Cell();
            startCell.type = CellType.EMPTY;
            startCell.toDiscover = new ArrayList<>(MOVE_ORDER.stream().map(current::move).toList());
            map.put(current, startCell);
        }

        public long nextMove() {
            Cell cell = map.get(current);
            cell.toDiscover.removeIf(map::containsKey);
            Coordinate nextMove = cell.toDiscover.isEmpty() ? null : cell.toDiscover.removeFirst();
            if (nextMove == null) {
                if (cell.arrivedFrom != null) {
                    Direction oppositeDirection = cell.arrivedFrom.opposite();
                    current = current.move(oppositeDirection);
                    return movementCode(oppositeDirection);
                } else {
                    return 0;
                }
            } else {
                Direction direction = directionBetween(current, nextMove);
                Cell nextCell = new Cell();
                nextCell.arrivedFrom = direction;
                map.put(nextMove, nextCell);
                current = nextMove;
                return movementCode(direction);
            }
        }

        public void currentCellType(long output) {
            Cell cell = map.get(current);
            cell.type = switch ((int) output) {
                case 0 -> WALL;
                case 1 -> CellType.EMPTY;
                case 2 -> CellType.OXYGEN_SYSTEM;
                default -> throw new IllegalStateException("Unexpected value: " + output);
            };
            switch (cell.type) {
                case WALL:
                    cell.toDiscover = List.of();
                    current = current.move(cell.arrivedFrom.opposite());
                    break;
                case EMPTY:
                case OXYGEN_SYSTEM:
                    cell.toDiscover =
                            new ArrayList<>(
                                    MOVE_ORDER.stream().map(current::move)
                                            .filter(not(map::containsKey))
                                            .toList());
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + output);
            }
        }
    }

    private static Direction directionBetween(Coordinate from, Coordinate to) {
        return MOVE_ORDER.stream()
                .filter(direction -> from.move(direction).equals(to))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Unexpected move to " + to));
    }

    private static int movementCode(Direction direction) {
        return switch (direction) {
            case UP -> 1;
            case DOWN -> 2;
            case LEFT -> 3;
            case RIGHT -> 4;
        };
    }

    public enum CellType {
        WALL, EMPTY, OXYGEN_SYSTEM
    }

    public static class Cell {
        public Direction arrivedFrom;
        public CellType type;
        public List<Coordinate> toDiscover = new ArrayList<>();
    }

    private void executeProgram(Memory<Long> memory, LongSupplier input, LongConsumer output) {
        try {
            new IntcodeComputer(false).execute(memory, input, output);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static Map<Coordinate, Integer> shortestDistances(Map<Coordinate, Cell> map, Coordinate start) {
        if (!isWalkable(map.get(start))) {
            return Map.of(start, 0);
        }
        return GraphSearch.bfs(start, current -> MOVE_ORDER.stream()
                .map(current::move)
                .filter(neighbor -> isWalkable(map.get(neighbor)))
                .toList());
    }

    private static boolean isWalkable(Cell cell) {
        return cell != null && cell.type != null && cell.type != WALL;
    }
}
