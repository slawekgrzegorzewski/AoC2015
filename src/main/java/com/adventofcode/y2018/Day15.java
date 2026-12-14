package com.adventofcode.y2018;

import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2018.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class Day15 {
    private final static Comparator<Coordinate> BY_Y_THEN_X = Coordinate.READING_ORDER;
    private final Battle battle;

    public Day15(Battle battle) {
        this.battle = battle;
    }

    public Day15() throws IOException {
        this(Input.day15());
    }

    long part1() {
        BattleResult battleResult = battle(this.battle.copy(null));
        return (long) battleResult.completedRounds() * battleResult.battle().sumHpOfRemainingUnits();
    }

    long part2() {
        BattleResult battleResult = battle(this.battle.copy(null));
        int attackAdjustment = battleResult.defeatedUnits().stream()
                .filter(unit -> unit.unitKind() == UnitKind.ELF)
                .mapToInt(unit -> unit.enemiesHpAndMomentOfDefeat / unit.attacks / 2)
                .max()
                .orElseThrow();
        battleResult = battle(this.battle.copyWithElvesEnhancement(attackAdjustment));
        int[] lowerAndUpperBoundOfAttackAdjustment = findBounds(
                attackAdjustment,
                !noElfKilled(battleResult));
        for (attackAdjustment = lowerAndUpperBoundOfAttackAdjustment[0];
             attackAdjustment <= lowerAndUpperBoundOfAttackAdjustment[1];
             attackAdjustment += 2) {
            battleResult = battle(this.battle.copyWithElvesEnhancement(attackAdjustment));
            if (noElfKilled(battleResult)) {
                BattleResult battleResultPrev = battle(this.battle.copyWithElvesEnhancement(attackAdjustment - 1));
                if (noElfKilled(battleResultPrev)) {
                    return (long) battleResultPrev.battle().sumHpOfRemainingUnits() * battleResultPrev.completedRounds();
                }
                return (long) battleResult.battle().sumHpOfRemainingUnits() * battleResult.completedRounds();
            }
        }
        throw new RuntimeException();
    }

    private int[] findBounds(int currentBound, boolean isLowerBound) {
        int current = currentBound;
        int next = isLowerBound ? current * 2 : current / 2;
        while (true) {
            BattleResult battleResult = battle(this.battle.copyWithElvesEnhancement(next));
            if (isLowerBound == noElfKilled(battleResult)) {
                return new int[]{Math.min(next, current), Math.max(next, current)};
            }
            current = next;
            next = isLowerBound ? current * 2 : current / 2;
        }
    }

    private boolean noElfKilled(BattleResult battleResult) {
        return battleResult.defeatedUnits.stream().noneMatch(u -> u.unitKind() == UnitKind.ELF);
    }

    private BattleResult battle(Battle battle) {
        int roundsCompleted = 0;
        List<Unit> defeatedUnits = new ArrayList<>();
        while (true) {
            RoundResult roundResult = round(battle);
            defeatedUnits.addAll(roundResult.defeatedUnits());
            if (!roundResult.roundCompleted()) {
                break;
            }
            roundsCompleted++;
            if (roundResult.roundDamage() + roundResult.roundMoves() == 0)
                break;
        }
        return new BattleResult(battle, roundsCompleted, defeatedUnits);
    }

    public record BattleResult(Battle battle, int completedRounds, List<Unit> defeatedUnits) {
    }


    private RoundResult round(Battle battle) {
        int roundMoves = 0;
        int roundDamage = 0;
        List<Unit> defeatedUnits = new ArrayList<>();

        List<Map.Entry<Coordinate, Unit>> unitsInMoveOrder = battle.unitsDeployment()
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(BY_Y_THEN_X))
                .collect(Collectors.toCollection(ArrayList::new));

        while (!unitsInMoveOrder.isEmpty()) {
            Map.Entry<Coordinate, Unit> unit = unitsInMoveOrder.removeFirst();

            Optional<Coordinate> movedTo = move(battle, unit.getValue(), unit.getKey());
            if (movedTo.isPresent())
                roundMoves++;

            AttackResult attackResult = attack(
                    battle,
                    unit.getValue(),
                    movedTo.orElseGet(unit::getKey));
            defeatedUnits.addAll(attackResult.defeatedUnits());
            roundDamage += attackResult.damageGiven();

            unitsInMoveOrder.removeIf(u -> attackResult.defeatedUnits().contains(u.getValue()));
            if (allEnemies(battle, unit.getValue().unitKind()).isEmpty() && !unitsInMoveOrder.isEmpty()) {
                return new RoundResult(roundMoves, roundDamage, false, defeatedUnits);
            }
        }
        return new RoundResult(roundMoves, roundDamage, true, defeatedUnits);
    }

    private Optional<Coordinate> move(Battle battle, Unit unit, Coordinate unitPosition) {
        List<Map.Entry<Coordinate, Unit>> allEnemies = allEnemies(battle, unit.unitKind());

        Map.Entry<Coordinate, Unit> enemyInRange = allEnemies
                .stream()
                .filter(targetDeployment -> isInRange(unitPosition, targetDeployment))
                .min(Map.Entry.<Coordinate, Unit>comparingByValue(Comparator.comparing(Unit::hp))
                        .thenComparing(Map.Entry.comparingByKey(BY_Y_THEN_X)))
                .orElse(null);
        if (enemyInRange != null) {
            return Optional.empty();
        }

        Map<Coordinate, Integer> distances = distances(battle, unitPosition);
        Coordinate enemyToAttack = allEnemies.stream()
                .map(Map.Entry::getKey)
                .flatMap(Coordinate::surroundings)
                .filter(distances::containsKey)
                .min(Comparator.<Coordinate>comparingInt(distances::get).thenComparing(BY_Y_THEN_X))
                .orElse(null);
        if (enemyToAttack == null) {
            return Optional.empty();
        }

        Map<Coordinate, Integer> distancesFromTarget = distances(battle, enemyToAttack);
        int distanceAfterMove = distances.get(enemyToAttack) - 1;
        Coordinate moveTo = unitPosition.surroundings()
                .filter(c -> distancesFromTarget.getOrDefault(c, -1) == distanceAfterMove)
                .min(BY_Y_THEN_X)
                .orElse(null);
        if (moveTo == null) {
            return Optional.empty();
        }
        battle.map().setValue(moveTo, unit.unitKind().letter());
        battle.map().setValue(unitPosition, '.');
        battle.unitsDeployment().remove(unitPosition);
        battle.unitsDeployment().put(moveTo, unit);
        return Optional.of(moveTo);
    }

    private AttackResult attack(Battle battle, Unit unit, Coordinate unitPosition) {
        int damageGiven = 0;
        List<Unit> defeatedUnits = new ArrayList<>();
        Map.Entry<Coordinate, Unit> enemyInRange = allEnemies(battle, unit.unitKind())
                .stream()
                .filter(targetDeployment -> isInRange(unitPosition, targetDeployment))
                .min(Comparator.<Map.Entry<Coordinate, Unit>, Integer>comparing(c -> c.getValue().hp())
                        .thenComparing(Map.Entry::getKey, BY_Y_THEN_X))
                .orElse(null);
        if (enemyInRange == null) {
            return new AttackResult(0, List.of());
        }
        unit.increaseAttacksCounter();
        Unit enemy = enemyInRange.getValue();
        damageGiven += enemy.damage(unit.attack());
        if (enemy.hp() <= 0) {
            defeatedUnits.add(enemy);
            enemy.enemiesHpAndMomentOfDefeat(
                    allEnemies(battle, enemy.unitKind())
                            .stream()
                            .filter(e -> e.getKey().manhattanDistance(enemyInRange.getKey()) == 1)
                            .mapToInt(e -> e.getValue().hp())
                            .sum()
            );
            battle.unitsDeployment().remove(enemyInRange.getKey());
            battle.map().setValue(enemyInRange.getKey(), '.');
        }
        return new AttackResult(damageGiven, defeatedUnits);
    }

    private Map<Coordinate, Integer> distances(Battle battle, Coordinate start) {
        return GraphSearch.bfs(start, point -> point.surroundings()
                .filter(c -> battle.map().getValue(c).filter(cell -> cell == '.').isPresent())
                .toList());
    }

    private boolean isInRange(Coordinate location, Map.Entry<Coordinate, Unit> target) {
        return location.manhattanDistance(target.getKey()) == 1;
    }

    private List<Map.Entry<Coordinate, Unit>> allEnemies(Battle battle, UnitKind unitKind) {
        return battle.unitsDeployment()
                .entrySet()
                .stream()
                .filter(unitDeployment -> unitDeployment.getValue().unitKind() != unitKind)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public record Battle(CharGrid map, Map<Coordinate, Unit> unitsDeployment) {

        public static Battle parse(List<String> lines) {
            char[][] map = new char[lines.size()][lines.getFirst().length()];
            Map<Coordinate, Day15.Unit> unitsDeployment = new HashMap<>();
            for (int rowId = 0; rowId < lines.size(); rowId++) {
                char[] row = lines.get(rowId).toCharArray();
                for (int columnId = 0; columnId < row.length; columnId++) {
                    map[rowId][columnId] = row[columnId];
                    switch (row[columnId]) {
                        case 'E' -> unitsDeployment.put(
                                new Coordinate(columnId, rowId),
                                new Day15.Unit(Day15.UnitKind.ELF, 3, 200));
                        case 'G' -> unitsDeployment.put(
                                new Coordinate(columnId, rowId),
                                new Day15.Unit(Day15.UnitKind.GOBLIN, 3, 200));
                    }
                }
            }
            return new Day15.Battle(new CharGrid(map), unitsDeployment);
        }

        private Battle copy(Map<Coordinate, Unit> newDeployments) {
            if (newDeployments == null) {
                newDeployments = new HashMap<>();
                for (Map.Entry<Coordinate, Unit> entry : this.unitsDeployment().entrySet()) {
                    Coordinate c = entry.getKey();
                    Unit u = entry.getValue();
                    newDeployments.put(c, new Unit(u.unitKind(), u.attack(), u.hp()));
                }
            }
            return new Battle(map.copy(), newDeployments);
        }

        private Battle copyWithElvesEnhancement(int attackAdjustment) {
            Map<Coordinate, Unit> newDeployments = new HashMap<>();
            for (Map.Entry<Coordinate, Unit> entry : this.unitsDeployment().entrySet()) {
                Coordinate key = entry.getKey();
                Unit value = entry.getValue();
                if (value.unitKind() == UnitKind.GOBLIN) {
                    newDeployments.put(key, new Unit(value.unitKind(), value.attack(), value.hp()));
                } else {
                    newDeployments.put(key, new Unit(value.unitKind(), value.attack() + attackAdjustment, value.hp()));
                }
            }
            return this.copy(newDeployments);
        }

        public int sumHpOfRemainingUnits() {
            return unitsDeployment.values().stream().mapToInt(Unit::hp).sum();
        }
    }

    public static final class Unit {
        private final UnitKind unitKind;
        private final int attack;
        private int hp;
        private int attacks;
        private int enemiesHpAndMomentOfDefeat;

        public Unit(UnitKind unitKind, int attack, int hp) {
            this.unitKind = unitKind;
            this.attack = attack;
            this.hp = hp;
            this.attacks = 0;
            this.enemiesHpAndMomentOfDefeat = 0;
        }

        public UnitKind unitKind() {
            return unitKind;
        }

        public int attack() {
            return attack;
        }

        public int hp() {
            return hp;
        }

        public int damage(int damage) {
            hp -= damage;
            if (hp < 0)
                return damage + hp;
            return damage;
        }

        public void increaseAttacksCounter() {
            attacks++;
        }

        public void enemiesHpAndMomentOfDefeat(int enemiesHpAndMomentOfDefeat) {
            this.enemiesHpAndMomentOfDefeat = enemiesHpAndMomentOfDefeat;
        }
    }

    public enum UnitKind {
        ELF('E'), GOBLIN('G');
        private final char letter;

        UnitKind(char letter) {
            this.letter = letter;
        }

        public char letter() {
            return letter;
        }
    }

    public record AttackResult(int damageGiven, List<Unit> defeatedUnits) {

    }

    private record RoundResult(int roundMoves, int roundDamage, boolean roundCompleted, List<Unit> defeatedUnits) {
    }
}
