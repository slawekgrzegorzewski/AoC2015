package com.adventofcode.y2015;

import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2015.input.Input;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class Day3 {


    private final String input;

    public Day3() throws IOException {
        input = Input.day3();
    }

    long part1() {
        Coordinate currentPosition = Coordinate.zero();
        Set<Coordinate> visitedHouses = new HashSet<>();
        visitedHouses.add(currentPosition);
        for (char c : input.toCharArray()) {
            currentPosition = currentPosition.move(direction(c));
            visitedHouses.add(currentPosition);
        }
        return visitedHouses.size();
    }

    long part2() {
        Coordinate santaPosition = Coordinate.zero();
        Coordinate roboSantaPosition = Coordinate.zero();
        Set<Coordinate> visitedHouses = new HashSet<>();
        visitedHouses.add(santaPosition);
        visitedHouses.add(roboSantaPosition);
        char[] charArray = input.toCharArray();
        for (int i = 0; i < charArray.length; i += 2) {
            santaPosition = santaPosition.move(direction(charArray[i]));
            roboSantaPosition = roboSantaPosition.move(direction(charArray[i + 1]));
            visitedHouses.add(santaPosition);
            visitedHouses.add(roboSantaPosition);
        }
        return visitedHouses.size();
    }

    private static Direction direction(char move) {
        return switch (move) {
            case '^' -> Direction.UP;
            case 'v' -> Direction.DOWN;
            case '<' -> Direction.LEFT;
            case '>' -> Direction.RIGHT;
            default -> throw new IllegalStateException("Unexpected value: " + move);
        };
    }
}


