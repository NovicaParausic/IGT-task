package com.example.slot_machine.service.impl;

import com.example.slot_machine.config.GameConfig;
import com.example.slot_machine.domain.SpinOutcome;
import com.example.slot_machine.domain.SpinResult;
import com.example.slot_machine.domain.Symbol;
import com.example.slot_machine.exception.InsufficientFundsException;
import com.example.slot_machine.exception.InvalidBetException;
import com.example.slot_machine.service.GameService;
import com.example.slot_machine.service.SlotEngineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final SlotEngineService engine;
    private final Random rng;

    private final Object lock = new Object();
    private BigDecimal balance = BigDecimal.ZERO;

    @Override
    public SpinOutcome play(BigDecimal betAmount) {
        BigDecimal wager = BigDecimal.valueOf(GameConfig.TOTAL_WAGER);

        // RULE: client must bet exactly 5, reject anything else
        if (betAmount == null || wager.compareTo(betAmount) != 0) {
            throw new InvalidBetException("Bet must be exactly " + wager);
        }

        synchronized (lock) {
            if (balance.compareTo(wager) < 0) {
                throw new InsufficientFundsException("Not enough balance to place the bet");
            }

            Symbol[][] matrix = engine.spin(rng);
            SpinResult result = engine.evaluate(matrix);

            BigDecimal win = result.totalWin();
            balance = balance.subtract(wager).add(win);

            return new SpinOutcome(result, balance);
        }
    }

    @Override
    public void depositMoney(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        synchronized (lock) {
            balance = balance.add(amount);
        }
    }

    @Override
    public BigDecimal getBalance() {
        synchronized (lock) {
            return balance;
        }
    }
}
