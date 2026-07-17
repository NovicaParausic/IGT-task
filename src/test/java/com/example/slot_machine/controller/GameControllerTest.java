package com.example.slot_machine.controller;

import com.example.slot_machine.domain.SpinOutcome;
import com.example.slot_machine.domain.SpinResult;
import com.example.slot_machine.domain.Symbol;
import com.example.slot_machine.exception.InvalidBetException;
import com.example.slot_machine.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void spin_withNegativeBet_returns400_andNeverCallsService() throws Exception {
        // fails @Positive bean validation before reaching the service
        mockMvc.perform(post("/api/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"betAmount\": -5}"))
                .andExpect(status().isBadRequest());

        verify(gameService, never()).play(any());
    }

    @Test
    void spin_withMissingBet_returns400() throws Exception {
        // fails @NotNull bean validation
        mockMvc.perform(post("/api/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(gameService, never()).play(any());
    }

    @Test
    void spin_withDisallowedBetAmount_returns400() throws Exception {
        // passes bean validation, rejected by the business rule (bet must be 5)
        when(gameService.play(any())).thenThrow(new InvalidBetException("bet must be 5"));

        mockMvc.perform(post("/api/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"betAmount\": 3}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void spin_withValidBet_returns200() throws Exception {
        Symbol[][] grid = {
                {Symbol.A, Symbol.A, Symbol.A, Symbol.A, Symbol.A},
                {Symbol.K, Symbol.K, Symbol.K, Symbol.K, Symbol.K},
                {Symbol.Q, Symbol.Q, Symbol.Q, Symbol.Q, Symbol.Q}
        };
        SpinOutcome outcome = new SpinOutcome(
                new SpinResult(grid, List.of(), BigDecimal.ZERO),
                new BigDecimal("95"));
        when(gameService.play(any())).thenReturn(outcome);

        mockMvc.perform(post("/api/spin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"betAmount\": 5}"))
                .andExpect(status().isOk());
    }

    @Test
    void balance_returnsCurrentBalance() throws Exception {
        when(gameService.getBalance()).thenReturn(new BigDecimal("100.00"));

        mockMvc.perform(get("/api/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    void deposit_withValidAmount_returns200_andNewBalance() throws Exception {
        when(gameService.getBalance()).thenReturn(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 100.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100.00));

        // the parsed amount is delegated to the service (compareTo avoids scale pitfalls)
        verify(gameService).depositMoney(argThat(v -> v.compareTo(new BigDecimal("100")) == 0));
    }

    @Test
    void deposit_withNegativeAmount_returns400_andNeverCallsService() throws Exception {
        // fails @Positive bean validation before reaching the service
        mockMvc.perform(post("/api/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": -5}"))
                .andExpect(status().isBadRequest());

        verify(gameService, never()).depositMoney(any());
    }
}
