package com.exemplo.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

@Service
public class StressService {

    public record StressResult(long elapsedMs, List<String> threadOutputs) {
        // Record simples para armazenar o resultado
    }

    public StressResult execute(int numThreads, int rangeStart, int rangeEnd) {
        // Usamos SequencedCollection: uma lista que permite acesso sequencial melhorado
        List<String> outputs = new ArrayList<>(); // ArrayList agora implementa SequencedCollection

        long startTime = System.nanoTime();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, numThreads).forEach(i -> {
                executor.submit(() -> {
                    long primes = countPrimesInRange(rangeStart, rangeEnd);
                    String msg = String.format("Virtual thread %d encontrou %d primos", i, primes);
                    synchronized (outputs) {
                        outputs.add(msg);
                    }
                    if (i % 1000 == 0) {
                        System.out.println(msg);
                    }
                });
            });
        }

        long elapsed = System.nanoTime() - startTime;
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(elapsed);

        // Demonstração de SequencedCollection: pegar os últimos 5 resultados (reversed)
        List<String> lastOutputs;
        if (outputs.size() > 5) {
            // reversed() retorna uma view em ordem inversa
            lastOutputs = new ArrayList<>(outputs.reversed().subList(0, 5));
        } else {
            lastOutputs = new ArrayList<>(outputs.reversed());
        }

        return new StressResult(elapsedMs, lastOutputs);
    }

    private long countPrimesInRange(int start, int end) {
        long count = 0;
        for (int n = start; n <= end; n++) {
            if (isPrime(n)) count++;
        }
        return count;
    }

    private boolean isPrime(int n) {
        if (n <= 1) return false;
        for (int i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) return false;
        }
        return true;
    }
}