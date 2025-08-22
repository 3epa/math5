package com.itmo.model;

import java.util.function.Function;

public class FunctionDTO {
    private final String name;
    private final Function<Double, Double> function;

    public FunctionDTO(String name, Function<Double, Double> function) {
        this.name = name;
        this.function = function;
    }

    public double apply(double x) {
        return function.apply(x);
    }

    public Function<Double, Double> getFunction() {
        return function;
    }

    public String getName() {
        return name;
    }
}
