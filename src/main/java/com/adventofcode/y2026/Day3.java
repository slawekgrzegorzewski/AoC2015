package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Day3 {
    private final char[][] map;

    public Day3() throws IOException {
        this(Input.readCharMap());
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
        List<Tree> trees = treesInRowOrder();
        int count = 0;
        for (int i = 0; i < trees.size(); i++) {
            Tree start = trees.get(i);
            for (int j = i + 1; j < trees.size(); j++) {
                Tree end = trees.get(j);
                int dy = end.y() - start.y();
                if (!allowRotations && dy != 0) {
                    break;
                }
                int dx = end.x() - start.x();

                if (dx > 0
                        && isTree(new int[]{start.x() - dy, start.y() + dx})
                        && isTree(new int[]{end.x() - dy, end.y() + dx})) {
                    count++;
                }
            }
        }
        return count;
    }

    private boolean isTree(int[] point) {
        return point[0] >= 0 && point[0] < map[0].length && point[1] >= 0 && point[1] < map.length && map[point[1]][point[0]] == '#';
    }

    public record Tree(int x, int y) {

    }

    private List<Tree> treesInRowOrder() {
        List<Tree> trees = new ArrayList<>();
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                if (map[y][x] == '#') {
                    trees.add(new Tree(x, y));
                }
            }
        }
        return trees;
    }
}
