package com.multibank.candleaggregation.controller;

import com.multibank.candleaggregation.model.CandleHistory;
import com.multibank.candleaggregation.service.CandleHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CandleHistoryControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CandleHistoryService candleHistoryService;


    @Test
    void testGetHistory() throws Exception {
        CandleHistory history = new CandleHistory(
                "ok",
                List.of(1620000000L, 1620000060L),
                List.of(29500.5, 29501.0),
                List.of(29510.0, 29505.0),
                List.of(29490.0, 29490.0),
                List.of(29505.0, 29502.0),
                List.of(10L, 8L)
        );

        when(candleHistoryService.getCandleHistory(
                eq("BTC-USD"), eq("ONE_MINUTE"), eq(1620000000L), eq(1620000600L)))
                .thenReturn(history);

        mockMvc.perform(get("/history")
                        .param("symbol", "BTC-USD")
                        .param("interval", "1m")
                        .param("from", "1620000000")
                        .param("to", "1620000600")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.s").value("ok"))
                .andExpect(jsonPath("$.t[0]").value(1620000000))
                .andExpect(jsonPath("$.o[0]").value(29500.5))
                .andExpect(jsonPath("$.h[0]").value(29510.0))
                .andExpect(jsonPath("$.l[0]").value(29490.0))
                .andExpect(jsonPath("$.c[0]").value(29505.0))
                .andExpect(jsonPath("$.v[0]").value(10))
                .andExpect(jsonPath("$.t[1]").value(1620000060))
                .andExpect(jsonPath("$.o[1]").value(29501.0))
                .andExpect(jsonPath("$.h[1]").value(29505.0))
                .andExpect(jsonPath("$.l[1]").value(29490.0))
                .andExpect(jsonPath("$.c[1]").value(29502.0))
                .andExpect(jsonPath("$.v[1]").value(8));
    }
}
