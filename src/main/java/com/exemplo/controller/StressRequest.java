package com.exemplo.controller;

public record StressRequest(int threads, int rangeStart, int rangeEnd) {
    // Validação simples
    public StressRequest {
        if (threads <= 0) throw new IllegalArgumentException("threads deve ser positivo");
        if (rangeStart >= rangeEnd) throw new IllegalArgumentException("rangeStart deve ser menor que rangeEnd");
    }
}