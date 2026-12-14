package com.adventofcode.y2015;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.GraphSearch.NextNode;
import com.adventofcode.y2015.input.Input;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;

public class Day22 {


    private static final Effect SHIELD_EFFECT = new Effect(6, 7, 0, 0);
    private static final Effect POISON_EFFECT = new Effect(6, 0, 3, 0);
    private static final Effect RECHARGE_EFFECT = new Effect(5, 0, 0, 101);
    private static final List<Spell> SPELLS = List.of(
            new Spell("Magic Missile", 53, 4, 0, null),
            new Spell("Drain", 73, 2, 2, null),
            new Spell("Shield", 113, 0, 0, SHIELD_EFFECT),
            new Spell("Poison", 173, 0, 0, POISON_EFFECT),
            new Spell("Recharge", 229, 0, 0, RECHARGE_EFFECT)
    );

    private final Input.Stats bossStats;

    public Day22() throws IOException {
        bossStats = Input.day22();
    }

    long part1() {
        return checkAllGamesVariants(false);
    }

    long part2() {
        return checkAllGamesVariants(true);
    }

    private long checkAllGamesVariants(boolean loseOneHPOnPlayerTurn) {
        GameState initialState = new GameState(bossStats, new Input.Stats(50, 0, 0), 500, Map.of());
        return GraphSearch.dijkstra(new GameStateNode(initialState, true), node -> node.gameState().playerWon(),
                        node -> nextStates(node, loseOneHPOnPlayerTurn))
                .map(GraphSearch.SearchResult::cost)
                .orElse(0L);
    }

    private static List<NextNode<GameStateNode>> nextStates(GameStateNode node, boolean loseOneHPOnPlayerTurn) {
        GameState state = node.gameState();
        if (state.gameOver()) {
            return List.of();
        }
        if (!node.playerTurn()) {
            return List.of(new NextNode<>(new GameStateNode(state.performTurn(null, loseOneHPOnPlayerTurn), true), 0));
        }
        return state.possibleSpells().stream()
                .map(spell -> new NextNode<>(new GameStateNode(state.performTurn(spell, loseOneHPOnPlayerTurn), false),
                        spell.manaCost()))
                .toList();
    }

    private record GameStateNode(GameState gameState, boolean playerTurn) {
    }

    private record Effect(int turns, int armorBonus, int damage, int manaBonus) {
    }

    private record Spell(String name, int manaCost, int damage, int healing, Effect effect) {
    }

    private record GameState(
            Input.Stats bossStats,
            Input.Stats playerStats,
            int playerMana,
            Map<Effect, Integer> activeEffects
    ) {
        boolean gameOver() {
            return playerWon() || bossWon();
        }

        boolean playerWon() {
            return bossStats.hitPoints() <= 0 && playerStats.hitPoints() > 0;
        }

        boolean bossWon() {
            return bossStats.hitPoints() > 0 && playerStats.hitPoints() <= 0;
        }

        public List<Spell> possibleSpells() {
            int availableMana = playerMana + activeEffects.keySet().stream().mapToInt(Effect::manaBonus).sum();
            return SPELLS.stream()
                    .filter(spell -> spell.effect() == null || activeEffects.getOrDefault(spell.effect(), 0) <= 1)
                    .filter(entry -> entry.manaCost() <= availableMana)
                    .toList();
        }

        private GameState performTurn(Spell spell, boolean loseOneHPOnPlayerTurn) {
            if (spell != null) {
                List<Spell> possibleSpells = possibleSpells();
                if (possibleSpells.isEmpty()) {
                    return playerLose();
                }
                if (!possibleSpells.contains(spell)) {
                    throw new IllegalStateException("Spell: " + spell.name() + " can not be cast");
                }
            }
            if (gameOver()) return this;

            int bossHitPoints = bossStats.hitPoints();
            int playerHitPoints = playerStats.hitPoints();
            int playerMana = playerMana();
            Map<Effect, Integer> activeEffects = new HashMap<>(this.activeEffects);
            int playerArmor = activeEffects.containsKey(SHIELD_EFFECT) ? SHIELD_EFFECT.armorBonus : 0;

            //hard mode
            if (loseOneHPOnPlayerTurn && spell != null) {
                playerHitPoints--;
                if (playerHitPoints <= 0) {
                    return playerLose();
                }
            }

            //applying effects
            for (Map.Entry<Effect, Integer> effect : activeEffects.entrySet()) {
                effect.setValue(effect.getValue() - 1);
                playerMana += effect.getKey().manaBonus();
                bossHitPoints -= effect.getKey().damage();
            }
            activeEffects.entrySet().removeIf(entry -> entry.getValue() <= 0);
            if (bossHitPoints <= 0) {
                return playerWins(playerHitPoints, playerMana, activeEffects);
            }

            if (spell != null) {
                //casting spell
                playerMana -= spell.manaCost();
                bossHitPoints -= spell.damage();
                playerHitPoints += spell.healing();
                if (spell.effect() != null) {
                    activeEffects.put(spell.effect(), spell.effect().turns());
                }
            } else {
                //boss attacking
                playerHitPoints -= Math.max(1, bossStats.damage() - playerArmor);
            }
            return nextState(bossHitPoints, playerHitPoints, playerMana, activeEffects);
        }

        private @NonNull GameState nextState(int bossHitPoints, int playerHitPoints, int playerMana, Map<Effect, Integer> activeEffects) {
            return new GameState(
                    new Input.Stats(bossHitPoints, bossStats.damage(), bossStats.armor()),
                    new Input.Stats(playerHitPoints, playerStats.damage(), playerStats.armor()),
                    playerMana,
                    activeEffects
            );
        }

        private @NonNull GameState playerWins(int playerHitPoints, int playerMana, Map<Effect, Integer> activeEffects) {
            return nextState(0, playerHitPoints, playerMana, activeEffects);
        }

        private @NonNull GameState playerLose() {
            return nextState(bossStats.hitPoints(), 0, playerMana, activeEffects);
        }
    }
}