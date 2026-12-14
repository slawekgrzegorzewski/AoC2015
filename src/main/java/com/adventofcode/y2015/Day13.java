package com.adventofcode.y2015;

import com.adventofcode.utils.Utils.Permutations;
import com.adventofcode.y2015.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

public class Day13 {

    private final Map<Input.StringPair, Integer> input;
    private final List<String> persons;

    public Day13() throws IOException {
        input = Input.day13();
        persons = input.keySet()
                .stream()
                .flatMap(stringPair -> Stream.of(stringPair.first(), stringPair.second()))
                .distinct()
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    long part1() {
        return findBestHappinessArrangement();
    }

    long part2() {
        modifyInput();
        return findBestHappinessArrangement();
    }

    private long findBestHappinessArrangement() {
        var optimumArrangements = Permutations.findExtrema(persons, arrangement -> calculateHappiness(arrangement, input))
                .orElseThrow();
        System.out.println("optimumArrangements.min() = " + optimumArrangements.minimum().score());
        print(optimumArrangements.minimum().values());
        System.out.println("optimumArrangements.max() = " + optimumArrangements.maximum().score());
        print(optimumArrangements.maximum().values());
        return optimumArrangements.maximum().score();
    }

    private void modifyInput() {
        persons.forEach(person -> {
            input.put(new Input.StringPair(person, "me"), 0);
            input.put(new Input.StringPair("me", person), 0);
        });
        persons.add("me");
    }

    private OptionalLong calculateHappiness(List<String> persons, Map<Input.StringPair, Integer> input) {
        long happiness = 0L;
        for (int i = 0; i < persons.size(); i++) {
            Input.StringPair personPair = new Input.StringPair(
                    persons.get(i),
                    persons.get((i + 1) % persons.size()));
            if (!input.containsKey(personPair)) return OptionalLong.empty();
            happiness += input.get(personPair);
        }
        for (int i = persons.size() - 1; i >= 0; i--) {
            Input.StringPair personPair = new Input.StringPair(
                    persons.get(i),
                    i == 0 ? persons.getLast() : persons.get(i - 1));
            if (!input.containsKey(personPair)) return OptionalLong.empty();
            happiness += input.get(personPair);
        }
        return OptionalLong.of(happiness);
    }

    private void print(List<String> nodes) {
        System.out.println(String.join(" -> ", nodes));
    }
}
