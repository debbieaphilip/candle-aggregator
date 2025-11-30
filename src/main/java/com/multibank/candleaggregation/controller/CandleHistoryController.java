package com.multibank.candleaggregation.controller;

import com.multibank.candleaggregation.enums.TimeInterval;
import com.multibank.candleaggregation.exception.BadRequestException;
import com.multibank.candleaggregation.model.CandleHistory;
import com.multibank.candleaggregation.service.CandleHistoryService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for REST API endpoint to fetch persisted candles
 */
@Slf4j
@RestController
@AllArgsConstructor
@Validated
public class CandleHistoryController {

    private CandleHistoryService candleHistoryService;

    @GetMapping("/history")
    public ResponseEntity<CandleHistory> getCandleHistory(@RequestParam @NotBlank(message = "Symbol is required") String symbol,
                                                          @RequestParam @NotBlank(message = "Interval is required") String interval,
                                                          @RequestParam @Min(value = 1, message = "'from' must be positive UNIX seconds") long from,
                                                          @RequestParam @Min(value = 1, message = "'to' must be positive UNIX seconds") long to) {

        log.info("REST API /history called with symbol={}, interval={}, from={}, to={}",
                symbol, interval, from, to);

        if (from > to)
            throw new BadRequestException("'from' must be < 'to'");

        TimeInterval intervalEnum = TimeInterval.fromString(interval);

        return ResponseEntity.ok(candleHistoryService.getCandleHistory(symbol, intervalEnum.name(), from, to));
    }

}
