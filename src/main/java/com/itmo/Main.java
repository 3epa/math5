package com.itmo;

import com.itmo.algo.*;
import com.itmo.gui.MainGUI;
import com.itmo.model.FunctionDTO;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<AbstractInterpolationPolynomial> interpolationMethods = new ArrayList<>();
        interpolationMethods.add(new LagrangePolynomial());
        interpolationMethods.add(new NewtonDividedDifferencesPolynomial());
        interpolationMethods.add(new FirstNewtonFiniteDifferencesPolynomial());
        interpolationMethods.add(new SecondNewtonFiniteDifferencesPolynomial());
        interpolationMethods.add(new StirlingPolynomial());
        interpolationMethods.add(new BesselPolynomial());

        List<FunctionDTO> functions = new ArrayList<>();
        functions.add(new FunctionDTO("sin(x)", Math::sin));
        functions.add(new FunctionDTO("cos(x)", Math::cos));
        functions.add(new FunctionDTO("exp(x)", Math::exp));
        functions.add(new FunctionDTO("x^3", x -> Math.pow(x, 3)));

        SwingUtilities.invokeLater(() -> {
            MainGUI gui = new MainGUI(interpolationMethods, functions);
            gui.setVisible(true);
        });
    }
}