package com.multibank.candleaggregation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "candles")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CandleEntity {
    @EmbeddedId
    private CandleId candleId;
    private double open;
    private double high;
    private double low;
    private double close;
    private long volume;

    public CandleEntity(CandleId candleId, double open, double high, double low, double close, long volume) {
        this.candleId = candleId;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
        this.volume = volume;
    }

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdDate;
}
