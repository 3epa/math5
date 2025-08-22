package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;
import java.util.function.Function;

public abstract class AbstractInterpolationPolynomial implements InterpolationMethod {
    protected final String name;
    protected Function<Double, Double> polynomial;

    protected AbstractInterpolationPolynomial(String name) {
        this.name = name;
    }

    protected void validateInput(List<DataPoint> dataPoints) throws IncorrectInputException {
        if (dataPoints == null || dataPoints.isEmpty()) {
            throw new IncorrectInputException("Список узлов не может быть пустым");
        }
        if (hasDuplicateX(dataPoints)) {
            throw new IncorrectInputException("Обнаружены узлы с одинаковыми значениями X");
        }
    }

    private boolean hasDuplicateX(List<DataPoint> dataPoints) {
        return dataPoints.stream()
                .map(DataPoint::getX)
                .distinct()
                .count() != dataPoints.size();
    }

    @Override
    public double apply(double x) {
        return polynomial.apply(x);
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        validateInput(dataPoints);
    };

    public String getName() {
        return name;
    }
}