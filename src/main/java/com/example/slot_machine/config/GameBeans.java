package com.example.slot_machine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;

@Configuration
public class GameBeans {

    @Bean
    Random rng() {
        return new java.security.SecureRandom();
    }
}
