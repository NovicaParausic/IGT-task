package com.example.slot_machine.domain;

import java.math.BigDecimal;

public record LineWin (
        int lineId,
        Symbol winningSymbol,
        BigDecimal payout
) {
}
