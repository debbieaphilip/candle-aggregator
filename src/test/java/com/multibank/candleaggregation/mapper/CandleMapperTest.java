package com.multibank.candleaggregation.mapper;

import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.enums.TimeInterval;
import com.multibank.candleaggregation.model.Candle;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CandleMapperTest {
    private final CandleMapper mapper = Mappers.getMapper(CandleMapper.class);

    @Test
    void testMapping() {
        Candle candle = new Candle(1620000000L, 30000.0, 30100.0, 29950.0, 30050.0, 10L);

        CandleEntity entity = mapper.toEntity("BTC-USD", TimeInterval.ONE_MINUTE, candle);

        assertNotNull(entity);
        assertEquals("BTC-USD", entity.getCandleId().getSymbol());
        assertEquals("ONE_MINUTE", entity.getCandleId().getTimeInterval());
        assertEquals(1620000000L, entity.getCandleId().getTimestamp());
        assertEquals(30000.0, entity.getOpen());
        assertEquals(30100.0, entity.getHigh());
        assertEquals(29950.0, entity.getLow());
        assertEquals(30050.0, entity.getClose());
        assertEquals(10L, entity.getVolume());
    }
}
