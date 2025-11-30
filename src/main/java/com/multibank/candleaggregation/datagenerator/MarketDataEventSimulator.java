package com.multibank.candleaggregation.datagenerator;

import com.multibank.candleaggregation.eventprocessor.EventProcessor;
import com.multibank.candleaggregation.model.BidAskEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Scheduler to generate simulated stream of market data events
 */
@Slf4j
@Component
public class MarketDataEventSimulator {

    @Autowired
    private EventProcessor processor;

    List<String> symbolList = Arrays.asList("ETH-USD", "BTC-USD", "SOL-USD", "ADA-USD", "XRP-USD", "DOT-USD", "LTC-USD", "BCH-USD", "AVAX-USD");

    @Scheduled(fixedRate = 1000)
    public void generate() {
        try {
            long ts = System.currentTimeMillis() / 1000;
            double price = 30000 + Math.random() * 100;

            Random rand = new Random();
            int min = 0;
            int max = symbolList.size() - 1;
            int num = rand.nextInt((max - min) + 1) + min;

            processor.onEvent(new BidAskEvent(symbolList.get(num), price - 1, price + 1, ts));
        } catch (Exception e) {
            log.error("Exception while trying to generate simulated event : ", e);
        }

    }
}
