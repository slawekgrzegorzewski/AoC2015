package com.adventofcode.y2017;

import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2017.input.Input;

import java.io.IOException;

public class Day19 {
    private final char[][] map;


    public Day19() throws IOException {
        this.map = Input.day19();
    }

    String part1() {
        return (String) navigate()[0];
    }

    long part2() {
        return (int) navigate()[1];
    }

    private Object[] navigate() {
        Coordinate position = new Coordinate(new String(map[0]).indexOf('|'), 0);
        Direction direction = Direction.DOWN;
        int steps = 0;
        StringBuilder letters = new StringBuilder();
        char currentChar = position.getValue(map).orElseThrow();
        while (true) {
            while (currentChar != '+' && currentChar != ' ') {
                position = position.move(direction);
                if (!position.isInBounds(map)) {
                    break;
                }
                steps++;
                currentChar = position.getValue(map).orElseThrow();
                appendLetter(letters, currentChar);
            }

            boolean vertical = direction == Direction.DOWN || direction == Direction.UP;
            Direction first = vertical ? Direction.LEFT : Direction.UP;
            Direction second = first.opposite();
            if (hasTrack(position.move(first))) {
                direction = first;
            } else if (hasTrack(position.move(second))) {
                direction = second;
            } else {
                break;
            }
            position = position.move(direction);
            steps++;
            currentChar = position.getValue(map).orElseThrow();
            appendLetter(letters, currentChar);
        }
        return new Object[]{letters.toString(), steps};
    }

    private boolean hasTrack(Coordinate position) {
        return position.getValue(map).filter(cell -> cell != ' ').isPresent();
    }

    private static void appendLetter(StringBuilder letters, char cell) {
        if ((cell >= 'a' && cell <= 'z') || (cell >= 'A' && cell <= 'Z')) {
            letters.append(cell);
        }
    }
}
