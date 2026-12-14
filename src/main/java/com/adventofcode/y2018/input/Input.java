package com.adventofcode.y2018.input;

import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.Utils;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.utils.plane.Vector;
import com.adventofcode.y2018.*;
import com.google.common.base.Splitter;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.adventofcode.utils.Utils.BooleanArrayCollector.convertToAnIndex;
import static com.adventofcode.utils.Utils.getInputFromFile;

public class Input {

    public static int[] day1() throws IOException {
        return getInputFromFile("/y2018/day1")
                .stream()
                .mapToInt(Integer::parseInt)
                .toArray();
    }

    public static List<String> day2() throws IOException {
        return getInputFromFile("/y2018/day2");
    }

    public static List<Day3.Claim> day3() throws IOException {
        return getInputFromFile("/y2018/day3")
                .stream()
                .map(Day3.Claim::new)
                .toList();
    }

    public static Map<Day4.Timestamp, String> day4() throws IOException {
        return getInputFromFile("/y2018/day4")
                .stream()
                .collect(Collectors.toMap(
                        line -> Day4.Timestamp.parse(line.substring(0, line.indexOf(']') + 1)),
                        line -> line.substring(line.indexOf(']') + 2)
                ));
    }

    public static Day5.Particle day5(Character filterOut) throws IOException {
        char[] particles = getInputFromFile("/y2018/day5").getFirst().toCharArray();
        Day5.Particle firstParticle = new Day5.Particle(particles[0]);
        Day5.Particle particle = firstParticle;
        for (int i = 1; i < particles.length; i++) {
            char p = particles[i];
            if (filterOut != null && Character.toLowerCase(p) == Character.toLowerCase(filterOut))
                continue;
            particle.next = new Day5.Particle(p);
            particle.next.previous = particle;
            particle = particle.next;
        }
        return firstParticle;
    }

