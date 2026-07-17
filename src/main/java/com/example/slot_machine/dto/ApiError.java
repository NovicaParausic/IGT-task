package com.example.slot_machine.dto;

public record ApiError(
        int status,
        String error,
        String message
) {
}
