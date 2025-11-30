package com.multibank.candleaggregation.service;

import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.mapper.CandleMapper;
import com.multibank.candleaggregation.repository.CandleRepository;
import jakarta.annotation.PreDestroy;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Scheduler service to persist active candles with expired time intervals to the database and
 * clear from in-memory map
 */
@Slf4j
@Service
@AllArgsConstructor
public class CandleCompletionService {
    private final CandleAggregationService candleAggregationService;
    private final CandleRepository candleRepository;
    private final CandleMapper candleMapper;

    //use single-threaded scheduled executor to ensure only one completion task runs at a time, avoiding conflicts and subtle race conditions
    private final ExecutorService virtualThreadExecutorService =
            Executors.newSingleThreadExecutor(Thread.ofVirtual().factory());

    @Scheduled(fixedRate = 1000)
    public void runCompletionJob() {
        virtualThreadExecutorService.submit(this::completeAndPersistExpiredIntervalCandles);
    }

    public void completeAndPersistExpiredIntervalCandles() {

        log.debug("Running scheduled candle completion service");
        try {
            long now = System.currentTimeMillis() / 1000;
            List<CandleEntity> candleBatch = new ArrayList<>();

            var activeCandleMap = candleAggregationService.getActiveCandleMap();
            log.debug("No. of active candles: {}", activeCandleMap.size());

            activeCandleMap.forEach((symbol, timeIntervalCandleMap) -> {
                timeIntervalCandleMap.forEach((timeInterval, candleMap) -> {
                    List<Long> timeBuckets = List.copyOf(candleMap.keySet());
                    for (Long time : timeBuckets) {
                        var timeBucketEnd = time + timeInterval.getSeconds();
                        if (timeBucketEnd < now) {
                            //remove entry from activeCandleMap
                            var candle = candleMap.remove(time);
                            //add to batch that will be sent to database
                            if (candle != null)
                                candleBatch.add(candleMapper.toEntity(symbol, timeInterval, candle));
                        }
                    }
                });
            });

            //save batch in database
            if (!candleBatch.isEmpty())
                saveCandlesToDatabase(candleBatch);

            else log.debug("No candles to be closed");
        } catch (Exception e) {
            log.error("Error in candle completion service: ", e);
        }

    }

    protected void saveCandlesToDatabase(List<CandleEntity> candleEntityList) {
        log.info("Persisting candles of batch size {}", candleEntityList.size());
        candleRepository.saveAll(candleEntityList);

    }

    /**
     * Ensure all existing active candles are closed in the event of a shutdown
     */
    @PreDestroy
    public void shutdown() throws InterruptedException {
        log.info("Closing all existing active candles");
        completeAndPersistExpiredIntervalCandles();
        log.info("Shutting down VirtualThreadExecutorService...");
        virtualThreadExecutorService.shutdown();
        if (!virtualThreadExecutorService.awaitTermination(5, TimeUnit.SECONDS)) {
            log.warn("Virtual thread executor did not terminate in time, forcing shutdown");
            virtualThreadExecutorService.shutdownNow();
        }
    }
}
