package com.multibank.candleaggregation.service;

import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.enums.Status;
import com.multibank.candleaggregation.exception.CandleHistoryException;
import com.multibank.candleaggregation.exception.NoRecordsFoundException;
import com.multibank.candleaggregation.model.CandleHistory;
import com.multibank.candleaggregation.repository.CandleRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class to fetch candle records from the database
 */
@Slf4j
@Service
@AllArgsConstructor
public class CandleHistoryService {

    CandleRepository candleRepository;

    public CandleHistory getCandleHistory(String symbol, String interval, long from, long to) {

        List<CandleEntity> candleHistory;

        try {
            candleHistory = candleRepository.fetchCandleHistory(symbol, interval, from, to);
        } catch (Exception ex) {
            log.error("Database error fetching candle history", ex);
            throw new CandleHistoryException(String.format("Database error: %s", ex.getMessage()));
        }

        if (candleHistory.isEmpty()) {
            throw new NoRecordsFoundException(String.format("No candles found for given symbol %s, interval %s, from %s, to %s", symbol, interval, from, to));
        }

        return new CandleHistory(Status.SUCCESS.getStatus(),
                candleHistory.stream().map(c -> c.getCandleId().getTimestamp()).toList(),
                candleHistory.stream().map(CandleEntity::getOpen).toList(),
                candleHistory.stream().map(CandleEntity::getHigh).toList(),
                candleHistory.stream().map(CandleEntity::getLow).toList(),
                candleHistory.stream().map(CandleEntity::getClose).toList(),
                candleHistory.stream().map(CandleEntity::getVolume).toList()
        );


    }


}
