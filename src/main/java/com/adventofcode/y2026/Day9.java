package com.adventofcode.y2026;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.Bounds2D;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.utils.plane.DirectionMask;
import com.adventofcode.utils.plane.Vector;
import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static com.adventofcode.utils.plane.Direction.*;
import static com.adventofcode.utils.plane.DirectionMask.sumOf;

public class Day9 {
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Map<Character, DirectionMask> PIPE_CONNECTIONS = Map.of(
            '|', sumOf(UP, DOWN),
            '-', sumOf(LEFT, RIGHT),
            'F', sumOf(DOWN, RIGHT),
            '7', sumOf(DOWN, LEFT),
            'L', sumOf(UP, RIGHT),
            'J', sumOf(UP, LEFT)
    );

    long part1() throws IOException {
        char[][] map = Input.day9();
        fixTillFixed(map);
        return calculatePrintCost(map);
    }

    long part2() throws IOException {
        char[][] map = Input.day9();
        fixTillFixed(map);
        if (!solveRemainingSubregions(map, Coordinate.zero())) {
            throw new IllegalStateException("No solution for the board");
        }
        return calculatePrintCost(map);
    }

    private void fixTillFixed(char[][] map) {
        int fixes;
        do {
            fixes = 0;
            for (int y = 0; y < map.length; y++) {
                char[] line = map[y];
                for (int x = 0; x < line.length; x++) {
                    Coordinate coordinate = new Coordinate(x, y);
                    if (coordinate.getValue(map).map(c -> c == '.').orElseThrow()) {
                        Set<Character> possibleTilesForCoordinate = getPossibleTilesForCoordinate(map, coordinate);
                        if (possibleTilesForCoordinate.size() == 1) {
                            line[x] = possibleTilesForCoordinate.iterator().next();
                            fixes++;
                        }
                    }
                }
            }
        } while (fixes > 0);
    }


    private boolean solveRemainingSubregions(char[][] map, Coordinate start) {
        for (int y = start.y(); y < map.length; y++) {
            for (int x = (y == start.y() ? start.x() : 0); x < map[y].length; x++) {
                Coordinate coordinate = new Coordinate(x, y);
                if (coordinate.getValue(map).map(c -> c == '.').orElseThrow()) {
                    return trySubregionVariants(map, getSubregion(map, coordinate), coordinate);
                }
            }
        }
        return true;
    }

    private boolean trySubregionVariants(char[][] map, Subregion subregion, Coordinate start) {
        Optional<Coordinate> dot = subregion.find('.');
        if (dot.isPresent()) {
            Coordinate coordinate = dot.get();
            for (char tile : getPossibleTilesForCoordinate(subregion.map(), coordinate)) {
                subregion.setValue(coordinate, tile);
                if (trySubregionVariants(map, subregion, start)) {
                    return true;
                }
                subregion.setValue(coordinate, '.');
            }
            return false;
        }
        if (!validateSubregion(subregion, map)) {
            return false;
        }
        subregion.initialDots().forEach(coordinate -> subregion.copyToFullMap(map, coordinate));
        if (solveRemainingSubregions(map, start.right())) {
            return true;
        }
        for (Coordinate coordinate : subregion.initialDots()) {
            subregion.setFullMap(map, coordinate, '.');
        }
        return false;
    }

    private boolean validateSubregion(Subregion subregion, char[][] map) {
        for (Coordinate coordinate : subregion.initialDots()) {
            if (!PIPE_CONNECTIONS.containsKey(subregion.getValue(coordinate))) {
                return false;
            }
        }

        Set<Coordinate> visited = new HashSet<>();
        for (Coordinate coordinate : subregion.initialDots()) {
            if (visited.contains(coordinate)) continue;
            DirectionMask tileDirections = PIPE_CONNECTIONS.get(subregion.getValue(coordinate));
            Direction firstSide = tileDirections.first();
            Direction otherSide = tileDirections.secondDirectionOtherThan(firstSide);
            TracedPath path = followPath(coordinate, firstSide, map, subregion);
            if (path.closed()) {
                return coversBoard(path.coordinates(), map, subregion);
            }
            visited.addAll(path.coordinates());
            visited.addAll(followPath(coordinate, otherSide, map, subregion).coordinates());
        }
        return true;
    }

