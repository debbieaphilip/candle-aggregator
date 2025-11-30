package com.multibank.candleaggregation.enums;

import com.multibank.candleaggregation.exception.BadRequestException;

public enum TimeInterval {
    FIVE_SECOND(5),
    FIFTEEN_SECOND(15),
    THIRTY_SECOND(30),
    ONE_MINUTE(60),
    FIVE_MINUTE(300),
    FIFTEEN_MINUTE(900),
    THIRTY_MINUTE(1800),
    ONE_HOUR(3600);

    private final long seconds;

    TimeInterval(long seconds) {
        this.seconds = seconds;
    }

    public long getSeconds() {
        return this.seconds;
    }

    public long bucket(long ts) {
        return (ts / seconds) * seconds;
    }

    public static TimeInterval fromString(String value) {
        return switch (value) {
            case "5s" -> FIVE_SECOND;
            case "15s" -> FIFTEEN_SECOND;
            case "30s" -> THIRTY_SECOND;
            case "1m" -> ONE_MINUTE;
            case "5m" -> FIVE_MINUTE;
            case "15m" -> FIFTEEN_MINUTE;
            case "30m" -> THIRTY_MINUTE;
            case "1h" -> ONE_HOUR;
            default -> throw new BadRequestException(String.format("Unsupported interval: %s", value));
        };
    }
}
