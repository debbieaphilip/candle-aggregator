package com.multibank.candleaggregation.enums;

public enum Status {
    SUCCESS("ok"),
    ERROR("error");

    private final String status;

    Status(String status) {
        this.status = status;
    }

    public String getStatus(){
        return this.status;
    }
}
