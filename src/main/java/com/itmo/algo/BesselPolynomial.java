package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.utils.MathUtils;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public class BesselPolynomial extends AbstractEqualSpacingPolynomial {

    public BesselPolynomial() {
        super("Многочлен Бесселя");
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        super.interpolate(dataPoints);
        int n = dataPoints.size();
        validateBesselConditions(n);

        this.polynomial = x -> {
            double h = calculateStep(dataPoints);
            double[][] finiteDifferences = MathUtils.calculateFiniteDifferences(dataPoints, n);

            int center = n / 2 - 1;

            double x0 = dataPoints.get(center).getX();
            double t = (x - x0) / h;

            double result = (finiteDifferences[center][0] + finiteDifferences[center + 1][0]) / 2;

            double product = 1.0;
            for (int i = 1; i < n; i++) {
                if (i % 2 == 1) {
                    product /= i;
                    result += (t - 0.5) * product * finiteDifferences[center - i / 2][i];
                } else {
                    product *= (t - i / 2) * (t + i / 2 - 1) / i;
                    double avgDifference = (finiteDifferences[center - i / 2][i] + finiteDifferences[center - i / 2 + 1][i]) / 2;
                    result += product * avgDifference;
                }
            }

            return result;
        };
    }

    private void validateBesselConditions(int n) throws IncorrectInputException {
        if (n % 2 != 0) {
            throw new IncorrectInputException("Для многочлена Бесселя требуется четное количество узлов. " +
                    "Получено: " + n);
        }
    }
}