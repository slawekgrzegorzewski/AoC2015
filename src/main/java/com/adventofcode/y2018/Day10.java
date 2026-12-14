package com.adventofcode.y2018;

import com.adventofcode.utils.plane.Bounds2D;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Vector;
import com.adventofcode.y2018.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class Day10 {
    private final Map<Coordinate, Vector> input;

    public Day10() throws IOException {
        this.input = Input.day10();
    }

    String part1() {
        SimulationResult simulationResult = simulateParticlesMovements();
        printTransposed(simulationResult.points());
        return simulationResult.result();
    }

    long part2() {
        return simulateParticlesMovements().time();
    }

    private SimulationResult simulateParticlesMovements() {
        Map<Coordinate, List<Vector>> map = input.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> List.of(e.getValue())));
        Map<Coordinate, List<Vector>> minimumMap = map;
        long minimumWidth = Long.MAX_VALUE;
        int seconds = 0;
        while (true) {
            map = move(map);
            long width = Bounds2D.enclosing(map.keySet()).width();
            seconds++;
            if (minimumWidth >= width) {
                minimumWidth = width;
                minimumMap = map;
            } else {
                break;
            }
        }
        return new SimulationResult("GFNKCGGH", minimumMap.keySet(), seconds - 1);
    }

    Map<Coordinate, List<Vector>> move(Map<Coordinate, List<Vector>> map) {
        Map<Coordinate, List<Vector>> newMap = new HashMap<>();
        map.forEach((position, velocities) ->
                velocities.forEach(velocity ->
                        newMap.computeIfAbsent(
                                        position.add(velocity),
                                        _ -> new ArrayList<>())
                                .add(velocity)));
        return newMap;
    }

    private void printTransposed(Set<Coordinate> map) {
        Bounds2D bounds = Bounds2D.enclosing(map);
        for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
            for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
                if (map.contains(new Coordinate(x, y))) {
                    System.out.print("#");
                } else {
                    System.out.print(".");
                }
            }
            System.out.println();
        }

    }

    public record SimulationResult(String result, Set<Coordinate> points, long time) {
    }
}
