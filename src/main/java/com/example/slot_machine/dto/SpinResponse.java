package com.example.slot_machine.dto;

import com.example.slot_machine.domain.LineWin;
import com.example.slot_machine.domain.Symbol;

import java.math.BigDecimal;
import java.util.List;

public record SpinResponse (
        Symbol[][] matrix,
        List<LineWin> winningLines,
        BigDecimal totalWin,
        BigDecimal newBalance
){
}
