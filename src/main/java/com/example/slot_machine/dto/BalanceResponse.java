package com.example.slot_machine.dto;

import java.math.BigDecimal;

public record BalanceResponse (
        BigDecimal balance
){
}
