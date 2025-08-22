package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public class NewtonDividedDifferencesPolynomial extends AbstractInterpolationPolynomial {

    public NewtonDividedDifferencesPolynomial() {
        super("Многочлен Ньютона с разделенными разностями");
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        super.interpolate(dataPoints);
        this.polynomial = x -> {
            int n = dataPoints.size();
            double result = dataPoints.getFirst().getY();

            for (int i = 1; i < n; i++) {
                double prod = 1.0;
                for (int j = 0; j < i; j++) {
                    double xj = dataPoints.get(j).getX();
                    prod *= (x - xj);
                }
                result += calculateDividedDifferences(0, i, dataPoints) * prod;
            }
            return result;
        };
    }

    private double calculateDividedDifferences(int start, int end, List<DataPoint> dataPoints) {
        if (start == end) {
            return dataPoints.get(start).getY();
        }
        return (calculateDividedDifferences(start + 1, end, dataPoints) -
                calculateDividedDifferences(start, end - 1, dataPoints)) /
                (dataPoints.get(end).getX() - dataPoints.get(start).getX());
    }
}