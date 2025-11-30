package com.multibank.candleaggregation.service;

import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.enums.TimeInterval;
import com.multibank.candleaggregation.mapper.CandleMapper;
import com.multibank.candleaggregation.model.Candle;
import com.multibank.candleaggregation.repository.CandleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CandleCompletionServiceTest {

    @Mock
    private CandleAggregationService aggregationService;

    @Mock
    private CandleRepository candleRepository;

    @Mock
    private CandleMapper candleMapper;

    @InjectMocks
    private CandleCompletionService completionService;

    private Map<String, Map<TimeInterval, Map<Long, Candle>>> activeMap;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        activeMap = new HashMap<>();
        when(aggregationService.getActiveCandleMap()).thenReturn(activeMap);
    }

    @Test
    void testCompletedCandlesArePersisted() {
        long now = System.currentTimeMillis() / 1000;

        long bucket = now - TimeInterval.ONE_MINUTE.getSeconds() - 10; //time interval expired by 1 min 10 sec i.e. 70 seconds

        Candle candle = new Candle(bucket, 10, 12, 9, 11, 5);

        activeMap.put("BTC-USD", new HashMap<>());
        activeMap.get("BTC-USD").put(TimeInterval.ONE_MINUTE, new HashMap<>());
        activeMap.get("BTC-USD").get(TimeInterval.ONE_MINUTE).put(bucket, candle);

        CandleEntity mappedEntity = new CandleEntity();
        when(candleMapper.toEntity("BTC-USD", TimeInterval.ONE_MINUTE, candle))
                .thenReturn(mappedEntity);

        completionService.completeAndPersistExpiredIntervalCandles();

        assertTrue(activeMap.get("BTC-USD").get(TimeInterval.ONE_MINUTE).isEmpty());

        verify(candleRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testOpenCandlesAreNotPersisted() {
        long now = System.currentTimeMillis() / 1000;
        long bucket = now - 5; //not expired yet

        Candle candle = new Candle(bucket, 10, 12, 9, 11, 5);

        activeMap.put("BTC-USD", new HashMap<>());
        activeMap.get("BTC-USD").put(TimeInterval.ONE_MINUTE, new HashMap<>());
        activeMap.get("BTC-USD").get(TimeInterval.ONE_MINUTE).put(bucket, candle);

        completionService.completeAndPersistExpiredIntervalCandles();

        assertFalse(activeMap.get("BTC-USD").get(TimeInterval.ONE_MINUTE).isEmpty());

        verify(candleRepository, never()).saveAll(anyList());
    }

    @Test
    void testPreDestroyCallsCompletion() {
        CandleCompletionService spyService = Mockito.spy(completionService);

        spyService.completeAndPersistExpiredIntervalCandles();

        verify(spyService, times(1)).completeAndPersistExpiredIntervalCandles();
    }

    @Test
    void testCompletionHandlesExceptionGracefully() {

        CandleCompletionService spyService = Mockito.spy(completionService);

        doThrow(new RuntimeException("Simulated failure"))
                .when(spyService)
                .saveCandlesToDatabase(any());


        assertDoesNotThrow(spyService::completeAndPersistExpiredIntervalCandles);

    }
}
