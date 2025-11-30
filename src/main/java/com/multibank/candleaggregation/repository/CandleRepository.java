package com.multibank.candleaggregation.repository;

import com.multibank.candleaggregation.entity.CandleEntity;
import com.multibank.candleaggregation.entity.CandleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandleRepository extends JpaRepository<CandleEntity, CandleId> {

    @Query("""
            SELECT c FROM CandleEntity c 
            WHERE 
            c.candleId.symbol=:symbol
            AND
            c.candleId.timeInterval=:interval
            AND
            c.candleId.timestamp BETWEEN 
            :from AND :to
            ORDER BY c.candleId.timestamp ASC
            """
    )
    List<CandleEntity> fetchCandleHistory(@Param("symbol") String symbol, @Param("interval") String interval, @Param("from") long from, @Param("to") long to);
}
