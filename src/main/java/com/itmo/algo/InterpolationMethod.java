package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public interface InterpolationMethod {
    void interpolate(final List<DataPoint> dataPoints) throws IncorrectInputException;

    double apply(double x);
}