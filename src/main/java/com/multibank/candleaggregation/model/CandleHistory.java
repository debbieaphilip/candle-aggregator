package com.multibank.candleaggregation.model;


import java.util.List;

public record CandleHistory(String s,
                            List<Long> t,
                            List<Double> o,
                            List<Double> h,
                            List<Double> l,
                            List<Double> c,
                            List<Long> v){}
