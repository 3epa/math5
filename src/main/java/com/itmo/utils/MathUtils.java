package com.itmo.utils;

import com.itmo.model.DataPoint;

import java.util.List;

public class MathUtils {
    public static double[][] calculateFiniteDifferences(List<DataPoint> dataPoints, int length) {
        double[][] finiteDifferences = new double[length][length];
        for (int i = 0; i < length; i++) {
            finiteDifferences[i][0] = dataPoints.get(i).getY();
        }
        int counter = length - 1;
        for (int j = 1; j < length; j++) {
            for (int i = 0; i < counter; i++) {
                finiteDifferences[i][j] = finiteDifferences[i + 1][j - 1] - finiteDifferences[i][j - 1];
            }
            counter--;
        }
        return finiteDifferences;
    }

}
