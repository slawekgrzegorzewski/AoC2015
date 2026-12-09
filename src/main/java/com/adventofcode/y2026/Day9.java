package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day9 {
    private final char[][] map;
    private static final int UP = 8;
    private static final int DOWN = 4;
    private static final int LEFT = 2;
    private static final int RIGHT = 1;
    private static final Map<Character, Integer> tilesPossibleDirection = Map.of(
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
    private static final Map<Character, Integer> nonEmptyTilesPossibleDirection = Map.of(
            '|', UP + DOWN,
            '-', LEFT + RIGHT,
            'F', DOWN + RIGHT,
            '7', DOWN + LEFT,
            'L', UP + RIGHT,
            'J', UP + LEFT
    );
    private static final Map<Integer, Character> possibleDirectionsToNonEmptyTiles = nonEmptyTilesPossibleDirection
            .entrySet()
            .stream()
            .collect(Collectors.toMap(
                    Map.Entry::getValue,
                    Map.Entry::getKey
            ));
    private static final Map<Character, Integer> printCosts = Map.of(
            '|', 2,
            '-', 3,
            'F', 5,
            '7', 7,
            'L', 11,
            'J', 13
    );
    private static final Map<Integer, Character> directionsConnectors = Map.of(
            UP + DOWN, '|',
            LEFT + RIGHT, '-',
            DOWN + RIGHT, 'F',
            DOWN + LEFT, '7',
            UP + RIGHT, 'L',
            UP + LEFT, 'J'
    );

    public Day9() throws IOException {
        this.map = Input.day9();
    }

    long part1() {
        fixTillFixed(map);
        return calculatePrintCost(map, printCosts);
    }

    private void fixTillFixed(char[][] map) {
        int fixes;
        do {
            fixes = fix(map);
        } while (fixes > 0);
    }

    long part2() throws IOException {
        char[][] map = Input.day9();
        fixTillFixed(map);
        print(map);
        for (int i = 0; i < map.length; i++) {
            char[] line = map[i];
            for (int j = 0; j < line.length; j++) {
                if (line[j] == '.') {
                    fixDottedAreaStartingAt(i, j, map);
                }
            }
        }
//        map = checkVariants(map);
        System.out.println("AAAAA");
        print(map);
        walkMap(new Coordinate(0, 0), RIGHT, map);
        System.out.println("BBBBB");
        print(map);
        return calculatePrintCost(map, printCosts);
        //8 852 302 052 too high
        //7 959 162 668 too low
    }

    long part2a() throws IOException {
        char[][] map = Input.day9();
        fixTillFixed(map);
        print(map);
        for (int i = 0; i < map.length; i++) {
            char[] line = map[i];
            for (int j = 0; j < line.length; j++) {
                if (line[j] == '.') {
                    fixDottedAreaStartingAt(i, j, map);
                }
            }
        }
//        map = checkVariants(map);
        System.out.println("AAAAA");
        print(map);
        walkMap(new Coordinate(0, 0), RIGHT, map);
        System.out.println("BBBBB");
        print(map);
        return calculatePrintCost(map, printCosts);
        //8 852 302 052 too high
        //7 959 162 668 too low
    }

    private void walkMap(Coordinate coordinate, int cameFrom, char[][] map) {
        while (true) {
            Integer possibleDirections = nonEmptyTilesPossibleDirection.get(map[coordinate.y()][coordinate.x()]);
            if (possibleDirections == null)
                return;
            map[coordinate.y()][coordinate.x()] = 'v';
            cameFrom = possibleDirections & ~cameFrom;
            coordinate = switch (cameFrom) {
                case UP -> new Coordinate(coordinate.x(), coordinate.y() - 1);
                case DOWN -> new Coordinate(coordinate.x(), coordinate.y() + 1);
                case LEFT -> new Coordinate(coordinate.x() - 1, coordinate.y());
                case RIGHT -> new Coordinate(coordinate.x() + 1, coordinate.y());
                default -> throw new IllegalStateException();
            };
            cameFrom = switch (cameFrom) {
                case UP -> DOWN;
                case DOWN -> UP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
                default -> throw new IllegalStateException();
            };
        }
    }

    private Coordinate followPath(Coordinate coordinate, int cameFrom, char[][] map, char[][] smallerMap, int xAlignement, int yAlignement) {
        Coordinate startPoint = coordinate;
        System.out.println("Setting start point " + startPoint);
        while (true) {
            System.out.println("coordinate = " + coordinate);
            char c;
            c = map[coordinate.y() - yAlignement][coordinate.x() - xAlignement];
            if (c == '.' && !(coordinate.x() < 0 || coordinate.x() >= smallerMap[0].length || coordinate.y() < 0 || coordinate.y() >= smallerMap.length)) {
                char c1 = smallerMap[coordinate.y()][coordinate.x()];
                if (c1 != 'x')
                    c = c1;
            }
            System.out.println("c = " + c);
            if (c == '.')
                return coordinate;
            Integer possibleDirections = nonEmptyTilesPossibleDirection.get(c);
            if (possibleDirections == null)
                throw new IllegalStateException();
            cameFrom = possibleDirections & ~cameFrom;
            coordinate = switch (cameFrom) {
                case UP -> new Coordinate(coordinate.x(), coordinate.y() - 1);
                case DOWN -> new Coordinate(coordinate.x(), coordinate.y() + 1);
                case LEFT -> new Coordinate(coordinate.x() - 1, coordinate.y());
                case RIGHT -> new Coordinate(coordinate.x() + 1, coordinate.y());
                default -> throw new IllegalStateException();
            };
            cameFrom = switch (cameFrom) {
                case UP -> DOWN;
                case DOWN -> UP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
                default -> throw new IllegalStateException();
            };
            if (coordinate.equals(startPoint))
                return coordinate;
        }
    }

    private void fixDottedAreaStartingAt(int y, int x, char[][] map) {
        Set<Coordinate> dots = new HashSet<>();
        Set<Coordinate> toDiscover = new HashSet<>();
        Coordinate dot = new Coordinate(x, y);
        dots.add(dot);
        toDiscover.add(dot);
        while (!toDiscover.isEmpty()) {
            dot = toDiscover.iterator().next();
            toDiscover.remove(dot);
            Stream.of(
                            dot.y() > 0 ? new Coordinate(dot.x(), dot.y() - 1) : null,
                            dot.y() < map.length - 1 ? new Coordinate(dot.x(), dot.y() + 1) : null,
                            dot.x() > 0 ? new Coordinate(dot.x() - 1, dot.y()) : null,
                            dot.x() < map[dot.y()].length - 1 ? new Coordinate(dot.x() + 1, dot.y()) : null
                    )
                    .filter(Objects::nonNull)
                    .filter(c -> map[c.y()][c.x()] == '.')
                    .forEach(c -> {
                        if (dots.add(c)) {
                            toDiscover.add(c);
                        }
                    });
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
                    newMap[y1][x1] = map[originalY][originalX] == '.' ? 'x' : map[originalY][originalX];
                }
            }
        }
        char[][] originalNewMap = copy(newMap);
//        Set<Coordinate> upExits = new HashSet<>();
//        Set<Coordinate> downExits = new HashSet<>();
//        Set<Coordinate> leftExits = new HashSet<>();
//        Set<Coordinate> rightExits = new HashSet<>();
//        for (int y1 = 0; y1 < newMap.length; y1++) {
//            char[] line = newMap[y1];
//            for (int x1 = 0; x1 < line.length; x1++) {
//                if (line[x1] == '.') continue;
//                boolean accessibleForDotFromBelow = y1 < newMap.length - 1
//                        && newMap[y1 + 1][x1] == '.'
//                        && isPossibleToConnectFrom(tilesPossibleDirection.getOrDefault(newMap[y1][x1], 0), DOWN);
//                boolean accessibleForDotFromAbove = y1 > 0
//                        && newMap[y1 - 1][x1] == '.'
//                        && isPossibleToConnectFrom(tilesPossibleDirection.getOrDefault(newMap[y1][x1], 0), UP);
//                boolean accessibleForDotFromRight = x1 < newMap[0].length - 1
//                        && newMap[y1][x1 + 1] == '.'
//                        && isPossibleToConnectFrom(tilesPossibleDirection.getOrDefault(newMap[y1][x1], 0), RIGHT);
//                boolean accessibleForDotFromLeft = x1 > 0
//                        && newMap[y1][x1 - 1] == '.'
//                        && isPossibleToConnectFrom(tilesPossibleDirection.getOrDefault(newMap[y1][x1], 0), LEFT);
//                if (!accessibleForDotFromAbove && !accessibleForDotFromBelow && !accessibleForDotFromLeft && !accessibleForDotFromRight) {
//                    newMap[y1][x1] = 'x';
//                }
//                if (accessibleForDotFromBelow) upExits.add(new Coordinate(x1, y1));
//                if (accessibleForDotFromAbove) downExits.add(new Coordinate(x1, y1));
//                if (accessibleForDotFromRight) leftExits.add(new Coordinate(x1, y1));
//                if (accessibleForDotFromLeft) rightExits.add(new Coordinate(x1, y1));
//            }
//        }
        char[][] copy = copy(newMap);
        newMap = checkVariants(copy, map, xAlignement, yAlignement);
        if (newMap == null) {
            print(map);
            throw new IllegalStateException();
        }
        for (int y1 = 0; y1 < newMap.length; y1++) {
            char[] line = newMap[y1];
            for (int x1 = 0; x1 < line.length; x1++) {
                if (originalNewMap[y1][x1] == '.')
                    map[y1 - yAlignement][x1 - xAlignement] = newMap[y1][x1];
            }
        }
    }

    private char[][] checkVariants(char[][] map, char[][] fullMap, int xAlignement, int yAlignement) {
        if (countDots(map) == 0) {
//            char[][] mapCopy2 = copy(map);
//            walkMap(new Coordinate(0, 0), RIGHT, mapCopy2);
//
//            for (int i = 0; i < mapCopy2.length; i++) {
//                char[] chars = mapCopy2[i];
//                for (int j = 0; j < chars.length; j++) {
//                    char aChar = chars[j];
//                    if (aChar != 'v' && aChar != '#') {
//                        System.out.println("Znaleziono błędny char " + aChar+ " na pozycji " + j + ","  + i);
//                        return null;
//                    }
//                }
//            }
            for (int y = 0; y < map.length; y++) {
                char[] line = map[y];
                for (int x = 0; x < line.length; x++) {
                    char c = line[x];
                    int possibleDirections = nonEmptyTilesPossibleDirection.getOrDefault(c, 0);
                    for (int d : new int[]{UP, DOWN, LEFT, RIGHT}) {
                        if ((possibleDirections & d) == d) {
                            Coordinate endsIn = followPath(new Coordinate(x, y), d, fullMap, map, xAlignement, yAlignement);
                            if (!(endsIn.x() < 0 || endsIn.x() >= map.length || endsIn.y() < 0 || endsIn.y() >= map[0].length)) {
                                //chyba że mapa zawiera same kropki
                                return null;
                            }
                        }
                    }
                }
            }
            return map;
        }
        Map<Coordinate, Set<Character>> possibleTilesForEachDot = getPossibleTilesForEachDot(map);
        if (possibleTilesForEachDot.values().stream().mapToInt(Set::size).sum() == 0) return null;
//        Map.Entry<Coordinate, Set<Character>> tilesToTry = possibleTilesForEachDot.entrySet().stream().filter(e -> e.getValue().size() == minTiles).findAny().orElseThrow();
        List<Map.Entry<Coordinate, Set<Character>>> list = possibleTilesForEachDot.entrySet().stream().sorted(Comparator.comparing(e -> e.getValue().size())).toList();
        for (Map.Entry<Coordinate, Set<Character>> c1 : list) {
            for (Character c : c1.getValue()) {
                char[][] mapCopy = copy(map);
                mapCopy[c1.getKey().y()][c1.getKey().x()] = c;
                fixTillFixed(mapCopy);
                char[][] chars = checkVariants(mapCopy, fullMap, xAlignement, yAlignement);
                if (chars != null) return chars;
            }
        }
        return null;
    }

    private int countDots(char[][] copy) {
        int dots = 0;
        for (char[] chars : copy) {
            for (char aChar : chars) {
                if (aChar == '.') dots++;
            }
        }
        return dots;
    }

    private Map<Coordinate, Set<Character>> getPossibleTilesForEachDot(char[][] newMap) {
        Map<Coordinate, Set<Character>> possibleTilesForEachDot = new HashMap<>();
        for (int y1 = 0; y1 < newMap.length; y1++) {
            char[] line = newMap[y1];
            for (int x1 = 0; x1 < line.length; x1++) {
                if (line[x1] != '.') continue;
                char tileUp = y1 > 0 ? filterCharByAccessibility(newMap[y1 - 1][x1], DOWN) : '#';
                char tileDown = y1 < newMap.length - 1 ? filterCharByAccessibility(newMap[y1 + 1][x1], UP) : '#';
                char tileLeft = x1 > 0 ? filterCharByAccessibility(newMap[y1][x1 - 1], RIGHT) : '#';
                char tileRight = x1 < newMap[0].length - 1 ? filterCharByAccessibility(newMap[y1][x1 + 1], LEFT) : '#';
                int fromDirections = 0;
                int toDirections = 0;
                int countDirectionRestrictions = ((tileUp != '.' && tileUp != '#') ? 1 : 0)
                        + ((tileDown != '.' && tileDown != '#') ? 1 : 0)
                        + ((tileLeft != '.' && tileLeft != '#') ? 1 : 0)
                        + ((tileRight != '.' && tileRight != '#') ? 1 : 0);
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
                        if (fromDirections == 0)
                            fromDirections = RIGHT;
                        else toDirections = RIGHT;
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
                                possibleTiles.add(possibleDirectionsToNonEmptyTiles.get(d + d1));
                            }
                        }
                    }
                }
                possibleTilesForEachDot.put(new Coordinate(x1, y1), possibleTiles);
            }
        }
        return possibleTilesForEachDot;
    }

    private static char[][] copy(char[][] newMap) {
        char[][] newMapCopy = new char[newMap.length][newMap[0].length];
        for (int i = 0; i < newMap.length; i++) {
            newMapCopy[i] = new char[newMap[i].length];
            for (int j = 0; j < newMap[i].length; j++) {
                newMapCopy[i][j] = newMap[i][j];
            }
        }
        return newMapCopy;
    }


    private char filterCharByAccessibility(char c, int direction) {
        return isPossibleToConnectFrom(tilesPossibleDirection.getOrDefault(c, 0), direction) ? c : '#';
    }

    public record Coordinate(int x, int y) {

    }

    private static void print(char[][] map) {
        for (char[] chars : map) {
            System.out.println(new String(chars));
        }
        System.out.println();
        System.out.println();
    }

    private static long calculatePrintCost(char[][] map, Map<Character, Integer> printCosts) {
        long cost = 0;
        for (int i = 0; i < map.length; i++) {
            char[] line = map[i];
            for (int j = 0; j < line.length; j++) {
                cost += (1 + i + 1000L * j) * printCosts.getOrDefault(line[j], 0);
            }
        }
        return cost;
    }

    private int fix(char[][] map) {
        int fixes = 0;
        for (int i = 0; i < map.length; i++) {
            char[] line = map[i];
            for (int j = 0; j < line.length; j++) {
                char c = map[i][j];
                if (c == '.') {
                    int possibleDirections = 0;
                    int possibleDirectionsFromNonEmptyCells = 0;
                    if (i > 0) {
                        char charOnUp = map[i - 1][j];
                        if (isPossibleToConnectFrom(tilesPossibleDirection.get(charOnUp), DOWN)) {
                            possibleDirections += UP;
                        }
                        if (isPossibleToConnectFrom(nonEmptyTilesPossibleDirection.getOrDefault(charOnUp, 0), DOWN)) {
                            possibleDirectionsFromNonEmptyCells += UP;
                        }
                    }
                    if (i < map.length - 1) {
                        char charOnDown = map[i + 1][j];
                        if (isPossibleToConnectFrom(tilesPossibleDirection.get(charOnDown), UP)) {
                            possibleDirections += DOWN;
                        }
                        if (isPossibleToConnectFrom(nonEmptyTilesPossibleDirection.getOrDefault(charOnDown, 0), UP)) {
                            possibleDirectionsFromNonEmptyCells += DOWN;
                        }
                    }
                    if (j > 0) {
                        char charOnLeft = map[i][j - 1];
                        if (isPossibleToConnectFrom(tilesPossibleDirection.get(charOnLeft), RIGHT)) {
                            possibleDirections += LEFT;
                        }
                        if (isPossibleToConnectFrom(nonEmptyTilesPossibleDirection.getOrDefault(charOnLeft, 0), RIGHT)) {
                            possibleDirectionsFromNonEmptyCells += LEFT;
                        }
                    }
                    if (j < map[i].length - 1) {
                        char charOnRight = map[i][j + 1];
                        if (isPossibleToConnectFrom(tilesPossibleDirection.get(charOnRight), LEFT)) {
                            possibleDirections += RIGHT;
                        }
                        if (isPossibleToConnectFrom(nonEmptyTilesPossibleDirection.getOrDefault(charOnRight, 0), LEFT)) {
                            possibleDirectionsFromNonEmptyCells += RIGHT;
                        }
                    }
                    Character connector = directionsConnectors.getOrDefault(possibleDirectionsFromNonEmptyCells, directionsConnectors.get(possibleDirections));
                    if (connector != null) {
                        map[i][j] = connector;
                        fixes++;
                    }
                }
            }
        }
        return fixes;
    }

    private boolean isPossibleToConnectFrom(int acceptedDirectons, int direction) {
        return (acceptedDirectons & direction) == direction;
    }
}
