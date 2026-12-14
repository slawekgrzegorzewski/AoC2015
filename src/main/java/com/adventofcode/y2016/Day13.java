package com.adventofcode.y2016;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2016.input.Input;

import java.io.IOException;
import java.util.List;

public class Day13 {
    private static final Coordinate START = new Coordinate(1, 1);
    private static final Coordinate TARGET = new Coordinate(31, 39);
    private static final int EXPECTED_COST = 50;
    private final int favouriteNumber;

    public Day13() throws IOException {
        this.favouriteNumber = Input.day13();
    }

    long part1() {
        return GraphSearch.bfs(START, TARGET::equals, this::neighbors)
                .orElseThrow().cost();
    }

    long part2() {
        return GraphSearch.bfs(START, position -> neighbors(position).stream()
                        .filter(next -> next.manhattanDistance(START) <= EXPECTED_COST)
                        .toList())
                .values().stream()
                .filter(distance -> distance <= EXPECTED_COST)
                .count();
    }

    private List<Coordinate> neighbors(Coordinate position) {
        return position.surroundings()
                .filter(next -> next.x() >= 0 && next.y() >= 0 && !isWall(next.x(), next.y()))
                .toList();
    }

    private boolean isWall(int x, int y) {
        return Integer.bitCount(x * x + 3 * x + 2 * x * y + y + y * y + favouriteNumber) % 2 == 1;
    }
}
