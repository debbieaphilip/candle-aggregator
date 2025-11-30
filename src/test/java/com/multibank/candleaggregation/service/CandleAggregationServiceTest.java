package com.multibank.candleaggregation.service;

import com.multibank.candleaggregation.enums.TimeInterval;
import com.multibank.candleaggregation.model.BidAskEvent;
import com.multibank.candleaggregation.model.Candle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class CandleAggregationServiceTest {

    private CandleAggregationService aggregationService;

    @BeforeEach
    void setup() {
        aggregationService = new CandleAggregationService();
    }

    @Test
    void testAggregateSingleEvent() {
        BidAskEvent event = new BidAskEvent("BTC-USD", 30000, 30010, 1620000000L);

        aggregationService.aggregate(event);

        Map<String, Map<TimeInterval, Map<Long, Candle>>> map = aggregationService.getActiveCandleMap();
        assertTrue(map.containsKey("BTC-USD"));

        Map<TimeInterval, Map<Long, Candle>> intervalMap = map.get("BTC-USD");
        assertTrue(intervalMap.keySet().containsAll(List.of(TimeInterval.values())));

        Map<Long, Candle> candleMap = intervalMap.get(TimeInterval.ONE_MINUTE);
        Candle candle = candleMap.get(1620000000L);

        assertEquals(1620000000L, candle.time());
        assertEquals(30005.0, candle.open());
        assertEquals(30005.0, candle.close());
        assertEquals(30005.0, candle.low());
        assertEquals(30005.0, candle.high());
        assertEquals(1, candle.volume());
    }

    @Test
    void testAggregateMultipleEvents() {
        BidAskEvent event = new BidAskEvent("BTC-USD", 30000, 30010, 1620000000L);

        aggregationService.aggregate(event);

        Map<String, Map<TimeInterval, Map<Long, Candle>>> map = aggregationService.getActiveCandleMap();
        assertTrue(map.containsKey("BTC-USD"));

        Map<TimeInterval, Map<Long, Candle>> intervalMap = map.get("BTC-USD");
        assertTrue(intervalMap.keySet().containsAll(List.of(TimeInterval.values())));

        Map<Long, Candle> oneMinCandleMap = intervalMap.get(TimeInterval.ONE_MINUTE);
        assertEquals(1, oneMinCandleMap.size());

        Candle candle = oneMinCandleMap.get(1620000000L);

        assertEquals(1620000000L, candle.time());
        assertEquals(30005.0, candle.open());
        assertEquals(30005.0, candle.close());
        assertEquals(30005.0, candle.low());
        assertEquals(30005.0, candle.high());
        assertEquals(1, candle.volume());

        Map<Long, Candle> fiveMinCandleMap = intervalMap.get(TimeInterval.FIVE_MINUTE);
        assertEquals(1, fiveMinCandleMap.size());

        Candle fiveMinCandle = fiveMinCandleMap.get(1620000000L);

        assertEquals(1620000000L, fiveMinCandle.time());
        assertEquals(30005.0, fiveMinCandle.open());
        assertEquals(30005.0, fiveMinCandle.close());
        assertEquals(30005.0, fiveMinCandle.low());
        assertEquals(30005.0, fiveMinCandle.high());
        assertEquals(1, fiveMinCandle.volume());

        BidAskEvent nextEvent = new BidAskEvent("BTC-USD", 30100, 30110, 1620000060L);
        aggregationService.aggregate(nextEvent);
        map = aggregationService.getActiveCandleMap();
        intervalMap = map.get("BTC-USD");

        assertEquals(2, intervalMap.get(TimeInterval.FIVE_SECOND).size());
        assertEquals(2, intervalMap.get(TimeInterval.FIFTEEN_SECOND).size());
        assertEquals(2, intervalMap.get(TimeInterval.THIRTY_SECOND).size());
        assertEquals(2, intervalMap.get(TimeInterval.ONE_MINUTE).size());
        assertEquals(1, intervalMap.get(TimeInterval.FIVE_MINUTE).size());
        assertEquals(1, intervalMap.get(TimeInterval.FIFTEEN_MINUTE).size());
        assertEquals(1, intervalMap.get(TimeInterval.THIRTY_MINUTE).size());
        assertEquals(1, intervalMap.get(TimeInterval.ONE_HOUR).size());

        oneMinCandleMap = intervalMap.get(TimeInterval.ONE_MINUTE);
        Candle candle1 = oneMinCandleMap.get(1620000000L);
        Candle candle2 = oneMinCandleMap.get(1620000060L);

        // assert candle1 remains the same as candle generated with first event
        assertEquals(candle1, candle);
        // assert new values for new candle generated for the second event
        assertEquals(30105.0, candle2.open());
        assertEquals(30105.0, candle2.close());
        assertEquals(30105.0, candle2.low());
        assertEquals(30105.0, candle2.high());
        assertEquals(1, candle2.volume());

        fiveMinCandleMap = intervalMap.get(TimeInterval.FIVE_MINUTE);
        //no new candle generated
        assertEquals(1, fiveMinCandleMap.size());

        fiveMinCandle = fiveMinCandleMap.get(1620000000L);

        //assert the existing candle has been updated with the second event
        assertEquals(1620000000L, fiveMinCandle.time());
        assertEquals(30005.0, fiveMinCandle.open()); //same as the original candle
        assertEquals(30105.0, fiveMinCandle.close()); //updated with new value
        assertEquals(30005.0, fiveMinCandle.low()); //lower of the original, new values
        assertEquals(30105.0, fiveMinCandle.high()); //higher of the original, new values
        assertEquals(2, fiveMinCandle.volume()); //volume incremented

    }

    @Test
    void testAggregateHandlesExceptionGracefully() {

        CandleAggregationService spyService = Mockito.spy(new CandleAggregationService());

        doThrow(new RuntimeException("Simulated failure"))
                .when(spyService)
                .updateCandle(any(), anyDouble());

        long ts = 1620000000;
        BidAskEvent event1 = new BidAskEvent("BTC-USD", 2000, 2010, ts);
        BidAskEvent event2 = new BidAskEvent("BTC-USD", 2000, 2015, ts + 30);

        assertDoesNotThrow(() -> spyService.aggregate(event1));
        assertDoesNotThrow(() -> spyService.aggregate(event2));

        var symbolMap = spyService.getActiveCandleMap().get("BTC-USD");
        assertNotNull(symbolMap, "Symbol map should be created");

        var intervalMap = symbolMap.get(TimeInterval.ONE_MINUTE);
        assertNotNull(intervalMap, "Interval map should be created");

        long bucket = TimeInterval.ONE_MINUTE.bucket(ts);
        Candle candle = intervalMap.get(bucket);

        assertNotNull(candle, "Initial candle should still be created even if update fails");

        assertEquals(2005, candle.open());
        assertEquals(2005, candle.high());
        assertEquals(2005, candle.low());
        assertEquals(2005, candle.close());
    }


}
