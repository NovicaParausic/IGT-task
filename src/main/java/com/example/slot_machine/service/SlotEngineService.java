package com.example.slot_machine.service;

import com.example.slot_machine.domain.SpinResult;
import com.example.slot_machine.domain.Symbol;

import java.util.Random;

public interface SlotEngineService {

    Symbol[][] spin(Random rnd);

    SpinResult evaluate(Symbol[][] matrix);
}
