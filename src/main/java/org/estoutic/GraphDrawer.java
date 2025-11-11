package org.estoutic;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;

public class GraphDrawer {
    public void drawGraphic(XYSeriesCollection dataset,String title) {

        JFreeChart chart = ChartFactory.createXYLineChart(
                title,
                "Время, с",
                "Температура, °C",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        displayChart(chart);
    }
    public void drawGraphicWithPhases(XYSeriesCollection dataset, String title, double separationTime) {
        JFreeChart chart = ChartFactory.createXYLineChart(
                title,
                "Время, с",
                "Температура, °C",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        // Настройка первой серии (Нагрев) - сплошная красная линия
        renderer.setSeriesPaint(0, Color.RED);
        renderer.setSeriesStroke(0, new BasicStroke(2.0f));
        renderer.setSeriesShapesVisible(0, false);

        // Настройка второй серии (Охлаждение) - пунктирная синяя линия
        renderer.setSeriesPaint(1, Color.BLUE);
        float[] dashPattern = {10.0f, 5.0f};
        renderer.setSeriesStroke(1, new BasicStroke(
                2.0f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1.0f,
                dashPattern,
                0.0f
        ));
        renderer.setSeriesShapesVisible(1, false);

        plot.setRenderer(renderer);

        // Вертикальная пунктирная линия на отметке tp
        ValueMarker marker = new ValueMarker(separationTime);
        marker.setPaint(Color.BLACK);
        float[] verticalDashPattern = {5.0f, 3.0f};
        marker.setStroke(new BasicStroke(
                1.5f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1.0f,
                verticalDashPattern,
                0.0f
        ));
        plot.addDomainMarker(marker);

        // Текстовая аннотация "tp = X мин"
        XYTextAnnotation annotation = new XYTextAnnotation(
                String.format("tp = %.0f c", separationTime),
                separationTime + 200,
                80
        );
        annotation.setFont(new Font("SansSerif", Font.PLAIN, 12));
        plot.addAnnotation(annotation);

        // Настройка фона
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        displayChart(chart);
    }

    private void displayChart(JFreeChart chart) {
        JFrame frame = new JFrame("График");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new ChartPanel(chart));
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);  // Центрируем окно
        frame.setVisible(true);
    }
}
