package com.multibank.candleaggregation.mapper;


import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.enums.TimeInterval;
import com.multibank.candleaggregation.model.Candle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public abstract class CandleMapper {

    @Mapping(target = "candleId", expression = "java(new CandleId(symbol, timeInterval.name(), candle.time()))")
    public abstract CandleEntity toEntity(String symbol, TimeInterval timeInterval, Candle candle);

}
