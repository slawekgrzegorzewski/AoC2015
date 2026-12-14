package com.adventofcode.y2017;

import com.adventofcode.utils.Utils.LoopFinder;
import com.adventofcode.y2017.input.Input;

import java.io.IOException;
import java.util.*;

public class Day6 {
    private final List<Integer> banks;


    public Day6() throws IOException {
        this.banks = Input.day6();
    }

    long part1() {
        return checkForCycle()[0];
    }

    long part2() {
        return checkForCycle()[1];
    }

    private int[] checkForCycle() {
        List<Integer> workingCopy = new ArrayList<>(banks);
        var loop = new LoopFinder<>(() -> {
            List<Integer> state = List.copyOf(workingCopy);
            redistribute(workingCopy);
            return state;
        }, state -> state, 1).findLoop().orElseThrow();
        return new int[]{loop.loopStart() + loop.loopSize(), loop.loopSize()};
    }

    private void redistribute(List<Integer> banks) {
        int originIndex = banks.indexOf(Collections.max(banks));
        int blocks = banks.get(originIndex);
        banks.set(originIndex, 0);
        while (blocks-- > 0) {
            int index = (++originIndex) % banks.size();
            banks.set(index, banks.get(index) + 1);
        }
    }
}
