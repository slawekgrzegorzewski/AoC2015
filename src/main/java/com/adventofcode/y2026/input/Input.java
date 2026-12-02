package com.adventofcode.y2026.input;

import java.io.IOException;
import java.util.List;

import static com.adventofcode.utils.Utils.getInputFromFile;

public class Input {

    public static int[] day1() throws IOException {
        return getInputFromFile("/y2026/day1")
                .stream()
                .mapToInt(Integer::parseInt)
                .toArray();
    }

    public static char[] day2() throws IOException {
        return getInputFromFile("/y2026/day2").getFirst().toCharArray();
    }

    public static List<String> day3() throws IOException {
        return getInputFromFile("/y2026/day3");
    }

    public static List<String> day4() throws IOException {
        return getInputFromFile("/y2026/day4");
    }

    public static List<String> day5() throws IOException {
        return getInputFromFile("/y2026/day5");
    }

    public static List<String> day6() throws IOException {
        return getInputFromFile("/y2026/day6");
    }

    public static List<String> day7() throws IOException {
        return getInputFromFile("/y2026/day7");
    }

    public static List<String> day8() throws IOException {
        return getInputFromFile("/y2026/day8");
    }

    public static List<String> day9() throws IOException {
        return getInputFromFile("/y2026/day9");
    }

    public static List<String> day10() throws IOException {
        return getInputFromFile("/y2026/day10");
    }

    public static List<String> day11() throws IOException {
        return getInputFromFile("/y2026/day11");
    }

    public static List<String> day12() throws IOException {
        return getInputFromFile("/y2026/day12");
    }
}
