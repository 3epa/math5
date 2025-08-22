package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public class LagrangePolynomial extends AbstractInterpolationPolynomial {

    public LagrangePolynomial() {
        super("Многочлен Лагранжа");
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        super.interpolate(dataPoints);
        this.polynomial = x -> {

            int n = dataPoints.size();
            double result = 0;
            for (int i = 0; i < n; i++) {
                double yi = dataPoints.get(i).getY();
                result += yi * calculateBasisPolynomial(i, x, dataPoints, n);
            }
            return result;
        };
    }

    private double calculateBasisPolynomial(int index, double x, List<DataPoint> dataPoints, int n) {
        double result = 1.0;
        double xi = dataPoints.get(index).getX();

        for (int j = 0; j < n; j++) {
            if (j != index) {
                double xj = dataPoints.get(j).getX();
                result *= (x - xj) / (xi - xj);
            }
        }
        return result;
    }
}