package com.adventofcode.y2016;

import com.adventofcode.utils.IntegerRange;
import com.adventofcode.y2016.input.Input;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Day20 {
    private static final long MAX_IP = 4294967295L;
    private final List<IntegerRange<Long>> blackList;

    public Day20() throws IOException {
        this.blackList = Input.day20();
    }

    long part1() {
        List<IntegerRange<Long>> uniqueRanges = getUniqueRanges(new ArrayList<>(blackList));
        uniqueRanges.sort(Comparator.comparingLong(IntegerRange::from));
        long firstPossibleMin = MAX_IP;
        for (IntegerRange<Long> uniqueRange : uniqueRanges) {
            if (firstPossibleMin == MAX_IP) firstPossibleMin = uniqueRange.to() + 1;
            else {
                if (firstPossibleMin < uniqueRange.from()) return firstPossibleMin;
                else firstPossibleMin = uniqueRange.to() + 1;
            }
        }
        throw new RuntimeException("No valid IP found");
    }

    long part2() {
        List<IntegerRange<Long>> uniqueRanges = getUniqueRanges(new ArrayList<>(blackList));
        uniqueRanges.sort(Comparator.comparingLong(IntegerRange::from));
        long allowedIPs = uniqueRanges.getFirst().from();
        for (int i = 1; i < uniqueRanges.size(); i++) {
            if (uniqueRanges.get(i).from() <= uniqueRanges.get(i - 1).to() - 1)
                continue;
            allowedIPs += uniqueRanges.get(i).from() - uniqueRanges.get(i - 1).to() - 1;
        }
        return allowedIPs + MAX_IP - uniqueRanges.getLast().to();
    }

    private @NonNull List<IntegerRange<Long>> getUniqueRanges(List<IntegerRange<Long>> ranges) {
        ranges.sort(Comparator.comparingLong(IntegerRange::from));
        List<IntegerRange<Long>> uniqueRanges = new ArrayList<>();
        while (!ranges.isEmpty()) {
            IntegerRange<Long> range = ranges.getFirst();
            List<IntegerRange<Long>> merged = new ArrayList<>();
            merged.add(range);
            for (int i = 1; i < ranges.size(); i++) {
                IntegerRange<Long> other = ranges.get(i);
                if (other.overlaps(range)) {
                    merged.add(other);
                    range = range.merge(other);
                }
            }
            uniqueRanges.add(range);
            ranges.removeAll(merged);
        }
        return uniqueRanges;
    }
}
