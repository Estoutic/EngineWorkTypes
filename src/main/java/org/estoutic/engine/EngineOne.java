package org.estoutic.engine;

import org.estoutic.engine.interfaces.EngineInterface;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class EngineOne extends Engine implements EngineInterface {

    public EngineOne() {
        this.engineWorkTime = 180.0 * 60.0;
    }

    @Override
    public XYSeriesCollection getDataset() {
        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries seriesOne = new XYSeries("Температура среды: 40°C");
        for (double t = 0; t <= engineWorkTime; t += 10) {
            double temp = getEngineTemperatureTransientEquation(t, 40);
            seriesOne.add(t, temp);
        }

        XYSeries seriesTwo = new XYSeries("Температура среды: 25°C");
        for (double t = 0; t <= engineWorkTime; t += 10) {
            double temp = getEngineTemperatureTransientEquation(t, 20);
            seriesTwo.add(t, temp);
        }

        dataset.addSeries(seriesOne);
        dataset.addSeries(seriesTwo);

        return dataset;
    }

    @Override
    double getUsefulPower() {
        return ENGINE_POWER;
    }
}