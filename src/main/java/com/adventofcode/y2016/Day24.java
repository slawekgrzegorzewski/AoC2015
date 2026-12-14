package com.adventofcode.y2016;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.Utils.Permutations;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2016.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.IntStream;

public class Day24 {
    private final char[][] map;


    public Day24() throws IOException {
        this.map = Input.day24();
    }

    long part1() {
        return work(false);
    }

    long part2() {
        return work(true);
    }

    private int work(boolean returnToStart) {
        List<Coordinate> targets = new ArrayList<>();
        Coordinate start = null;
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                char cell = map[y][x];
                if (cell == '0') {
                    start = new Coordinate(x, y);
                } else if (cell >= '1' && cell <= '9') {
                    targets.add(new Coordinate(x, y));
                }
            }
        }

        Coordinate origin = Objects.requireNonNull(start);
        Map<Coordinate, Map<Coordinate, Integer>> distances = new HashMap<>();
        distances.put(origin, distancesFrom(origin));
        for (Coordinate target : targets) {
            distances.put(target, distancesFrom(target));
        }

        int[] indexes = IntStream.range(0, targets.size()).toArray();
        return Permutations.generate(indexes).stream()
                .mapToInt(order -> routeLength(order, targets, origin, returnToStart, distances))
                .filter(distance -> distance != Integer.MAX_VALUE)
                .min()
                .orElseThrow();
    }

    private Map<Coordinate, Integer> distancesFrom(Coordinate start) {
        return GraphSearch.bfs(start, point -> point.surroundings()
                .filter(neighbor -> neighbor.getValue(map).filter(cell -> cell != '#').isPresent())
                .toList());
    }

    private static int routeLength(int[] order, List<Coordinate> targets, Coordinate start, boolean returnToStart,
                                   Map<Coordinate, Map<Coordinate, Integer>> distances) {
        Coordinate current = start;
        int length = 0;
        for (int index : order) {
            Coordinate next = targets.get(index);
            Integer distance = distances.get(current).get(next);
            if (distance == null) {
                return Integer.MAX_VALUE;
            }
            length += distance;
            current = next;
        }
        return returnToStart ? length + distances.get(current).get(start) : length;
    }
}
