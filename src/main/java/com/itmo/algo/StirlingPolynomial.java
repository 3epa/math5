package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.utils.MathUtils;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public class StirlingPolynomial extends AbstractEqualSpacingPolynomial {

    public StirlingPolynomial() {
        super("Многочлен Стирлинга");
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        super.interpolate(dataPoints);

        int n = dataPoints.size();
        validateStirlingConditions(n);
        this.polynomial = x -> {
            double h = calculateStep(dataPoints);
            double[][] finiteDifferences = MathUtils.calculateFiniteDifferences(dataPoints, n);

            int center = n / 2;

            double x0 = dataPoints.get(center).getX();
            double t = (x - x0) / h;

            double result = finiteDifferences[center][0];

            double product = 1.0;
            for (int i = 1; i < n; i++) {
                if (i % 2 == 1) {
                    if (i == 1) {
                        product *= t;
                    } else {
                        product *= (Math.pow(t, 2) - Math.pow(i / 2, 2)) / i;
                    }
                    double avgDifference = (finiteDifferences[center - (i + 1) / 2][i] + finiteDifferences[center - i / 2][i]) / 2;
                    result += product * avgDifference;
                } else {
                    product /= i;
                    result += t * product * finiteDifferences[n / 2 - i / 2][i];
                }
            }

            return result;
        };
    }

    private void validateStirlingConditions(int n) throws IncorrectInputException {
        if (n % 2 == 0) {
            throw new IncorrectInputException("Для многочлена Стирлинга требуется нечетное количество узлов. " +
                    "Получено: " + n);
        }
    }
}