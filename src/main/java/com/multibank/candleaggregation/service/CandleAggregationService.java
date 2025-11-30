package com.multibank.candleaggregation.service;

import com.multibank.candleaggregation.enums.TimeInterval;
import com.multibank.candleaggregation.model.BidAskEvent;
import com.multibank.candleaggregation.model.Candle;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Service to aggregate event data into candlestick (OHLC) chart format
 */
@Slf4j
@Service
public class CandleAggregationService {

    private final Map<String, Map<TimeInterval, Map<Long, Candle>>> activeCandleMap = new ConcurrentHashMap<>();

    public Map<String, Map<TimeInterval, Map<Long, Candle>>> getActiveCandleMap() {
        return activeCandleMap;
    }

    public void aggregate(BidAskEvent event) {
        try {
            String symbol = event.symbol();
            long eventTimestamp = event.timestamp();
            double price = (event.bid() + event.ask()) / 2;

            log.debug("Perform aggregation for symbol: {} at timestamp: {}", symbol, eventTimestamp);

            for (TimeInterval timeInterval : TimeInterval.values()) {
                long timeIntervalBucket = timeInterval.bucket(eventTimestamp);
                activeCandleMap
                        .computeIfAbsent(symbol, s -> new ConcurrentHashMap<>())
                        .computeIfAbsent(timeInterval, t -> new ConcurrentSkipListMap<>())
                        .compute(timeIntervalBucket, (tb, candle) ->
                                (candle == null)
                                        ? new Candle(timeIntervalBucket, price, price, price, price, 1) //create new candle
                                        : updateCandle(candle, price)); //update existing candle
            }
        } catch (Exception e) {
            //swallow exception in order to not stop the real time ingestion service
            log.error("Exception while candle aggregation for event {}", event, e);
        }

    }

    /**
     * Update the existing candle for the new event
     *
     * @param candle
     * @param price
     * @return
     */
    protected Candle updateCandle(Candle candle, double price) {

        return new Candle(
                candle.time(),
                candle.open(),
                Math.max(price, candle.high()),
                Math.min(price, candle.low()),
                price,
                candle.volume() + 1
        );

    }
}
