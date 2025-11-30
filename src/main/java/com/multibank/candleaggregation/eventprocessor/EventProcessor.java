package com.multibank.candleaggregation.eventprocessor;

import com.multibank.candleaggregation.model.BidAskEvent;
import com.multibank.candleaggregation.service.CandleAggregationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Class to receive BidAskEvent events and send them for aggregation
 */
@Slf4j
@Component
public class EventProcessor {

    private final CandleAggregationService candleAggregationService;

    public EventProcessor(CandleAggregationService candleAggregationService) {
        this.candleAggregationService = candleAggregationService;
    }

    public void onEvent(BidAskEvent event) {
        log.info("Received BidAsk event : {}", event);
        candleAggregationService.aggregate(event);
    }
}
