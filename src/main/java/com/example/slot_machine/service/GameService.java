package com.example.slot_machine.service;

import com.example.slot_machine.domain.SpinOutcome;
import com.example.slot_machine.domain.SpinResult;

import java.math.BigDecimal;

public interface GameService {

    SpinOutcome play(BigDecimal betAmount);

    void depositMoney(BigDecimal amount);

    BigDecimal getBalance();
}
