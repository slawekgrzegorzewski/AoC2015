package com.adventofcode.y2019.input;

import com.adventofcode.utils.IntegerRange;
import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2019.Day14;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static com.adventofcode.utils.Utils.getInputFromFile;

public class Input {

    public static List<Long> day1() throws IOException {
        return getInputFromFile("/y2019/day1")
                .stream()
                .mapToLong(Long::parseLong)
                .boxed()
                .collect(Collectors.toList());
    }

    public static List<Long> day2() throws IOException {
        return parseProgram("/y2019/day2");
    }

    public static List<List<String>> day3() throws IOException {
        return getInputFromFile("/y2019/day3")
                .stream()
                .limit(2)
                .map(line -> Arrays.stream(line.split(",")).toList())
                .collect(Collectors.toList());
    }

    public static IntegerRange<Integer> day4() throws IOException {
        String[] limits = getInputFromFile("/y2019/day4").getFirst().split("-");
        return new IntegerRange<>(Integer.parseInt(limits[0]), Integer.parseInt(limits[1]));
    }

    public static List<Long> day5() throws IOException {
        return parseProgram("/y2019/day5");
    }

    public static Map<String, List<String>> day6() throws IOException {
        Map<String, List<String>> orbits = new HashMap<>();
        for (String line : getInputFromFile("/y2019/day6")) {
            String[] split = line.split("\\)");
            orbits.computeIfAbsent(split[0], _ -> new ArrayList<>()).add(split[1]);
        }
        return orbits;
    }

    public static List<Long> day7() throws IOException {
        return parseProgram("/y2019/day7");
    }

    public static char[] day8() throws IOException {
        return getInputFromFile("/y2019/day8")
                .getFirst()
                .toCharArray();
    }

    public static List<Long> day9() throws IOException {
        return parseProgram("/y2019/day9");
    }

    public static Set<Coordinate> day10() throws IOException {
        char[][] map = CharGrid.parseLines(getInputFromFile("/y2019/day10"));
        return new HashSet<>(new CharGrid(map).findAll('#'));
    }

    public static List<Long> day11() throws IOException {
        return parseProgram("/y2019/day11");
    }

    public static List<int[]> day12() throws IOException {
        return getInputFromFile("/y2019/day12")
                .stream()
                .map(line -> line.substring(1, line.length() - 1))
                .map(line -> line.split(","))
                .map(parts -> new int[]{
                        Integer.parseInt(parts[0].replace("x=", "")),
                        Integer.parseInt(parts[1].replace(" y=", "")),
                        Integer.parseInt(parts[2].replace(" z=", ""))})
                .toList();
    }

    public static List<Long> day13() throws IOException {
        return parseProgram("/y2019/day13");
    }

    public static List<Day14.Reaction> day14() throws IOException {
        Map<String, Integer> chemicalIdMap = new HashMap<>();
        return getInputFromFile("/y2019/day14")
                .stream()
                .map(line -> Day14.Reaction.parse(line, chemicalIdMap))
                .toList();
    }

    public static List<Long> day15() throws IOException {
        return parseProgram("/y2019/day15");
    }

    public static int[] day16() throws IOException {
        String line = getInputFromFile("/y2019/day16").getFirst();
        return line.chars()
                .map(c -> c - '0')
                .toArray();
    }

    public static List<Long> day17() throws IOException {
        return parseProgram("/y2019/day17");
    }

    public static CharGrid day18() throws IOException {
        return CharGrid.of(getInputFromFile("/y2019/day18"));
    }

    public static List<Long> day19() throws IOException {
        return parseProgram("/y2019/day19");
    }

    public static CharGrid day20() throws IOException {
        List<String> inputFromFile = getInputFromFile("/y2019/day20");
        int widest = inputFromFile.stream().mapToInt(String::length).max().orElseThrow();
        for (int i = 0; i < inputFromFile.size(); i++) {
            if (inputFromFile.get(i).length() != widest) {
                inputFromFile.set(i, inputFromFile.get(i) + " ".repeat(widest - inputFromFile.get(i).length()));
            }
        }
        return CharGrid.of(inputFromFile);
    }

    public static List<String> day21() throws IOException {
        return getInputFromFile("/y2019/day21");
    }

    public static List<String> day22() throws IOException {
        return getInputFromFile("/y2019/day22");
    }

    public static List<String> day23() throws IOException {
        return getInputFromFile("/y2019/day23");
    }

    public static List<String> day24() throws IOException {
        return getInputFromFile("/y2019/day24");
    }

    public static List<String> day25() throws IOException {
        return getInputFromFile("/y2019/day25");
    }

    private static @NonNull List<Long> parseProgram(String path) throws IOException {
        return Arrays.stream(getInputFromFile(path)
                        .getFirst()
                        .split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

}
