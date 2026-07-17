package com.example.slot_machine.service.impl;

import com.example.slot_machine.config.GameConfig;
import com.example.slot_machine.domain.LineWin;
import com.example.slot_machine.domain.SpinResult;
import com.example.slot_machine.domain.Symbol;
import com.example.slot_machine.service.SlotEngineService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class SlotEngineServiceImpl implements SlotEngineService {


    /**
     * Simulate one spin. For each of the 5 reels we pick a random stop index
     * and read 3 consecutive symbols of the shared strip, wrapping around the end.
     *
     * @param rnd source of randomness for the reel stops
     * @return the {@code ROWS x REELS} grid of symbols for this spin
     */
    @Override
    public Symbol[][] spin(Random rnd) {
        Symbol[][] matrix = new Symbol[GameConfig.ROWS][GameConfig.REELS];
        for (int reel = 0; reel < GameConfig.REELS; reel++) {
            int stop = rnd.nextInt(GameConfig.STRIP_SIZE);
            for (int row = 0; row < GameConfig.ROWS; row++) {
                int index = (stop + row) % GameConfig.STRIP_SIZE;
                matrix[row][reel] = GameConfig.REEL_STRIP.get(index);
            }
        }

        return matrix;
    }

    /**
     * Evaluate every payline on the given grid and total the winnings
     *
     * @param matrix the spun {@code ROWS x REELS} grid to score
     * @return the winning lines and the total payout for this grid
     */
    @Override
    public SpinResult evaluate(Symbol[][] matrix) {
        List<LineWin> wins = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (int line = 0; line < GameConfig.PAYLINES.length; line++) {
            int[] rowsPerLine = GameConfig.PAYLINES[line];
            Symbol[] lineSymbols = new Symbol[GameConfig.REELS];
            for (int reel = 0; reel < GameConfig.REELS; reel++) {
                lineSymbols[reel] = matrix[rowsPerLine[reel]][reel];
            }

            int lineId = line + 1;
            Optional<LineWin> lineWin = evaluateLine(lineId, lineSymbols);
            if (lineWin.isPresent()) {
                wins.add(lineWin.get());
                total = total.add(lineWin.get().payout());
            }
        }

        return new SpinResult(matrix, wins, total);
    }

    /**
     * Evaluates a single payline.
     *
     * Rules:
     *  - payline symbols are read from left to right
     *  - Wilds (W) are used to substitute the line-paying symbol
     *  - The paying symbol is the first non-wild symbol on the line. If the
     *  whole line is composed of Wilds, it counts as the highest value
     *  symbol (A)
     *  - We count how many symbols match consecutively from reel 0,
     *  stopping at the first mismatch
     *  - If the line has 3+ matching symbols, the multiplier is pulled from the
     *  payout table and added to the total score
     *  - Only the highest multiplier is paid
     *
     * @param lineId 1-based id of the payline being evaluated
     * @param line the symbols on this payline, one per reel
     * @return the win for this line, or empty if it does not pay
     */
    private Optional<LineWin> evaluateLine(int lineId, Symbol[] line) {
        Symbol paySymbol = firstNonWild(line).orElse(Symbol.A);

        int count = 0;
        for (Symbol s : line) {
            if (s == paySymbol || s == Symbol.W) {
                count++;
            } else {
                break;
            }
        }

        // No payout table (a non-paying symbol) or no entry for this match count
        // both mean the line does not pay.
        Map<Integer, BigDecimal> table = GameConfig.PAYOUTS.get(paySymbol);
        BigDecimal multiplier = table == null ? null : table.get(count);
        if (multiplier == null) {
            return Optional.empty();
        }

        BigDecimal payout = BigDecimal.valueOf(GameConfig.BET_PER_LINE).multiply(multiplier);
        return Optional.of(new LineWin(lineId, paySymbol, payout));
    }

    private Optional<Symbol> firstNonWild(Symbol[] line) {
        for (Symbol s : line) {
            if (s != Symbol.W) {
                return Optional.of(s);
            }
        }
        return Optional.empty();
    }
}
