package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
        return reversedIntervals(input, new Range(2026, 2026))
                .stream()
                .mapToLong(Range::size).sum();
    }

    private List<Range> reversedIntervals(List<String> input, Range initialRange) {
        List<Range> intervals = new ArrayList<>();
        intervals.add(initialRange);
        for (int i = input.size() - 1; i >= 0; i--) {
            Command command = new Command(input.get(i));
            if (!command.conditionPresent) {
                intervals.replaceAll(range -> reverseOperation(command, range));
            } else {
                Range valuesFailingCondition = new Range(
                        command.conditionGreaterThan ? Long.MIN_VALUE : command.conditionValue,
                        command.conditionGreaterThan ? command.conditionValue : Long.MAX_VALUE
                );
                Range valuesMeetingCondition = new Range(
                        command.conditionGreaterThan ? command.conditionValue + 1 : Long.MIN_VALUE,
                        command.conditionGreaterThan ? Long.MAX_VALUE : command.conditionValue - 1
                );
                List<Range> newIntervals = new ArrayList<>();
                for (Range current : intervals) {
                    Range reversedRange = reverseOperation(command, current);
                    current.intersection(valuesFailingCondition).ifPresent(newRange -> mergeWithList(newIntervals, newRange));
                    reversedRange.intersection(valuesMeetingCondition).ifPresent(newRange -> mergeWithList(newIntervals, newRange));
                }
                intervals = newIntervals;
            }
        }
        return intervals;
    }

    private void mergeWithList(List<Range> ranges, Range newRange) {
        if (ranges.isEmpty()) ranges.add(newRange);
        else {
            Range last = ranges.getLast();
            if (last.canMerge(newRange)) {
                ranges.removeLast();
                ranges.add(last.merge(newRange));
            } else {
                ranges.add(newRange);
            }
        }
    }

    private static Range reverseOperation(Command command, Range range) {
        long from = range.from == Long.MIN_VALUE ? Long.MIN_VALUE : (command.revertsEnds ? -1 : 1) * (range.from() - command.commandValue);
        long to = range.to == Long.MAX_VALUE ? Long.MAX_VALUE : (command.revertsEnds ? -1 : 1) * (range.to() - command.commandValue);
        return new Range(
                command.revertsEnds ? (to == Long.MAX_VALUE ? Long.MIN_VALUE : to) : from,
                command.revertsEnds ? (from == Long.MIN_VALUE ? Long.MAX_VALUE : from) : to);
    }

    public record Range(long from, long to) {
        public Optional<Range> intersection(Range other) {
            long overlapFrom = Math.max(from, other.from);
            long overlapTo = Math.min(to, other.to);
            if (overlapFrom > overlapTo) {
                return Optional.empty();
            }
            return Optional.of(new Range(overlapFrom, overlapTo));
        }

        public boolean canMerge(Range other) {
            return intersection(other).isPresent()
                    || (to < other.from && to + 1 == other.from)
                    || (other.to < from && other.to + 1 == from);
        }

        public Range merge(Range other) {
            return new Range(Math.min(from, other.from), Math.max(to, other.to));
        }

        public long size() {
            if (from == Long.MIN_VALUE || to == Long.MAX_VALUE) {
                throw new RuntimeException();
            }
            return to - from + 1;
        }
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