    private boolean coversBoard(Set<Coordinate> path, char[][] map, Subregion subregion) {
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                char tile = map[y][x];
                if ((tile == '.' || PIPE_CONNECTIONS.containsKey(tile))
                        && !path.contains(new Coordinate(x, y).add(subregion.alignment()))) {
                    return false;
                }
            }
        }
        return true;
    }

    private record TracedPath(LinkedHashSet<Coordinate> coordinates, boolean closed) {
    }

    private TracedPath followPath(Coordinate coordinate, Direction cameFrom, char[][] map, Subregion subregion) {
        Coordinate startPoint = coordinate;
        LinkedHashSet<Coordinate> path = new LinkedHashSet<>();
        path.add(coordinate);
        while (true) {
            char c = subregion.getValueFallbackToMap(coordinate, map);
            if (c == '.')
                return new TracedPath(path, false);
            DirectionMask possibleDirections = PIPE_CONNECTIONS.get(c);
            Direction exit = possibleDirections.secondDirectionOtherThan(cameFrom);
            coordinate = coordinate.move(exit);
            path.add(coordinate);
            cameFrom = exit.opposite();
            if (coordinate.equals(startPoint)) {
                DirectionMask startDirections = PIPE_CONNECTIONS.get(subregion.getValue(startPoint));
                if (!startDirections.contains(cameFrom)) {
                    throw new IllegalStateException("Path returns through a closed side of the starting tile");
                }
                return new TracedPath(path, true);
            }
        }
    }

    private static Subregion getSubregion(char[][] map, Coordinate dot) {
        Set<Coordinate> dots = GraphSearch.dfs(dot, coordinate -> coordinate.surroundings()
                        .filter(neighbor -> neighbor.getValue(map).filter(c -> c == '.').isPresent())
                        .map(neighbor -> new GraphSearch.NextNode<>(neighbor, 1))
                        .toList())
                .keySet();
        Bounds2D padded = Bounds2D.enclosing(dots).expand(1);
        Bounds2D area = new Bounds2D(
                Math.max(0, padded.minX()),
                Math.max(0, padded.minY()),
                Math.min(map[0].length - 1, padded.maxX()),
                Math.min(map.length - 1, padded.maxY()));
        int width = Math.toIntExact(area.width());
        char[][] newMap = new char[Math.toIntExact(area.height())][width];
        for (int y = 0; y < newMap.length; y++) {
            System.arraycopy(map[y + area.minY()], area.minX(), newMap[y], 0, width);
        }
        Vector alignment = new Vector(-area.minX(), -area.minY());
        return new Subregion(newMap, alignment, dots.stream().map(c -> c.add(alignment)).collect(Collectors.toSet()));
    }

    private record Subregion(char[][] map, Vector alignment, Set<Coordinate> initialDots) {
        public void setValue(Coordinate coordinate, char tile) {
            coordinate.setValue(map, tile);
        }

        public char getValue(Coordinate coordinate) {
            return coordinate.getValue(map).orElseThrow();
        }

        public Optional<Coordinate> find(char value) {
            return initialDots().stream()
                    .filter(coordinate -> getValue(coordinate) == value)
                    .findFirst();
        }

        public char getValueFallbackToMap(Coordinate coordinate, char[][] fullMap) {
            return initialDots().contains(coordinate)
                    ? getValue(coordinate)
                    : coordinate.add(alignment.negate()).getValue(fullMap).orElseThrow();
        }

        public void copyToFullMap(char[][] fullMap, Coordinate coordinate) {
            coordinate.add(alignment.negate()).setValue(fullMap, getValue(coordinate));
        }

        public void setFullMap(char[][] fullMap, Coordinate coordinate, char value) {
            coordinate.add(alignment.negate()).setValue(fullMap, value);
        }
    }

    private Set<Character> getPossibleTilesForCoordinate(char[][] map, Coordinate coordinate) {
        DirectionMask available = DirectionMask.empty();
        DirectionMask required = DirectionMask.empty();
        for (Direction side : DIRECTIONS) {
            char neighbor = coordinate.move(side).getValue(map).orElse('#');
            if (neighbor == '.') {
                available = available.with(side);
            } else if (PIPE_CONNECTIONS.getOrDefault(neighbor, DirectionMask.empty()).contains(side.opposite())) {
                available = available.with(side);
                required = required.with(side);
            }
        }

        Set<Character> possibleTiles = new HashSet<>();
        for (var pipe : PIPE_CONNECTIONS.entrySet()) {
            DirectionMask connections = pipe.getValue();
            if (available.contains(connections) && connections.contains(required)) {
                possibleTiles.add(pipe.getKey());
            }
        }
        return possibleTiles;
    }

    private static long calculatePrintCost(char[][] map) {
        long cost = 0;
        for (int i = 0; i < map.length; i++) {
            char[] line = map[i];
            for (int j = 0; j < line.length; j++) {
                cost += (1 + i + 1000L * j) * printCost(line[j]);
            }
        }
        return cost;
    }

    private static int printCost(char tile) {
        return switch (tile) {
            case '|' -> 2;
            case '-' -> 3;
            case 'F' -> 5;
            case '7' -> 7;
            case 'L' -> 11;
            case 'J' -> 13;
            default -> 0;
        };
    }
}
