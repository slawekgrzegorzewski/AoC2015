package com.adventofcode.y2016;

import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2016.input.Input;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day1 {
    private final List<String> input;

    public Day1() throws IOException {
        this.input = Input.day1();
    }

    long part1() {
        return task(false);
    }

    long part2() {
        return task(true);
    }

    private long task(boolean stopAtFirstRevisit) {
        Coordinate origin = Coordinate.zero();
        Coordinate position = origin;
        Direction direction = Direction.UP;
        Set<Coordinate> visited = new HashSet<>();
        visited.add(origin);
        for (String command : input) {
            direction = command.charAt(0) == 'R' ? direction.turnRight() : direction.turnLeft();
            int moves = Integer.parseInt(command.substring(1));
            if (stopAtFirstRevisit) {
                for (int step = 0; step < moves; step++) {
                    position = position.move(direction);
                    if (!visited.add(position)) {
                        return position.manhattanDistance(origin);
                    }
                }
            } else {
                position = position.move(direction, moves);
            }
        }
        return position.manhattanDistance(origin);
    }
}
