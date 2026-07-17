package com.example.slot_machine.service.impl;

import com.example.slot_machine.domain.SpinOutcome;
import com.example.slot_machine.domain.SpinResult;
import com.example.slot_machine.domain.Symbol;
import com.example.slot_machine.exception.InsufficientFundsException;
import com.example.slot_machine.exception.InvalidBetException;
import com.example.slot_machine.service.SlotEngineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GameServiceImplTest {

    private GameServiceImpl gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(new SlotEngineServiceImpl(), new Random());
    }

    @Test
    void deposit_increasesBalance() {
        gameService.depositMoney(new BigDecimal("100"));
        assertThat(gameService.getBalance()).isEqualByComparingTo(new BigDecimal("100"));
    }


    @Test
    void deposit_rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> gameService.depositMoney(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void play_rejectsBetOtherThanFive() {
        assertThatThrownBy(() -> gameService.play(new BigDecimal("3")))
                .isInstanceOf(InvalidBetException.class);
        assertThatThrownBy(() -> gameService.play(new BigDecimal("7")))
                .isInstanceOf(InvalidBetException.class);
    }

    @Test
    void play_rejectsWhenBalanceTooLow() {
        // no deposit -> balance 0, cannot cover the wager of 5
        assertThatThrownBy(() -> gameService.play(new BigDecimal("5")))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void play_debitsWagerAndCreditsWin() {
        gameService.depositMoney(new BigDecimal("100.00"));

        SpinOutcome outcome = gameService.play(new BigDecimal("5"));

        BigDecimal expected = new BigDecimal("100.00")
                .subtract(new BigDecimal("5"))
                .add(outcome.spin().totalWin());

        assertThat(outcome.newBalance()).isEqualByComparingTo(expected);
        assertThat(gameService.getBalance()).isEqualByComparingTo(outcome.newBalance());
    }

    @Test
    void play_losingSpin_debitsWagerOnly() {

        SlotEngineService engine = mock(SlotEngineService.class);
        GameServiceImpl service = new GameServiceImpl(engine, new Random());
        service.depositMoney(new BigDecimal("100"));

        Symbol[][] grid = {
                {Symbol.A, Symbol.K, Symbol.Q, Symbol.K, Symbol.A},
                {Symbol.K, Symbol.Q, Symbol.A, Symbol.Q, Symbol.K},
                {Symbol.Q, Symbol.A, Symbol.K, Symbol.A, Symbol.Q}
        };
        when(engine.spin(any())).thenReturn(grid);
        when(engine.evaluate(any())).thenReturn(new SpinResult(grid, List.of(), BigDecimal.ZERO));

        SpinOutcome outcome = service.play(new BigDecimal("5"));

        assertThat(outcome.spin().totalWin()).isEqualByComparingTo("0");
        assertThat(outcome.newBalance()).isEqualByComparingTo("95");
        assertThat(service.getBalance()).isEqualByComparingTo("95");
    }

    @Test
    void play_acceptsFiveWithAnyScale() {
        gameService.depositMoney(new BigDecimal("100"));
        // "5.00" must be treated as 5 (compareTo, not equals)
        assertThat(gameService.play(new BigDecimal("5.00"))).isNotNull();
    }
}
