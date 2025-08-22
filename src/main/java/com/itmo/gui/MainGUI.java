package com.itmo.gui;

import com.itmo.algo.*;
import com.itmo.exceptions.IncorrectInputException;
import com.itmo.model.DataPoint;
import com.itmo.model.FunctionDTO;
import com.itmo.utils.MathUtils;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class MainGUI extends JFrame {

    private List<DataPoint> dataPoints = new ArrayList<>();

    private JTextArea outputArea;
    private JTextArea pointsTextArea;
    private JTextField pointToCalculateField;

    private JComboBox<String> functionComboBox;
    private JTextField startIntervalField;
    private JTextField endIntervalField;
    private JTextField numPointsField;

    private ChartPanel chartPanel;

    private List<AbstractInterpolationPolynomial> interpolationMethods;
    private List<Boolean> methodValidity = new ArrayList<>();

    private List<FunctionDTO> functions;

    public MainGUI(List<AbstractInterpolationPolynomial> interpolationMethods, List<FunctionDTO> functions) {
        this.interpolationMethods = interpolationMethods;
        this.functions = functions;

        setTitle("Вычмат ЛР5");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        createMenuBar();
        createInputPanel();
        createOutputPanel();
        createChartPanel();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Результат", new JScrollPane(outputArea));
        tabbedPane.addTab("График", chartPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem openItem = new JMenuItem("Загрузить точки из файла");
        openItem.addActionListener(e -> openDataFile());

        fileMenu.add(openItem);

        menuBar.add(fileMenu);

        setJMenuBar(menuBar);
    }

    private void openDataFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                StringBuilder pointsText = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    pointsText.append(line).append("\n");
                }
                pointsTextArea.setText(pointsText.toString());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Ошибка при чтении файла: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void createInputPanel() {
        JPanel inputPanel = new JPanel(new BorderLayout());

        JPanel pointsPanel = createPointsPanel();
        JPanel functionPanel = createFunctionPanel();
        JPanel calculationPanel = createCalculationPanel();
        JPanel processPanel = createProcessPanel();

        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        topPanel.add(pointsPanel);
        topPanel.add(functionPanel);

        inputPanel.add(topPanel, BorderLayout.NORTH);
        inputPanel.add(calculationPanel, BorderLayout.CENTER);
        inputPanel.add(processPanel, BorderLayout.SOUTH);

        add(inputPanel, BorderLayout.NORTH);
    }

    private JPanel createPointsPanel() {
        JPanel pointsPanel = new JPanel(new BorderLayout());
        pointsPanel.setBorder(BorderFactory.createTitledBorder("Ввод точек интерполяции"));

        pointsTextArea = new JTextArea(8, 30);
        pointsTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane pointsScrollPane = new JScrollPane(pointsTextArea);

        JLabel pointsLabel = new JLabel("Введите точки (X Y через пробел, одна точка на строку):");
        pointsPanel.add(pointsLabel, BorderLayout.NORTH);
        pointsPanel.add(pointsScrollPane, BorderLayout.CENTER);

        return pointsPanel;
    }

    private JPanel createFunctionPanel() {
        JPanel functionPanel = new JPanel(new BorderLayout());
        functionPanel.setBorder(BorderFactory.createTitledBorder("Генерация точек по функции"));

        JPanel functionChoosePanel = createFunctionChoosePanel();
        JPanel functionParametersPanel = createFunctionParametersPanel();

        functionPanel.add(functionChoosePanel, BorderLayout.NORTH);
        functionPanel.add(functionParametersPanel, BorderLayout.CENTER);

        JButton generateButton = new JButton("Сгенерировать точки");
        generateButton.addActionListener(e -> generatePointsFromFunction());
        functionPanel.add(generateButton, BorderLayout.SOUTH);

        return functionPanel;
    }

    private JPanel createFunctionChoosePanel() {
        JPanel functionChoosePanel = new JPanel(new GridLayout(1, 2, 5, 5));
        List<String> functionNames = new ArrayList<>();
        for (FunctionDTO function : functions) {
            functionNames.add(function.getName());
        }
        functionComboBox = new JComboBox<>(functionNames.toArray(new String[0]));
        functionChoosePanel.add(new JLabel("Функция: "), BorderLayout.WEST);
        functionChoosePanel.add(functionComboBox, BorderLayout.EAST);

        return functionChoosePanel;
    }

    private JPanel createFunctionParametersPanel() {
        JPanel functionParametersPanel = new JPanel(new GridLayout(3, 2, 5, 5));

        functionParametersPanel.add(new JLabel("Начало интервала:"));
        startIntervalField = new JTextField("0");
        functionParametersPanel.add(startIntervalField);

        functionParametersPanel.add(new JLabel("Конец интервала:"));
        endIntervalField = new JTextField("10");
        functionParametersPanel.add(endIntervalField);

        functionParametersPanel.add(new JLabel("Количество точек:"));
        numPointsField = new JTextField("10");
        functionParametersPanel.add(numPointsField);

        return functionParametersPanel;
    }

    private JPanel createCalculationPanel() {
        JPanel calculationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        calculationPanel.setBorder(BorderFactory.createTitledBorder("Расчет в точке"));

        calculationPanel.add(new JLabel("Вычислить в точке x ="));
        pointToCalculateField = new JTextField("5.0", 10);
        calculationPanel.add(pointToCalculateField);

        JButton calculateButton = new JButton("Вычислить");
        calculateButton.addActionListener(e -> calculateAtPoint());
        calculationPanel.add(calculateButton);

        return calculationPanel;
    }

    private JPanel createProcessPanel() {
        JPanel processPanel = new JPanel();

        JButton processButton = new JButton("Построить интерполяцию");
        processButton.addActionListener(e -> processInput());

        processPanel.add(processButton);

        return processPanel;
    }

    private void createOutputPanel() {
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
    }

    private void createChartPanel() {
        JFreeChart chart = ChartFactory.createXYLineChart(
                "Интерполяционные многочлены",
                "X",
                "Y",
                null,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
    }

    private void processInput() {
        try {
            parsePointsFromTextArea();
        } catch (IncorrectInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (dataPoints.size() < 2) {
            JOptionPane.showMessageDialog(this, "Необходимо ввести хотя бы 2 точки", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        methodValidity.clear();
        updateOutput();
        updateChart();
    }

    private void parsePointsFromTextArea() throws IncorrectInputException {
        dataPoints.clear();
        String[] lines = pointsTextArea.getText().split("\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (!line.isEmpty()) {
                String[] parts = line.split("\\s+");
                if (parts.length == 2) {
                    double x, y;
                    try {
                        x = Double.parseDouble(parts[0].replace(",", "."));
                    } catch (NumberFormatException e) {
                        throw new IncorrectInputException("В " + (i + 1) + " введённой строке значение X не является числом");
                    }
                    try {
                        y = Double.parseDouble(parts[1].replace(",", "."));
                    } catch (NumberFormatException e) {
                        throw new IncorrectInputException("В " + (i + 1) + " введённой строке значение Y не является числом");
                    }
                    dataPoints.add(new DataPoint(x, y));
                } else {
                    throw new IncorrectInputException("В " + (i + 1) + " введённой строке неправильное количество введенных значений");
                }
            } else {
                throw new IncorrectInputException((i + 1) + " введённая строка является пустой");
            }
        }
        dataPoints.sort(Comparator.comparingDouble(DataPoint::getX));
    }

    private void updateOutput() {
        StringBuilder output = new StringBuilder();
        output.append("ТОЧКИ ИНТЕРПОЛЯЦИИ:\n");
        output.append("========================================\n");
        for (int i = 0; i < dataPoints.size(); i++) {
            DataPoint dp = dataPoints.get(i);
            output.append(String.format("%2d: x = %10.6f, y = %10.6f\n", i + 1, dp.getX(), dp.getY()));
        }
        output.append("\n");

        output.append("ТАБЛИЦА КОНЕЧНЫХ РАЗНОСТЕЙ:\n");
        output.append("========================================\n");
        double[][] finiteDifferences = MathUtils.calculateFiniteDifferences(dataPoints, dataPoints.size());
        output.append(formatFiniteDifferencesTable(finiteDifferences));
        output.append("\n");

        output.append("МЕТОДЫ ИНТЕРПОЛЯЦИИ:\n");
        output.append("========================================\n");

        for (int i = 0; i < interpolationMethods.size(); i++) {
            AbstractInterpolationPolynomial polynomial = interpolationMethods.get(i);
            output.append(String.format("%s:\n", polynomial.getName()));
            try {
                polynomial.interpolate(dataPoints);
                methodValidity.add(true);
                output.append(String.format("Статус: УСПЕШНО\n"));
            } catch (IncorrectInputException e) {
                methodValidity.add(false);
                output.append("Статус: ОШИБКА\n");
                output.append(e.getMessage() + "\n");
            }
            output.append("----------------------------------------\n");
        }

        outputArea.setText(output.toString());
        outputArea.setCaretPosition(0);
    }

    private String formatFiniteDifferencesTable(double[][] finiteDifferences) {
        StringBuilder table = new StringBuilder();
        int n = finiteDifferences.length;

        table.append(String.format("%-8s", "i"));
        for (int i = 0; i < n; i++) {
            table.append(String.format("%-12s", "Δ^" + i + "y"));
        }
        table.append("\n");

        for (int i = 0; i < n; i++) {
            table.append(String.format("%-8d", i));
            for (int j = 0; j < n - i; j++) {
                table.append(String.format("%-12.6f", finiteDifferences[i][j]));
            }
            table.append("\n");
        }

        return table.toString();
    }

    private void updateChart() {
        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries pointsSeries = new XYSeries("Точки интерполяции");
        for (DataPoint dataPoint : dataPoints) {
            pointsSeries.add(dataPoint.getX(), dataPoint.getY());
        }
        dataset.addSeries(pointsSeries);

        double minX = dataPoints.getFirst().getX();
        double maxX = dataPoints.getLast().getX();

        double range = Math.max(maxX - minX, 0.1);
        double chartMinX = minX - range * 0.2;
        double chartMaxX = maxX + range * 0.2;
        for (int i = 0; i < interpolationMethods.size(); i++) {
            if (methodValidity.get(i)) {
                AbstractInterpolationPolynomial method = interpolationMethods.get(i);
                XYSeries series = new XYSeries(interpolationMethods.get(i).getName());

                int numPoints = 1000;
                for (int j = 0; j <= numPoints; j++) {
                    double x = chartMinX + j * (chartMaxX - chartMinX) / numPoints;
                    try {
                        double y = method.apply(x);
                        if (!Double.isNaN(y) && !Double.isInfinite(y)) {
                            series.add(x, y);
                        }
                    } catch (Exception e) {
                    }
                }
                dataset.addSeries(series);
            }
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Интерполяционные многочлены",
                "X",
                "Y",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        Color[] colors = {Color.BLUE, Color.GREEN, Color.MAGENTA, Color.ORANGE, Color.CYAN, Color.PINK};

        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        renderer.setSeriesLinesVisible(0, false);
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesPaint(0, Color.RED);
        renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-4, -4, 8, 8));

        for (int i = 1; i < dataset.getSeriesCount(); i++) {
            renderer.setSeriesPaint(i, colors[(i - 1) % colors.length]);
            renderer.setSeriesShapesVisible(i, false);
            renderer.setSeriesStroke(i, new BasicStroke((float) (0.5 + 2 * i)));
        }

        plot.setRenderer(renderer);
        chartPanel.setChart(chart);
    }

    private void calculateAtPoint() {
        if (methodValidity.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Сначала постройте интерполяцию", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double x = Double.parseDouble(pointToCalculateField.getText().replace(",", "."));

            StringBuilder result = new StringBuilder();
            result.append(String.format("\n\nЗНАЧЕНИЯ В ТОЧКЕ x = %.6f:\n", x));
            result.append("========================================\n");
            for (int i = 0; i < methodValidity.size(); i++) {
                AbstractInterpolationPolynomial method = interpolationMethods.get(i);
                if (methodValidity.get(i)) {
                    double value = method.apply(x);
                    result.append(String.format("%-50s: %12.6f\n", method.getName(), value));
                } else {
                    result.append(String.format("%-50s: %12s\n", method.getName(), "НЕДОСТУПНО"));
                }
            }
            result.append("========================================\n");
            outputArea.append(result.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Неверный формат числа", "Ошибка", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка при вычислении: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generatePointsFromFunction() {
        try {
            double start = Double.parseDouble(startIntervalField.getText().replace(",", "."));
            double end = Double.parseDouble(endIntervalField.getText().replace(",", "."));
            int numPoints = Integer.parseInt(numPointsField.getText().replace(",", "."));

            if (start >= end) {
                JOptionPane.showMessageDialog(this, "Начало интервала должно быть меньше конца", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (numPoints < 2) {
                JOptionPane.showMessageDialog(this, "Количество точек должно быть не менее 2", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String selectedFunction = (String) functionComboBox.getSelectedItem();
            Function<Double, Double> function = null;
            for (FunctionDTO functionDTO : functions) {
                if (functionDTO.getName().equals(selectedFunction)) {
                    function = functionDTO.getFunction();
                }
            }

            if (function == null) {
                JOptionPane.showMessageDialog(this, "Неизвестная функция", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            StringBuilder pointsText = new StringBuilder();
            double step = (end - start) / (numPoints - 1);

            for (int i = 0; i < numPoints; i++) {
                double x = start + i * step;
                double y = function.apply(x);
                pointsText.append(String.format("%.6f %.6f\n", x, y));
            }

            pointsTextArea.setText(pointsText.toString());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Неверный формат чисел", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}