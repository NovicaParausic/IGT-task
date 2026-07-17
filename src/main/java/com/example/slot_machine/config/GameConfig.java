package com.example.slot_machine.config;

import com.example.slot_machine.domain.Symbol;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class GameConfig {

    private GameConfig() {}

    public static final int REELS = 5;

    public static final int ROWS = 3;

    public static final int BET_PER_LINE = 1;

    public static final List<Symbol> REEL_STRIP = List.of(
            Symbol.Q,
            Symbol.A,
            Symbol.K,
            Symbol.W,
            Symbol.W,
            Symbol.A,
            Symbol.Q,
            Symbol.K,
            Symbol.K,
            Symbol.W
    );

    public static final int STRIP_SIZE = REEL_STRIP.size();

    public static final int[][] PAYLINES = {
            {0, 0, 0, 0, 0},
            {1, 1, 1, 1, 1},
            {2, 2, 2, 2, 2},
            {0, 1, 2, 1, 0},
            {2, 1, 0, 1, 2}
    };

    // Derived: you bet BET_PER_LINE on every payline, so the total wager is
    // BET_PER_LINE * (number of paylines). Keeping it computed means adding a
    // payline can never leave a stale hardcoded wager behind.
    public static final int TOTAL_WAGER = BET_PER_LINE * PAYLINES.length;

    public static final Map<Symbol, Map<Integer, BigDecimal>> PAYOUTS = Map.of(
            Symbol.A, Map.of(5, new BigDecimal("10"), 4, new BigDecimal("5"), 3, new BigDecimal("2")),
            Symbol.K, Map.of(5, new BigDecimal("5"), 4, new BigDecimal("3"), 3, new BigDecimal("1")),
            Symbol.Q, Map.of(5, new BigDecimal("2"), 4, new BigDecimal("1"), 3, new BigDecimal("0.5"))
    );
}
