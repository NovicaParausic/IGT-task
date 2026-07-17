package com.example.slot_machine.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SpinRequest (
        @NotNull @Positive BigDecimal betAmount
        ){
}
