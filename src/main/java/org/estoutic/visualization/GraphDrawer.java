package org.estoutic.visualization;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;

/**
 * Класс для создания и отображения графиков температурных режимов работы двигателя.
 */
public class GraphDrawer {

    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 700;
    private static final String WINDOW_TITLE = "График температурного режима";

    private static final String X_AXIS_LABEL = "Время, с";
    private static final String Y_AXIS_LABEL = "Температура, °C";

    private static final float LINE_THICKNESS = 2.0f;
    private static final float MARKER_LINE_THICKNESS = 1.5f;

    private static final Color HEATING_COLOR = Color.RED;
    private static final Color COOLING_COLOR = Color.BLUE;
    private static final Color MARKER_COLOR = Color.BLACK;
    private static final Color BACKGROUND_COLOR = Color.WHITE;
    private static final Color GRID_COLOR = Color.LIGHT_GRAY;

    /**
     * Создает и отображает график с одной или несколькими сериями данных.
     *
     * @param dataset Набор данных для отображения
     * @param title Заголовок графика
     */
    public void drawGraphic(XYSeriesCollection dataset, String title) {
        JFreeChart chart = createChart(dataset, title);
        displayChart(chart);
    }

    /**
     * Создает и отображает график с разделением на фазы (нагрев/охлаждение).
     * Добавляет вертикальный маркер на графике для обозначения времени переключения фаз.
     *
     * @param dataset Набор данных для отображения
     * @param title Заголовок графика
     * @param separationTime Время разделения фаз (отметка tp)
     */
    public void drawGraphicWithPhases(XYSeriesCollection dataset, String title, double separationTime) {
        JFreeChart chart = createChart(dataset, title);
        XYPlot plot = chart.getXYPlot();

        applyPhaseRendering(plot);
        addSeparationMarker(plot, separationTime);
        applyPlotStyling(plot);

        displayChart(chart);
    }

    /**
     * Создает базовый график с заданными параметрами.
     */
    private JFreeChart createChart(XYSeriesCollection dataset, String title) {
        return ChartFactory.createXYLineChart(
                title,
                X_AXIS_LABEL,
                Y_AXIS_LABEL,
                dataset,
                PlotOrientation.VERTICAL,
                true,  // показывать легенду
                true,  // показывать tooltips
                false  // не генерировать URLs
        );
    }

    /**
     * Применяет стилизацию для графика с фазами (нагрев/охлаждение).
     */
    private void applyPhaseRendering(XYPlot plot) {
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        // Нагрев: сплошная красная линия
        renderer.setSeriesPaint(0, HEATING_COLOR);
        renderer.setSeriesStroke(0, new BasicStroke(LINE_THICKNESS));
        renderer.setSeriesShapesVisible(0, false);

        // Охлаждение: пунктирная синяя линия
        renderer.setSeriesPaint(1, COOLING_COLOR);
        float[] dashPattern = {10.0f, 5.0f};
        renderer.setSeriesStroke(1, new BasicStroke(
                LINE_THICKNESS,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1.0f,
                dashPattern,
                0.0f
        ));
        renderer.setSeriesShapesVisible(1, false);

        plot.setRenderer(renderer);
    }

    /**
     * Добавляет вертикальный маркер для обозначения времени разделения фаз.
     */
    private void addSeparationMarker(XYPlot plot, double separationTime) {
        // Вертикальная пунктирная линия
        ValueMarker marker = new ValueMarker(separationTime);
        marker.setPaint(MARKER_COLOR);
        float[] verticalDashPattern = {5.0f, 3.0f};
        marker.setStroke(new BasicStroke(
                MARKER_LINE_THICKNESS,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1.0f,
                verticalDashPattern,
                0.0f
        ));
        plot.addDomainMarker(marker);

        // Текстовая аннотация
        XYTextAnnotation annotation = new XYTextAnnotation(
                String.format("tp = %.0f c", separationTime),
                separationTime + 200,
                80
        );
        annotation.setFont(new Font("SansSerif", Font.PLAIN, 12));
        plot.addAnnotation(annotation);
    }

    /**
     * Применяет общую стилизацию графика (фон, сетка).
     */
    private void applyPlotStyling(XYPlot plot) {
        plot.setBackgroundPaint(BACKGROUND_COLOR);
        plot.setDomainGridlinePaint(GRID_COLOR);
        plot.setRangeGridlinePaint(GRID_COLOR);
    }

    /**
     * Отображает график в отдельном окне.
     */
    private void displayChart(JFreeChart chart) {
        JFrame frame = new JFrame(WINDOW_TITLE);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Закрывать только текущее окно
        frame.add(new ChartPanel(chart));
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setLocationRelativeTo(null);  // Центрирование окна
        frame.setVisible(true);
    }
}