    public static List<Coordinate> day6() throws IOException {
        return getInputFromFile("/y2018/day6")
                .stream()
                .map(line -> {
                    String[] parts = line.split(", ");
                    return new Coordinate(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                })
                .toList();
    }

    public static Map<String, List<String>> day7() throws IOException {
        Map<String, List<String>> stepsPrerequisites = new HashMap<>();
        Pattern pattern = Pattern.compile("Step (\\w) must be finished before step (\\w) can begin.");
        getInputFromFile("/y2018/day7")
                .stream()
                .map(pattern::matcher)
                .map(matcher -> {
                    if (!matcher.find()) throw new IllegalArgumentException("Invalid input");
                    return new String[]{matcher.group(1), matcher.group(2)};
                })
                .forEach(strings -> {
                    stepsPrerequisites.computeIfAbsent(strings[1], _ -> new ArrayList<>()).add(strings[0]);
                    stepsPrerequisites.computeIfAbsent(strings[0], _ -> new ArrayList<>());
                });
        return stepsPrerequisites;
    }

    public static List<Integer> day8() throws IOException {
        return Arrays.stream(getInputFromFile("/y2018/day8")
                        .getFirst()
                        .split(" "))
                .map(Integer::parseInt)
                .toList();
    }

    public static Day9.GameInfo day9() throws IOException {
        return Day9.GameInfo.parse(getInputFromFile("/y2018/day9").getFirst());
    }

    public static Map<Coordinate, Vector> day10() throws IOException {
        return getInputFromFile("/y2018/day10")
                .stream()
                .map(line -> line.replace("position=<", "").replace("velocity=<", "").replace(">", "").replace(",", ""))
                .map(line -> Splitter.on(" ").trimResults().omitEmptyStrings().splitToList(line))
                .collect(Collectors.toMap(
                        split -> new Coordinate(Integer.parseInt(split.getFirst()), Integer.parseInt(split.get(1))),
                        split -> new Vector(Integer.parseInt(split.get(2)), Integer.parseInt(split.getLast())),
                        (v, v1) -> {
                            if (v.equals(v1))
                                return v;
                            throw new IllegalArgumentException("Duplicate key");
                        }
                ));
    }

    public static int day11() throws IOException {
        return Integer.parseInt(getInputFromFile("/y2018/day11").getFirst());
    }

    public static Day12.PlantsNotes day12() throws IOException {
        List<String> input = getInputFromFile("/y2018/day12");
        return new Day12.PlantsNotes(
                input.getFirst().replace("initial state: ", ""),
                input.stream()
                        .skip(2)
                        .map(line -> line.split(" => "))
                        .collect(
                                new Utils.BooleanArrayCollector<>(
                                        () -> {
                                            boolean[] rules = new boolean[32];
                                            Arrays.fill(rules, false);
                                            return rules;
                                        },
                                        parts -> convertToAnIndex(parts[0]),
                                        parts -> parts[1].charAt(0) == '#'
                                )));
    }

    public static Day13.TrackAndCarts day13() throws IOException {
        List<Day13.Cart> carts = new ArrayList<>();
        Map<Coordinate, Character> track = new HashMap<>();
        List<String> input = getInputFromFile("/y2018/day13");
        int cartId = 0;
        for (int y = 0; y < input.size(); y++) {
            char[] row = input.get(y).toCharArray();
            for (int x = 0; x < row.length; x++) {
                final Coordinate coordinate = new Coordinate(x, y);
                switch (row[x]) {
                    case '<', '>' -> {
                        track.put(coordinate, '-');
                        carts.add(new Day13.Cart(cartId++, coordinate, row[x] == '<' ? Direction.LEFT : Direction.RIGHT, -1));
                    }
                    case 'v', '^' -> {
                        track.put(coordinate, '|');
                        carts.add(new Day13.Cart(cartId++, coordinate, row[x] == 'v' ? Direction.DOWN : Direction.UP, -1));
                    }
                    case '-', '|', '/', '\\', '+' -> track.put(coordinate, row[x]);
                }
            }
        }
        return new Day13.TrackAndCarts(track, carts);
    }

    public static String day14() throws IOException {
        return getInputFromFile("/y2018/day14").getFirst();
    }

    public static Day15.Battle day15() throws IOException {
        List<String> lines = getInputFromFile("/y2018/day15");
        return Day15.Battle.parse(lines);
    }

    public static Day16.ManualData day16() throws IOException {
        List<String> lines = getInputFromFile("/y2018/day16");
        int i = 0;
        List<Day16.CommandSample> commandSamples = new ArrayList<>();
        while (lines.get(i).startsWith("Before: ")) {
            int[] beforeRegisters = Arrays.stream(lines.get(i).replace("Before: [", "")
                            .replace("]", "")
                            .split(", "))
                    .mapToInt(Integer::parseInt)
                    .toArray();
            int[] afterRegisters = Arrays.stream(lines.get(i + 2).replace("After:  [", "")
                            .replace("]", "")
                            .split(", "))
                    .mapToInt(Integer::parseInt)
                    .toArray();
            int[] command = Arrays.stream(lines.get(i + 1).split(" "))
                    .mapToInt(Integer::parseInt)
                    .toArray();
            Day16.CommandSample commandSample = new Day16.CommandSample(beforeRegisters, afterRegisters, new Day16.Command(command[0], command[1], command[2], command[3]));
            commandSamples.add(commandSample);
            i += 4;
        }
        List<Day16.Command> program = new ArrayList<>();
        for (i += 2; i < lines.size(); i++) {
            program.add(Day16.Command.parse(lines.get(i)));
        }
        return new Day16.ManualData(commandSamples, program);
    }

    public static HashSet<Coordinate> day17() throws IOException {
        return getInputFromFile("/y2018/day17")
                .stream()
                .map(Day17::parseClayVein)
                .flatMap(HashSet::stream)
                .collect(Collectors.toCollection(HashSet::new));
    }

    public static char[][] day18() throws IOException {
        return CharGrid.parseLines(getInputFromFile("/y2018/day18"));
    }

    public static Day19.ProgramAndState day19() throws IOException {
        List<String> lines = getInputFromFile("/y2018/day19");
        Day16.ProgramState programState = new Day16.ProgramState(new int[]{0, 0, 0, 0, 0, 0});
        programState.setInstructionPointerBind(Integer.parseInt(lines.getFirst().replace("#ip ", "")));
        return new Day19.ProgramAndState(
                lines.stream().skip(1)
                        .map(Day19.Command::parse)
                        .toList(),
                programState);

    }

    public static String day20() throws IOException {
        return getInputFromFile("/y2018/day20").getFirst();
    }

    public static Day19.ProgramAndState day21() throws IOException {
        List<String> lines = getInputFromFile("/y2018/day21");
        Day16.ProgramState programState = new Day16.ProgramState(new int[]{0, 0, 0, 0, 0, 0});
        programState.setInstructionPointerBind(Integer.parseInt(lines.getFirst().replace("#ip ", "")));
        return new Day19.ProgramAndState(
                lines.stream().skip(1)
                        .map(Day19.Command::parse)
                        .toList(),
                programState);
    }

    public static Day22.Cave day22() throws IOException {
        return Day22.Cave.parse(getInputFromFile("/y2018/day22"));
    }

    public static List<Day23.Nanobot> day23() throws IOException {
        return getInputFromFile("/y2018/day23").stream()
                .map(Day23.Nanobot::parse)
                .toList();
    }

    public static Day24.ImmuneSystem day24() throws IOException {
        List<String> lines = getInputFromFile("/y2018/day24");
        return day24ParseLines(lines);
    }

    public static Day24.@NonNull ImmuneSystem day24ParseLines(List<String> lines) {
        Set<Day24.Group> immuneSystem = new HashSet<>();
        Set<Day24.Group> infection = new HashSet<>();
        Set<Day24.Group> target = null;
        String descriptionPrefix = "";
        int index = 0;
        for (String line : lines) {
            if (line.startsWith("Immune System:")) {
                target = immuneSystem;
                index = -1;
                descriptionPrefix = "Immune System ";
            } else if (line.startsWith("Infection:")) {
                target = infection;
                descriptionPrefix = "Infection ";
                index = -1;
            } else if (!line.isBlank()) {
                Objects.requireNonNull(target).add(Day24.Group.parse(descriptionPrefix + (index + 1), line));
            }
            index++;
        }
        return new Day24.ImmuneSystem(immuneSystem, infection);
    }

    public static List<Day25.Point> day25() throws IOException {
        return getInputFromFile("/y2018/day25")
                .stream()
                .map(Day25.Point::parse)
                .toList();
    }
}
