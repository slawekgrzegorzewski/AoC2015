package com.adventofcode.y2016;

import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2016.input.Input;

import java.io.IOException;
import java.util.List;

public class Day2 {
    private final List<String> input;

    private static final Character[][] STANDARD_KEYPAD_LAYOUT = {
            {'1', '2', '3'},
            {'4', '5', '6'},
            {'7', '8', '9'},
    };

    private final Character[][] fancyKeypadLayout = {
            {null, null, '1', null, null},
            {null, '2', '3', '4', null},
            {'5', '6', '7', '8', '9'},
            {null, 'A', 'B', 'C', null},
            {null, null, 'D', null, null},
    };

    public Day2() throws IOException {
        this.input = Input.day2();
    }

    String part1() {
        return getCode(STANDARD_KEYPAD_LAYOUT, new Coordinate(1, 1));
    }

    String part2() {
        return getCode(fancyKeypadLayout, new Coordinate(0, 2));
    }

    private String getCode(Character[][] keypadLayout, Coordinate startPosition) {
        StringBuilder code = new StringBuilder();
        Coordinate currentPosition = startPosition;
        for (String line : input) {
            for (char move : line.toCharArray()) {
                Direction direction = switch (move) {
                    case 'U' -> Direction.UP;
                    case 'D' -> Direction.DOWN;
                    case 'L' -> Direction.LEFT;
                    case 'R' -> Direction.RIGHT;
                    default -> throw new IllegalStateException("Unexpected value: " + move);
                };
                Coordinate next = currentPosition.move(direction);
                if (next.getValue(keypadLayout).isPresent()) {
                    currentPosition = next;
                }
            }
            code.append(currentPosition.getValue(keypadLayout).orElseThrow().charValue());
        }
        return code.toString();
    }
}
