package com.itmo.algo;

import com.itmo.model.DataPoint;
import com.itmo.utils.MathUtils;
import com.itmo.exceptions.IncorrectInputException;

import java.util.List;

public class FirstNewtonFiniteDifferencesPolynomial extends AbstractEqualSpacingPolynomial {

    public FirstNewtonFiniteDifferencesPolynomial() {
        super("Первая интерполяционная формула Ньютона");
    }

    @Override
    public void interpolate(List<DataPoint> dataPoints) throws IncorrectInputException {
        super.interpolate(dataPoints);
        this.polynomial = x -> {
            int n = dataPoints.size();
            double h = calculateStep(dataPoints);
            double[][] finiteDifferences = MathUtils.calculateFiniteDifferences(dataPoints, n);

            double x0 = dataPoints.getFirst().getX();
            double t = (x - x0) / h;

            double result = finiteDifferences[0][0];
            double product = 1.0;

            for (int i = 1; i < n; i++) {
                product *= (t - (i - 1)) / i;
                result += finiteDifferences[0][i] * product;
            }
            return result;
        };
    }
}