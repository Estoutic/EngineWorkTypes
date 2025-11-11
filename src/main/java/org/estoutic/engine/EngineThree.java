package org.estoutic.engine;

import org.estoutic.engine.interfaces.EngineInterface;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class EngineThree extends Engine implements EngineInterface {

    private Double cycleTime;
    private final double durationWorkTime = 0.4;

    public EngineThree() {
        this.engineWorkTime = 50.0 * 60.0;
        this.cycleTime = engineWorkTime / 5;
    }

    @Override
    public XYSeriesCollection getDataset() {
        XYSeriesCollection dataset = new XYSeriesCollection();
        XYSeries heatingSeries = new XYSeries("S3");

        double heatingTime = cycleTime * durationWorkTime; // 240 сек (4 мин)
        double coolingTime = cycleTime * (1 - durationWorkTime); // 360 сек (6 мин)

        double currentTemp = 40.0; // Начинаем с температуры среды
        final double envTemp = 40.0;

        int numCycles = 5; // 5 циклов по 10 минут

        for (int cycle = 0; cycle < numCycles; cycle++) {
            double cycleStartTime = cycle * cycleTime;

            // НАГРЕВ (4 минуты)
            double tempAtEndOfHeating = currentTemp;
            for (double t = 0; t <= heatingTime; t += 10) {
                double absoluteTime = cycleStartTime + t;
                double temp = getEngineTemperatureTransientEquation(t, currentTemp, envTemp);
                heatingSeries.add(absoluteTime, temp);
                tempAtEndOfHeating = temp;
            }

            for (double t = 10; t <= coolingTime; t += 10) {
                double absoluteTime = cycleStartTime + heatingTime + t;
                double temp = getStopEngineTemperatureTransientEquation(t, tempAtEndOfHeating, envTemp);
                heatingSeries.add(absoluteTime, temp);

                if (Math.abs(t - coolingTime) < 5) {
                    currentTemp = temp;
                }
            }
        }

        dataset.addSeries(heatingSeries);
        return dataset;
    }

    
    @Override
    double getUsefulPower() {
//        double Tn = getHeatingTimeConstant(); // T_n
        double denominatorPart = Math.sqrt(getPowerOnTime() / (getPowerOnTime() +
                (1 + ENGINE_LOSS_FACTOR) * (1 - getPowerOnTime())));
//        double expTerm = Math.exp(-this.engineWorkTime / Tn);
//        double sqrtPart = Math.sqrt(((1 + ENGINE_LOSS_FACTOR) / (1 - expTerm) - ENGINE_LOSS_FACTOR));
        return ENGINE_POWER / denominatorPart;
    }

    public double getPowerOnTime() {

        return engineWorkTime / (engineWorkTime * (cycleTime * durationWorkTime));
    }

    private double getStopEngineTemperatureTransientEquation(double timeSinceStop, double initialTemp, double envTemp) {
        double Tn = getHeatingTimeConstant();
        double expTerm = Math.exp(-timeSinceStop / Tn);

        // T(t) = T_окр + (T_начальная - T_окр) × e^(-t/T_n)
        return envTemp + (initialTemp - envTemp) * expTerm;
    }
}