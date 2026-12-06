package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.function.IntSupplier;

public class Day6 {

    private final static List<Coordinate> TARGET_POINTS = List.of(
            new Coordinate(47, 30),
            new Coordinate(29, 59),
            new Coordinate(56, 35));

    private final Map<Integer, Set<Integer>> connections;
    private final int[][] map;

    public Day6() throws IOException {
        this.connections = Input.day6();
        this.map = map();
    }

    long part1() {
        return map[map.length / 2][map[0].length / 2];
    }

    String part2() {
        Coordinate center = new Coordinate(map[0].length / 2, map.length / 2);
        Coordinate point1 = find(map, 1);
        Coordinate point2 = find(map, 2);
        Coordinate point3 = find(map, 3);
        Coordinate point2026 = find(map, 2026);

        List<Function<Coordinate, Coordinate>> transforms = List.of(
                c -> c,
                c -> c.mirrorHorizontally(center),
                c -> c.rotateRight(center, 1),
                c -> c.rotateRight(center, 1).mirrorHorizontally(center),
                c -> c.rotateRight(center, 2),
                c -> c.rotateRight(center, 2).mirrorHorizontally(center),
                c -> c.rotateRight(center, 3),
                c -> c.rotateRight(center, 3).mirrorHorizontally(center)
        );

        List<Coordinate> points = List.of(point1, point2, point3);
        for (Function<Coordinate, Coordinate> transform : transforms) {
            List<Coordinate> pointsTransformed = points.stream().map(transform).toList();
            if (checkPoints(pointsTransformed)) {
                Coordinate point2026Transformed = transform.apply(point2026);
                return "%d,%d".formatted(
                        point2026Transformed.x() + (TARGET_POINTS.getFirst().x() - pointsTransformed.getFirst().x()),
                        point2026Transformed.y() + (TARGET_POINTS.getFirst().y() - pointsTransformed.getFirst().y()));
            }
        }
        throw new IllegalStateException();
    }

    private boolean checkPoints(List<Coordinate> points) {
        for (int i = 0; i < points.size() - 1; i++) {
            for (int j = i + 1; j < points.size(); j++) {
                if (!new Vector(points.get(i), points.get(j)).equals(new Vector(TARGET_POINTS.get(i), TARGET_POINTS.get(j))))
                    return false;
            }
        }
        return true;
    }

    private int[][] map() {
        Set<Integer> empty = new HashSet<>();
        Set<Integer> corners = new HashSet<>();
        Set<Integer> edges = new HashSet<>();
        Set<Integer> insides = new HashSet<>();
        connections.forEach((k, v) -> (switch (v.size()) {
            case 0 -> empty;
            case 2 -> corners;
            case 3 -> edges;
            case 4 -> insides;
            default -> throw new IllegalStateException("Unexpected value: " + v.size());
        }).add(k));
        int lightsCount = corners.size() + edges.size() + insides.size();
        int[] row = row(corners, edges, null);

        int width = row.length;
        int height = Math.divideExact(lightsCount, width);

        int[][] map = new int[height][width];
        map[0] = row;
        for (int i = 1; i < height - 1; i++) {
            map[i] = row(edges, insides, map[i - 1]);
        }
        map[map.length - 1] = row(corners, edges, map[map.length - 2]);
        return map;
    }

    private int[] row(Set<Integer> sidesSource, Set<Integer> elementsSource, int[] previousRow) {
        List<Integer> row = new ArrayList<>(previousRow == null ? 100 : previousRow.length);
        int element = previousRow == null
                ? sidesSource.iterator().next()
                : findAdjacentLight(previousRow[0], sidesSource, connections).orElseThrow();
        sidesSource.remove(element);
        row.add(element);
        IntSupplier elementSupplier = previousRow == null
                ? () -> findAdjacentLight(row.getLast(), elementsSource, connections).orElse(-1)
                : () -> findAdjacentLight(List.of(row.getLast(), previousRow[row.size()]), elementsSource, connections).orElse(-1);
        while ((element = elementSupplier.getAsInt()) != -1) {
            elementsSource.remove(element);
            row.add(element);
        }
        element = previousRow == null
                ? findAdjacentLight(row.getLast(), sidesSource, connections).orElseThrow()
                : findAdjacentLight(previousRow[previousRow.length - 1], sidesSource, connections).orElseThrow();
        sidesSource.remove(element);
        row.add(element);
        return row.stream().mapToInt(i -> i).toArray();
    }

    private OptionalInt findAdjacentLight(int toLight, Set<Integer> fromLights, Map<Integer, Set<Integer>> connections) {
        List<Integer> adjacentLights = findAdjacentLights(List.of(toLight), fromLights, connections);
        if (adjacentLights.isEmpty()) return OptionalInt.empty();
        else return OptionalInt.of(adjacentLights.getFirst());
    }

    private OptionalInt findAdjacentLight(List<Integer> toLights, Set<Integer> fromLights, Map<Integer, Set<Integer>> connections) {
        List<Integer> adjacentLights = findAdjacentLights(toLights, fromLights, connections);
        if (adjacentLights.size() == 1) return OptionalInt.of(adjacentLights.getFirst());
        if (adjacentLights.isEmpty()) return OptionalInt.empty();
        throw new IllegalStateException("Found multiple candidates");
    }

    private List<Integer> findAdjacentLights(List<Integer> toLights, Set<Integer> fromLights, Map<Integer, Set<Integer>> connections) {
        List<Integer> adjacentLights = new ArrayList<>();
        Set<Integer> candidates = connections.get(toLights.getFirst());
        candidates:
        for (int candidate : candidates) {
            if (!fromLights.contains(candidate)) {
                continue;
            }
            for (int i = 1; i < toLights.size(); i++) {
                if (!connections.get(toLights.get(i)).contains(candidate))
                    continue candidates;
            }
            adjacentLights.add(candidate);
        }
        return adjacentLights;
    }


    public Coordinate find(int[][] map, int id) {
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[i].length; j++) {
                if (map[i][j] == id) return new Coordinate(j, i);
            }
        }
        throw new IllegalStateException("Not found");
    }

    public record Coordinate(int x, int y) {
        public Coordinate add(Vector vector) {
            return new Coordinate(x + vector.x(), y + vector.y());
        }

        public Coordinate mirrorHorizontally(Coordinate center) {
            return new Coordinate(2 * center.x() - x, y);
        }

        public Coordinate rotateRight(Coordinate center, int rotations) {
            return center.add(new Vector(center, this).rotateRight90Degrees(rotations));
        }
    }

    public record Vector(int x, int y) {
        public Vector(Coordinate from, Coordinate to) {
            this(to.x() - from.x(), to.y() - from.y());
        }

        public Vector rotateRight90Degrees(int rotations) {
            return switch (rotations) {
                case 1 -> new Vector(y, -x);
                case 2 -> new Vector(-x, -y);
                case 3 -> new Vector(-y, x);
                default -> throw new IllegalStateException("Unexpected value: " + rotations);
            };
        }
    }
}
