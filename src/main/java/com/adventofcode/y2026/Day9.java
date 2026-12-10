package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day9 {
    private static final int UP = 8;
    private static final int DOWN = 4;
    private static final int LEFT = 2;
    private static final int RIGHT = 1;
    private static final Set<Character> EMPTY_TILES = Set.of('x', '#', '.');
    private static final Map<Character, Integer> TILES_POSSIBLE_DIRECTION = Map.of(
            'x', 0,
            '#', 0,
            '.', UP + DOWN + LEFT + RIGHT,
            '|', UP + DOWN,
            '-', LEFT + RIGHT,
            'F', DOWN + RIGHT,
            '7', DOWN + LEFT,
            'L', UP + RIGHT,
            'J', UP + LEFT
    );
    private static final Map<Character, Integer> NON_EMPTY_TILES_POSSIBLE_DIRECTION = TILES_POSSIBLE_DIRECTION.entrySet()
            .stream()
            .filter(e -> !EMPTY_TILES.contains(e.getKey()))
            .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
            ));
    private static final Map<Integer, Character> POSSIBLE_DIRECTIONS_TO_NON_EMPTY_TILES = NON_EMPTY_TILES_POSSIBLE_DIRECTION
            .entrySet()
            .stream()
            .collect(Collectors.toMap(
                    Map.Entry::getValue,
                    Map.Entry::getKey
            ));

    long part1() throws IOException {
        char[][] map = Input.day9();
        fixTillFixed(map);
        return calculatePrintCost(map);
    }

    long part2() throws IOException {
        char[][] map = Input.day9();
        fixTillFixed(map);
        if (!solveRemainingSubregions(map, 0, 0)) {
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
                    char c = line[x];
                    if (c == '.') {
                        Set<Character> possibleTilesForCoordinate = getPossibleTilesForCoordinate(map, new Coordinate(x, y));
                        if (possibleTilesForCoordinate.size() == 1) {
                            line[x] = possibleTilesForCoordinate.iterator().next();
                            fixes++;
                        }
                    }
                }
            }
        } while (fixes > 0);
    }


    private boolean solveRemainingSubregions(char[][] map, int startX, int startY) {
        for (int y = startY; y < map.length; y++) {
            for (int x = (y == startY ? startX : 0); x < map[y].length; x++) {
                if (map[y][x] == '.') {
                    return trySubregionVariants(map, getSubregion(map, x, y), x, y);
                }
            }
        }
        return true;
    }

    private boolean trySubregionVariants(char[][] map, Subregion subregion, int startX, int startY) {
        Optional<Coordinate> dot = subregion.find('.');
        if (dot.isPresent()) {
            Coordinate coordinate = dot.get();
            for (char tile : getPossibleTilesForCoordinate(subregion.map(), coordinate)) {
                subregion.setValue(coordinate, tile);
                if (trySubregionVariants(map, subregion, startX, startY)) {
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
        if (solveRemainingSubregions(map, startX + 1, startY)) {
            return true;
        }
        for (Coordinate coordinate : subregion.initialDots()) {
            subregion.setFullMap(map, coordinate, '.');
        }
        return false;
    }

    private boolean validateSubregion(Subregion subregion, char[][] map) {
        for (Coordinate coordinate : subregion.initialDots()) {
            if (!NON_EMPTY_TILES_POSSIBLE_DIRECTION.containsKey(subregion.getValue(coordinate))) {
                return false;
            }
        }

        Set<Coordinate> visited = new HashSet<>();
        for (Coordinate coordinate : subregion.initialDots()) {
            if (visited.contains(coordinate)) continue;
            int tileDirections = NON_EMPTY_TILES_POSSIBLE_DIRECTION.get(subregion.getValue(coordinate));
            int firstSide = Integer.lowestOneBit(tileDirections);
            TracedPath path = followPath(coordinate, firstSide, map, subregion);
            if (path.closed()) {
                return coversBoard(path.coordinates(), map, subregion);
            }
            visited.addAll(path.coordinates());
            visited.addAll(followPath(coordinate, tileDirections ^ firstSide, map, subregion).coordinates());
        }
        return true;
    }

    private boolean coversBoard(Set<Coordinate> path, char[][] map, Subregion subregion) {
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                char tile = map[y][x];
                if ((tile == '.' || NON_EMPTY_TILES_POSSIBLE_DIRECTION.containsKey(tile))
                        && !path.contains(new Coordinate(x + subregion.xAlignment(), y + subregion.yAlignment()))) {
                    return false;
                }
            }
        }
        return true;
    }

    private record TracedPath(LinkedHashSet<Coordinate> coordinates, boolean closed) {
    }

    private TracedPath followPath(Coordinate coordinate, int cameFrom, char[][] map, Subregion subregion) {
        Coordinate startPoint = coordinate;
        LinkedHashSet<Coordinate> path = new LinkedHashSet<>();
        path.add(coordinate);
        while (true) {
            char c = subregion.getValueFallbackToMap(coordinate, map);
            if (c == '.')
                return new TracedPath(path, false);
            int possibleDirections = NON_EMPTY_TILES_POSSIBLE_DIRECTION.get(c);
            cameFrom = possibleDirections & ~cameFrom;
            coordinate = switch (cameFrom) {
                case UP -> new Coordinate(coordinate.x(), coordinate.y() - 1);
                case DOWN -> new Coordinate(coordinate.x(), coordinate.y() + 1);
                case LEFT -> new Coordinate(coordinate.x() - 1, coordinate.y());
                case RIGHT -> new Coordinate(coordinate.x() + 1, coordinate.y());
                default -> throw new IllegalStateException();
            };
            path.add(coordinate);
            cameFrom = switch (cameFrom) {
                case UP -> DOWN;
                case DOWN -> UP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
                default -> throw new IllegalStateException();
            };
            if (coordinate.equals(startPoint)) {
                int startDirections = NON_EMPTY_TILES_POSSIBLE_DIRECTION.get(subregion.getValue(startPoint));
                if (!isPossibleToConnectFrom(startDirections, cameFrom)) {
                    throw new IllegalStateException("Path returns through a closed side of the starting tile");
                }
                return new TracedPath(path, true);
            }
        }
    }

    private static Subregion getSubregion(char[][] map, int x, int y) {
        Set<Coordinate> dots = new HashSet<>();
        Set<Coordinate> toDiscover = new HashSet<>();
        Coordinate dot = new Coordinate(x, y);
        dots.add(dot);
        toDiscover.add(dot);
        while (!toDiscover.isEmpty()) {
            dot = toDiscover.iterator().next();
            toDiscover.remove(dot);
            dot.surroundings()
                    .filter(nextDot -> getTile(map, nextDot.x(), nextDot.y()).filter(c -> c == '.').isPresent())
                    .filter(dots::add)
                    .forEach(toDiscover::add);
        }
        IntSummaryStatistics xStats = dots.stream().mapToInt(Coordinate::x).summaryStatistics();
        IntSummaryStatistics yStats = dots.stream().mapToInt(Coordinate::y).summaryStatistics();
        boolean leftMargin = xStats.getMin() > 0;
        boolean topMargin = yStats.getMin() > 0;
        boolean rightMargin = xStats.getMax() < map[0].length - 1;
        boolean bottomMargin = yStats.getMax() < map.length - 1;
        int xAlignement = -xStats.getMin() + (leftMargin ? 1 : 0);
        int yAlignement = -yStats.getMin() + (topMargin ? 1 : 0);
        int toX = xStats.getMax() - xStats.getMin() + (leftMargin ? 1 : 0) + (rightMargin ? 1 : 0);
        int toY = yStats.getMax() - yStats.getMin() + (topMargin ? 1 : 0) + (bottomMargin ? 1 : 0);
        char[][] newMap = new char[toY + 1][toX + 1];
        for (int y1 = 0; y1 <= toY; y1++) {
            for (int x1 = 0; x1 <= toX; x1++) {
                int originalX = x1 - xAlignement;
                int originalY = y1 - yAlignement;
                if (dots.contains(new Coordinate(originalX, originalY))) {
                    newMap[y1][x1] = '.';
                } else {
                    newMap[y1][x1] = map[originalY][originalX];
                }
            }
        }
        return new Subregion(newMap, xAlignement, yAlignement, dots.stream().map(c -> new Coordinate(c.x() + xAlignement, c.y() + yAlignement)).collect(Collectors.toSet()));
    }

    private record Subregion(char[][] map, int xAlignment, int yAlignment, Set<Coordinate> initialDots) {
        public void setValue(Coordinate coordinate, char tile) {
            map[coordinate.y()][coordinate.x()] = tile;
        }

        public char getValue(Coordinate coordinate) {
            return map[coordinate.y()][coordinate.x()];
        }

        public Optional<Coordinate> find(char value) {
            return initialDots().stream()
                    .filter(coordinate -> getValue(coordinate) == value)
                    .findFirst();
        }

        public char getValueFallbackToMap(Coordinate coordinate, char[][] fullMap) {
            return initialDots().contains(coordinate)
                    ? getValue(coordinate)
                    : fullMap[coordinate.y() - yAlignment()][coordinate.x() - xAlignment()];
        }

        public void copyToFullMap(char[][] fullMap, Coordinate coordinate) {
            fullMap[coordinate.y() - yAlignment()][coordinate.x() - xAlignment()] = getValue(coordinate);
        }

        public void setFullMap(char[][] fullMap, Coordinate coordinate, char value) {
            fullMap[coordinate.y() - yAlignment()][coordinate.x() - xAlignment()] = value;
        }
    }

    private Set<Character> getPossibleTilesForCoordinate(char[][] map, Coordinate coordinate) {
        int x = coordinate.x();
        int y = coordinate.y();
        char tileUp = getTileIfCanMoveToIt(map, x, y - 1, DOWN);
        char tileDown = getTileIfCanMoveToIt(map, x, y + 1, UP);
        char tileLeft = getTileIfCanMoveToIt(map, x - 1, y, RIGHT);
        char tileRight = getTileIfCanMoveToIt(map, x + 1, y, LEFT);
        int fromDirections = 0;
        int toDirections = 0;
        int countDirectionRestrictions = Stream.of(tileLeft, tileRight, tileUp, tileDown).mapToInt(tile -> EMPTY_TILES.contains(tile) ? 0 : 1).sum();
        if (countDirectionRestrictions == 2) {
            if (tileUp != '.' && tileUp != '#') {
                fromDirections = UP;
            }
            if (tileDown != '.' && tileDown != '#') {
                if (fromDirections == 0)
                    fromDirections = DOWN;
                else toDirections = DOWN;
            }
            if (tileLeft != '.' && tileLeft != '#') {
                if (fromDirections == 0)
                    fromDirections = LEFT;
                else toDirections = LEFT;
            }
            if (tileRight != '.' && tileRight != '#') {
                toDirections = RIGHT;
            }
        } else if (countDirectionRestrictions < 2) {
            if (tileUp != '#') toDirections += UP;
            if (tileDown != '#') toDirections += DOWN;
            if (tileLeft != '#') toDirections += LEFT;
            if (tileRight != '#') toDirections += RIGHT;
            if (tileUp != '.' && tileUp != '#') {
                toDirections &= ~UP;
                fromDirections = UP;
            } else if (tileDown != '.' && tileDown != '#') {
                toDirections &= ~DOWN;
                fromDirections = DOWN;
            } else if (tileLeft != '.' && tileLeft != '#') {
                toDirections &= ~LEFT;
                fromDirections = LEFT;
            } else if (tileRight != '.' && tileRight != '#') {
                toDirections &= ~RIGHT;
                fromDirections = RIGHT;
            } else {
                fromDirections = toDirections;
            }
        }
        Set<Character> possibleTiles = new HashSet<>();
        for (int d : new int[]{UP, DOWN, LEFT, RIGHT}) {
            if ((fromDirections & d) != 0) {
                for (int d1 : new int[]{UP, DOWN, LEFT, RIGHT}) {
                    if (d == d1) continue;
                    if ((toDirections & d1) != 0) {
                        possibleTiles.add(POSSIBLE_DIRECTIONS_TO_NON_EMPTY_TILES.get(d + d1));
                    }
                }
            }
        }
        return possibleTiles;
    }

    private static char getTileIfCanMoveToIt(char[][] map, int x, int y, int direction) {
        return getTile(map, x, y)
                .filter(tile -> isPossibleToConnectFrom(TILES_POSSIBLE_DIRECTION.getOrDefault(tile, 0), direction))
                .orElse('#');
    }

    private static Optional<Character> getTile(char[][] map, int x, int y) {
        if (x < 0 || x > map[0].length - 1 || y < 0 || y > map.length - 1) {
            return Optional.empty();
        }
        return Optional.of(map[y][x]);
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

        public Stream<Coordinate> surroundings() {
            return Stream.of(up(), down(), left(), right());
        }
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

    private static boolean isPossibleToConnectFrom(int acceptedDirectons, int direction) {
        return (acceptedDirectons & direction) == direction;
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
