package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.utils.MathUtils;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public abstract class AbstractEqualSpacingPolynomial extends AbstractInterpolationPolynomial {

    protected AbstractEqualSpacingPolynomial(String name) {
        super(name);
    }

    protected double calculateStep(List<DataPoint> dataPoints) {
        if (dataPoints.size() < 2) {
            return 0;
        }
        return dataPoints.get(1).getX() - dataPoints.get(0).getX();
    }

    protected void validateEqualSpacing(List<DataPoint> dataPoints) throws IncorrectInputException {
        if (dataPoints.size() < 2) {
            return;
        }

        double expectedStep = dataPoints.get(1).getX() - dataPoints.get(0).getX();
        double epsilon = 1e-10;

        for (int i = 1; i < dataPoints.size() - 1; i++) {
            double actualStep = dataPoints.get(i + 1).getX() - dataPoints.get(i).getX();
            if (Math.abs(actualStep - expectedStep) > epsilon) {
                throw new IncorrectInputException("Узлы не являются равноотстоящими");
            }
        }
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        super.interpolate(dataPoints);
        validateEqualSpacing(dataPoints);
    }
}