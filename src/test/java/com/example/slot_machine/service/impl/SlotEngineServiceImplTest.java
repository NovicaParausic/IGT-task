package com.example.slot_machine.service.impl;

import com.example.slot_machine.config.GameConfig;
import com.example.slot_machine.domain.LineWin;
import com.example.slot_machine.domain.SpinResult;
import com.example.slot_machine.domain.Symbol;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Random;

import static com.example.slot_machine.domain.Symbol.*;
import static org.assertj.core.api.Assertions.assertThat;

public class SlotEngineServiceImplTest {

    private final SlotEngineServiceImpl engine = new SlotEngineServiceImpl();

    @Test
    @DisplayName("Scenario A: [K, K, K, Q, A] on line 1 -> K 3 of a kind pays 1")
    void scenarioA_pureWin() {
        Symbol[][] matrix = {
                {K, K, K, Q, A},
                {Q, A, Q, A, Q},
                {A, Q, A, Q, A}
        };

        SpinResult result = engine.evaluate(matrix);

        assertThat(result.winningLines()).hasSize(1);
        LineWin win = result.winningLines().get(0);
        assertThat(win.lineId()).isEqualTo(1);
        assertThat(win.winningSymbol()).isEqualTo(K);
        assertThat(win.payout()).isEqualByComparingTo(new BigDecimal(1));
        assertThat(result.totalWin()).isEqualByComparingTo(new BigDecimal(1));
    }

    @Test
    @DisplayName("Scenario B: [A, W, A, A, Q] -> Wild substitutes, A 4 of a kind")
    void scenarioB_wildSubstution() {
        Symbol[][] matrix = {
                {Q, A, Q, A, Q},
                {A, Q, A, Q, A},
                {A, W, A, A, Q},
        };

        SpinResult result = engine.evaluate(matrix);

        assertThat(result.winningLines()).hasSize(1);
        LineWin win = result.winningLines().get(0);
        assertThat(win.lineId()).isEqualTo(3);
        assertThat(win.winningSymbol()).isEqualTo(A);
        assertThat(win.payout()).isEqualByComparingTo(new BigDecimal("5"));
        assertThat(result.totalWin()).isEqualByComparingTo(new BigDecimal("5"));
    }

    @Test
    @DisplayName("Scenario C: line 4 (V-shape) all Wilds -> paid as A 5-of-a-kind, 10")
    void scenarioC_mixedWilds() {
        // Line 4 = (0,0),(1,1),(2,2),(1,3),(0,4) — all set to W below
        Symbol[][] matrix = {
                {W, Q, K, Q, W},
                {Q, W, K, W, Q},
                {Q, K, W, Q, Q},
        };

        SpinResult result = engine.evaluate(matrix);

        assertThat(result.winningLines()).hasSize(1);
        LineWin win = result.winningLines().get(0);
        assertThat(win.lineId()).isEqualTo(4);
        assertThat(win.winningSymbol()).isEqualTo(A);
        assertThat(win.payout()).isEqualByComparingTo(new BigDecimal("10"));
        assertThat(result.totalWin()).isEqualByComparingTo(new BigDecimal("10"));
    }

    @Test
    void spin_wrapsAroundStripEnd() {
        Random rnd = new Random() {
            @Override public int nextInt(int bound) { return 9; } // every reel stops at index 9
        };
        Symbol[][] grid = engine.spin(rnd);
        // strip[9,0,1] = W, Q, A  → same for all 5 reels
        for (int reel = 0; reel < GameConfig.REELS; reel++) {
            assertThat(grid[0][reel]).isEqualTo(Symbol.W);
            assertThat(grid[1][reel]).isEqualTo(Symbol.Q);
            assertThat(grid[2][reel]).isEqualTo(Symbol.A);
        }
    }
}
