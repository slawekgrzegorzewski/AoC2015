package com.adventofcode.y2026;

import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Vector;
import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.List;

public class Day3 {
    private final char[][] map;

    public Day3() throws IOException {
        this(Input.day3());
    }

    public Day3(char[][] map) {
        this.map = map;
    }

    long part1() {
        return countSquares(false);
    }

    long part2() {
        return countSquares(true);
    }

    private int countSquares(boolean allowRotations) {
        List<Coordinate> trees = new CharGrid(map).findAll('#');
        int count = 0;
        for (int i = 0; i < trees.size(); i++) {
            Coordinate start = trees.get(i);
            for (int j = i + 1; j < trees.size(); j++) {
                Coordinate end = trees.get(j);
                Vector side = new Vector(start, end);
                if (!allowRotations && side.y() != 0) {
                    break;
                }
                if (side.x() > 0) {
                    Vector nextSide = side.rotateRight90Degrees(3);
                    if (isTree(start.add(nextSide)) && isTree(end.add(nextSide))) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private boolean isTree(Coordinate point) {
        return point.getValue(map).filter(tile -> tile == '#').isPresent();
    }
}
