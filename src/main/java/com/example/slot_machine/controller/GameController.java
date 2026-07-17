package com.example.slot_machine.controller;

import com.example.slot_machine.domain.SpinOutcome;
import com.example.slot_machine.dto.BalanceResponse;
import com.example.slot_machine.dto.DepositRequest;
import com.example.slot_machine.dto.SpinRequest;
import com.example.slot_machine.dto.SpinResponse;
import com.example.slot_machine.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @GetMapping("/balance")
    public BalanceResponse getBalance() {
        return new BalanceResponse(gameService.getBalance());
    }

    @PostMapping("/deposit")
    public BalanceResponse deposit(@Valid @RequestBody DepositRequest req) {
        gameService.depositMoney(req.amount());
        return  new BalanceResponse(gameService.getBalance());
    }

    @PostMapping("/spin")
    public SpinResponse spin(@Valid @RequestBody SpinRequest req) {
        SpinOutcome outcome = gameService.play(req.betAmount());
        return new SpinResponse(
            outcome.spin().matrix(),
            outcome.spin().winningLines(),
            outcome.spin().totalWin(),
            outcome.newBalance());
    }

}
