package com.multibank.candleaggregation.integrationtests;

import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.entity.CandleId;
import com.multibank.candleaggregation.repository.CandleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("integration-test")
@AutoConfigureMockMvc
public class CandleHistoryControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandleRepository candleRepository;

    @BeforeEach
    void setup() {
        candleRepository.deleteAll();

        CandleEntity candle1 = new CandleEntity(
                new CandleId("BTC-USD", "ONE_MINUTE", 1620000000L),
                29500.5,
                29510.0,
                29490.0,
                29505.0,
                10L
        );

        CandleEntity candle2 = new CandleEntity(
                new CandleId("BTC-USD", "ONE_MINUTE", 1620000060L),
                29501.0,
                29505.0,
                29500.0,
                29502.0,
                8L
        );

        candleRepository.saveAll(List.of(candle1, candle2));
    }

    @Test
    void testGetCandleHistory() throws Exception {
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
                .andExpect(jsonPath("$.l[1]").value(29500.0))
                .andExpect(jsonPath("$.c[1]").value(29502.0))
                .andExpect(jsonPath("$.v[1]").value(8));
    }

    static Stream<Arguments> invalidParameters() {
        return Stream.of(
                // Missing interval
                Arguments.of("BTC-USD", null, "1620000000", "1620000600", "Required request parameter 'interval'"),

                // Blank symbol
                Arguments.of("", "1m", "1620000000", "1620000600", "Symbol is required"),

                // Blank interval
                Arguments.of("BTC-USD", "", "1620000000", "1620000600", "Interval is required"),

                // Negative 'from'
                Arguments.of("BTC-USD", "1m", "-10", "1620000600", "'from' must be positive"),

                // Negative 'to'
                Arguments.of("BTC-USD", "1m", "1620000000", "-50", "'to' must be positive"),

                // from >= to
                Arguments.of("BTC-USD", "1m", "1620000600", "1620000000", "'from' must be < 'to'"),

                // invalid interval
                Arguments.of("BTC-USD", "ABC", "1620000000", "1620000600", "Unsupported interval: ABC")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidParameters")
    void whenInvalidOrMissingParameters_thenReturnsBadRequest(String symbol, String interval, String from, String to, String expectedMessage) throws Exception {
        var request = get("/history");

        if (symbol != null) request.param("symbol", symbol);
        if (interval != null) request.param("interval", interval);
        if (from != null) request.param("from", from);
        if (to != null) request.param("to", to);

        mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString(expectedMessage)));
    }

    @Test
    void testHistoryNotFound() throws Exception {
        mockMvc.perform(get("/history")
                        .param("symbol", "ETH-USD")
                        .param("interval", "1m")
                        .param("from", "1619999990")
                        .param("to", "1620000100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No candles found for given symbol ETH-USD, interval ONE_MINUTE, from 1619999990, to 1620000100"));
    }
}
