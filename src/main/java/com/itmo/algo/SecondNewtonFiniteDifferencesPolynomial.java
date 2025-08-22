package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.utils.MathUtils;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public class SecondNewtonFiniteDifferencesPolynomial extends AbstractEqualSpacingPolynomial {

    public SecondNewtonFiniteDifferencesPolynomial() {
        super("Вторая интерполяционная формула Ньютона");
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        super.interpolate(dataPoints);

        this.polynomial = x -> {
            int n = dataPoints.size();
            double h = calculateStep(dataPoints);
            double[][] finiteDifferences = MathUtils.calculateFiniteDifferences(dataPoints, n);

            double xn = dataPoints.getLast().getX();
            double t = (x - xn) / h;

            double result = finiteDifferences[n - 1][0];
            double product = 1.0;

            for (int i = 1; i < n; i++) {
                product *= (t + (i - 1)) / i;
                result += finiteDifferences[n - i - 1][i] * product;
            }
            return result;
        };
    }
}