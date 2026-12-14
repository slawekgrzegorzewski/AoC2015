package com.adventofcode.y2026;

import com.adventofcode.utils.IntegerRange;
import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day11 {
    public static final Pattern COMMAND_1_PATTERN = Pattern.compile("acc = acc \\+ (-*[0-9]+)(.*)");
    public static final Pattern COMMAND_2_PATTERN = Pattern.compile("acc = (-*[0-9]+) - acc(.*)");
    private final List<String> input;


    public Day11() throws IOException {
        this.input = Input.day11();
    }

    long part1() {
        long acc = 2026;
        for (String line : input) {
            Command command = new Command(line);
            acc = command.satisfyCondition(acc)
                    ? (command.revertsEnds ? command.commandValue - acc : acc + command.commandValue)
                    : acc;
        }
        return acc;
    }

    long part2() {
        return reversedIntervals(input, new IntegerRange<>(2026L, 2026L))
                .stream()
                .mapToLong(Day11::finiteSize)
                .sum();
    }

    private List<IntegerRange<Long>> reversedIntervals(List<String> input, IntegerRange<Long> initialRange) {
        List<IntegerRange<Long>> intervals = new ArrayList<>();
        intervals.add(initialRange);
        for (int i = input.size() - 1; i >= 0; i--) {
            Command command = new Command(input.get(i));
            if (!command.conditionPresent) {
                intervals.replaceAll(range -> reverseOperation(command, range));
            } else {
                IntegerRange<Long> valuesFailingCondition = new IntegerRange<>(
                        command.conditionGreaterThan ? Long.MIN_VALUE : command.conditionValue,
                        command.conditionGreaterThan ? command.conditionValue : Long.MAX_VALUE
                );
                IntegerRange<Long> valuesMeetingCondition = new IntegerRange<>(
                        command.conditionGreaterThan ? command.conditionValue + 1 : Long.MIN_VALUE,
                        command.conditionGreaterThan ? Long.MAX_VALUE : command.conditionValue - 1
                );
                List<IntegerRange<Long>> newIntervals = new ArrayList<>();
                for (IntegerRange<Long> current : intervals) {
                    IntegerRange<Long> reversedRange = reverseOperation(command, current);
                    current.intersection(valuesFailingCondition).ifPresent(newRange -> mergeWithList(newIntervals, newRange));
                    reversedRange.intersection(valuesMeetingCondition).ifPresent(newRange -> mergeWithList(newIntervals, newRange));
                }
                intervals = newIntervals;
            }
        }
        return intervals;
    }

    private void mergeWithList(List<IntegerRange<Long>> ranges, IntegerRange<Long> newRange) {
        if (ranges.isEmpty()) ranges.add(newRange);
        else {
            IntegerRange<Long> last = ranges.getLast();
            if (last.overlaps(newRange) || last.isAdjacentTo(newRange)) {
                ranges.set(ranges.size() - 1, last.merge(newRange));
            } else {
                ranges.add(newRange);
            }
        }
    }

    private static IntegerRange<Long> reverseOperation(Command command, IntegerRange<Long> range) {
        long from = range.from() == Long.MIN_VALUE ? Long.MIN_VALUE : (command.revertsEnds ? -1 : 1) * (range.from() - command.commandValue);
        long to = range.to() == Long.MAX_VALUE ? Long.MAX_VALUE : (command.revertsEnds ? -1 : 1) * (range.to() - command.commandValue);
        return new IntegerRange<>(
                command.revertsEnds ? (to == Long.MAX_VALUE ? Long.MIN_VALUE : to) : from,
                command.revertsEnds ? (from == Long.MIN_VALUE ? Long.MAX_VALUE : from) : to);
    }

    private static long finiteSize(IntegerRange<Long> range) {
        if (range.from() == Long.MIN_VALUE || range.to() == Long.MAX_VALUE) {
            throw new IllegalStateException("Cannot count values in an unbounded interval");
        }
        return range.size().longValueExact();
    }

    public record Command(boolean revertsEnds, long commandValue, boolean conditionPresent,
                          boolean conditionGreaterThan, long conditionValue) {

        public Command(String line) {
            Matcher command1Matcher = COMMAND_1_PATTERN.matcher(line);
            Matcher command2Matcher = COMMAND_2_PATTERN.matcher(line);
            Matcher matcher = switch (line) {
                case String _ when command1Matcher.matches() -> command1Matcher;
                case String _ when command2Matcher.matches() -> command2Matcher;
                default -> throw new IllegalArgumentException("Invalid command: " + line);
            };
            this(matcher == command2Matcher,
                    Long.parseLong(matcher.group(1)),
                    !matcher.group(2).isBlank(),
                    !matcher.group(2).isBlank() && matcher.group(2).charAt(8) == '>',
                    !matcher.group(2).isBlank() ? Long.parseLong(matcher.group(2).substring(10)) : 0);
        }

        public boolean satisfyCondition(long value) {
            return !conditionPresent
                    || (conditionGreaterThan
                    ? value > conditionValue
                    : value < conditionValue);
        }
    }
}
