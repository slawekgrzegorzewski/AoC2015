package com.adventofcode.y2015;

import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2015.input.Input;

import java.io.IOException;

public class Day18 {

    private final char[][] lights;

    public Day18() throws IOException {
        lights = Input.day18();
    }

    long part1() {
        return animate(false);
    }

    long part2() {
        return animate(true);
    }

    private int animate(boolean powerOnCorners) {
        char[][] newLights = CharGrid.copyOf(lights);
        if (powerOnCorners) {
            powerOnLightsOnCorners(newLights);
        }
        for (int i = 0; i < 100; i++) {
            newLights = nextTurn(newLights);
            if (powerOnCorners) {
                powerOnLightsOnCorners(newLights);
            }
        }
        int poweredOn = 0;
        for (char[] newLight : newLights) {
            for (char c : newLight) {
                if (c == '#') poweredOn++;
            }
        }
        return poweredOn;
    }

    private void powerOnLightsOnCorners(char[][] newLights) {
        newLights[0][0] = '#';
        newLights[0][newLights[0].length - 1] = '#';
        newLights[newLights.length - 1][0] = '#';
        newLights[newLights.length - 1][newLights[0].length - 1] = '#';
    }

    private char[][] nextTurn(char[][] lights) {
        char[][] newLights = new char[lights.length][lights[0].length];
        for (int i = 0; i < lights.length; i++) {
            for (int j = 0; j < lights[0].length; j++) {
                int poweredOnNeighbours = countPoweredOnNeighbours(new Coordinate(j, i), lights);
                if (lights[i][j] == '#') {
                    newLights[i][j] = (poweredOnNeighbours == 2 || poweredOnNeighbours == 3) ? '#' : '.';
                } else if (lights[i][j] == '.') {
                    newLights[i][j] = poweredOnNeighbours == 3 ? '#' : '.';
                }
            }
        }
        return newLights;
    }

    private int countPoweredOnNeighbours(Coordinate position, char[][] lights) {
        int count = 0;
        for (Coordinate neighbor : position.surroundings8()) {
            if (neighbor.getValue(lights).orElse('.') == '#') count++;
        }
        return count;
    }
}
