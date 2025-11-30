package com.multibank.candleaggregation.service;

import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.entity.CandleId;
import com.multibank.candleaggregation.exception.CandleHistoryException;
import com.multibank.candleaggregation.exception.NoRecordsFoundException;
import com.multibank.candleaggregation.repository.CandleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

public class CandleHistoryServiceTest {

    @Mock
    private CandleRepository candleRepository;

    @InjectMocks
    private CandleHistoryService candleHistoryService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetHistorySuccess() {
        CandleEntity candle = new CandleEntity(
                new CandleId("BTC-USD", "1m", 1620000000),
                10, 15, 8, 12, 100
        );

        when(candleRepository.fetchCandleHistory("BTC-USD", "1m", 0, 2000000000))
                .thenReturn(List.of(candle));

        var response = candleHistoryService.getCandleHistory("BTC-USD", "1m", 0, 2000000000);

        assertEquals("ok", response.s());
        assertEquals(1, response.o().size());
        assertEquals(10.0, response.o().getFirst());
        assertEquals(1, response.c().size());
        assertEquals(12.0, response.c().getFirst());
        assertEquals(1, response.h().size());
        assertEquals(15.0, response.h().getFirst());
        assertEquals(1, response.l().size());
        assertEquals(8.0, response.l().getFirst());
        assertEquals(1, response.v().size());
        assertEquals(100, response.v().getFirst());
    }

    @Test
    void testEmptyResultThrowsNoRecordsFoundException() {
        when(candleRepository.fetchCandleHistory("BTC-USD", "1m", 0, 100))
                .thenReturn(List.of());

        assertThrows(NoRecordsFoundException.class, () ->
                candleHistoryService.getCandleHistory("BTC-USD", "1m", 0, 100)
        );
    }

    @Test
    void testExceptionThrowsErrorResponse() {

        when(candleRepository.fetchCandleHistory("BTC-USD", "1m", 0, 100))
                .thenThrow(new RuntimeException("DB failure"));

        assertThrows(CandleHistoryException.class, () ->
                candleHistoryService.getCandleHistory("BTC-USD", "1m", 0, 100)
        );
    }
}
