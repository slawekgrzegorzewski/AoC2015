package com.adventofcode.y2018;

import com.adventofcode.utils.plane.Bounds2D;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2018.input.Input;

import java.io.IOException;
import java.util.*;

public class Day6 {
    private final List<Coordinate> coordinates;
    private final Bounds2D bounds;


    public Day6() throws IOException {
        this.coordinates = Input.day6();
        this.bounds = Bounds2D.enclosing(coordinates);
    }

    long part1() {
        Map<Coordinate, List<Coordinate>> coordinatesWithBelongings = new HashMap<>();
        for (int x = bounds.minX(); x < bounds.maxX(); x++) {
            for (int y = bounds.minY(); y < bounds.maxY(); y++) {
                Coordinate coordinate = new Coordinate(x, y);
                if (coordinates.contains(coordinate)) continue;
                findClosestCoordinate(coordinate, coordinates)
                        .ifPresent(c -> coordinatesWithBelongings.computeIfAbsent(c, _ -> new ArrayList<>()).add(coordinate));
            }
        }
        long depth = coordinatesWithBelongings.entrySet()
                .stream()
                .mapToLong(e -> e.getValue().stream().mapToLong(c -> c.manhattanDistance(e.getKey())).max().orElseThrow())
                .max()
                .orElseThrow() + 1;
        Bounds2D outer = bounds.expand(depth);
        for (int x = outer.minX(); x <= outer.maxX(); x++) {
            Coordinate coordinate = new Coordinate(x, outer.minY());
            findClosestCoordinate(coordinate, coordinates)
                    .ifPresent(coordinatesWithBelongings::remove);
            coordinate = new Coordinate(x, outer.maxY());
            findClosestCoordinate(coordinate, coordinates)
                    .ifPresent(coordinatesWithBelongings::remove);
        }
        for (int y = outer.minY(); y <= outer.maxY(); y++) {
            Coordinate coordinate = new Coordinate(outer.minX(), y);
            findClosestCoordinate(coordinate, coordinates)
                    .ifPresent(coordinatesWithBelongings::remove);
            coordinate = new Coordinate(outer.maxX(), y);
            findClosestCoordinate(coordinate, coordinates)
                    .ifPresent(coordinatesWithBelongings::remove);
        }
        return coordinatesWithBelongings.entrySet().stream()
                .max(Comparator.comparing(entry -> entry.getValue().size()))
                .orElseThrow()
                .getValue()
                .size() + 1;
    }

    private Optional<Coordinate> findClosestCoordinate(Coordinate coordinate, List<Coordinate> coordinates) {
        long minDistance = Long.MAX_VALUE;
        int minDistanceOccurences = 0;
        Coordinate minDistanceCoordinate = null;
        for (Coordinate c : coordinates) {
            long distance = c.manhattanDistance(coordinate);
            if (distance < minDistance) {
                minDistance = distance;
                minDistanceOccurences = 1;
                minDistanceCoordinate = c;
            } else if (distance == minDistance) {
                minDistanceOccurences++;
            }
        }

        if (minDistanceOccurences == 1) {
            assert minDistanceCoordinate != null;
            return Optional.of(minDistanceCoordinate);
        } else {
            return Optional.empty();
        }
    }

    private long sumOfAllDistances(Coordinate coordinate, List<Coordinate> coordinates) {
        long sum = 0;
        for (Coordinate c : coordinates) {
            sum += c.manhattanDistance(coordinate);
        }
        return sum;
    }

    long part2() {
        int requiredDistances = 10_000;
        Bounds2D searchArea = bounds.expand(requiredDistances / coordinates.size());
        Map<Coordinate, Long> sumOfAllDistances = new HashMap<>();
        for (int i = searchArea.minX(); i < searchArea.maxX(); i++) {
            for (int j = searchArea.minY(); j < searchArea.maxY(); j++) {
                Coordinate coordinate = new Coordinate(i, j);
                sumOfAllDistances.put(coordinate, sumOfAllDistances(coordinate, coordinates));
            }
        }
        return sumOfAllDistances.values().stream().filter(d -> d < requiredDistances).count();
    }
}
