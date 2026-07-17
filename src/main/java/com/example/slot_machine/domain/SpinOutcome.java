package com.example.slot_machine.domain;

import java.math.BigDecimal;

public record SpinOutcome (
        SpinResult spin,
        BigDecimal newBalance
){
}
