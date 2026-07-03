package com.exemplo.controller;

import com.exemplo.service.StressService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/stress")
public class StressController {

    private final StressService stressService;

    public StressController(StressService stressService) {
        this.stressService = stressService;
    }

    @GetMapping
    public Map<String, Object> runStress(
            @RequestParam(defaultValue = "1000") int threads,
            @RequestParam(defaultValue = "1000000") int start,
            @RequestParam(defaultValue = "1001000") int end) {

        StressRequest request = new StressRequest(threads, start, end);

        // Pattern Matching for Switch
        String typeDescription = switch (request) {
            case StressRequest r when r.threads() > 5000 -> "Pesado (>5000 threads)";
            case StressRequest r when r.threads() <= 5000 -> "Leve (<=5000 threads)";
            default -> "Desconhecido";
        };

        // Record Patterns
        if (request instanceof StressRequest(int t, int s, int e)) {
            System.out.printf("Record desestruturado: threads=%d, start=%d, end=%d%n", t, s, e);
        }

        StressService.StressResult result = stressService.execute(threads, start, end);

        return Map.of(
                "type", typeDescription,
                "elapsedMs", result.elapsedMs(),
                "lastOutputs", result.threadOutputs()
        );
    }
}