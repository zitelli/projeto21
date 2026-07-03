package com.exemplo.controller;

import com.exemplo.service.StressService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StressController.class)
class StressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StressService stressService;

    @Test
    void shouldReturnStressResult() throws Exception {
        StressService.StressResult mockResult = new StressService.StressResult(
                123L, List.of("Thread 0: 1000 primos", "Thread 1: 1000 primos")
        );

        when(stressService.execute(1000, 1_000_000, 1_001_000)).thenReturn(mockResult);

        mockMvc.perform(get("/stress")
                        .param("threads", "1000")
                        .param("start", "1000000")
                        .param("end", "1001000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.elapsedMs").value(123))
                .andExpect(jsonPath("$.type").value("Leve (<=5000 threads)"))
                .andExpect(jsonPath("$.lastOutputs[0]").value("Thread 0: 1000 primos"));
    }
}