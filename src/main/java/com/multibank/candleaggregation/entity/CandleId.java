package com.multibank.candleaggregation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CandleId implements Serializable {

    private String symbol;
    @Column(name = "time_interval")
    private String timeInterval;
    private long timestamp;
}
