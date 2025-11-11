package org.estoutic.engine;

import org.estoutic.engine.interfaces.EngineInterface;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class EngineTwo extends Engine implements EngineInterface {

    public EngineTwo() {
        this.engineWorkTime = 60.0 * 60.0;
    }

    @Override
    public XYSeriesCollection getDataset() {
        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries heatingSeries = new XYSeries("Нагрев");
        double lastTemp = 0.0;
        for (double t = 0; t <= engineWorkTime; t += 10) {
            double temp = getEngineTemperatureTransientEquation(t, 40);
            heatingSeries.add(t, temp);
            lastTemp = temp;
        }
        XYSeries coolingSeries = new XYSeries("Охлаждение");
        coolingSeries.add(engineWorkTime, Double.valueOf(lastTemp));

        for (double t = 10; t <= engineWorkTime * 3; t += 10) {
            double temp = getStopEngineTemperatureTransientEquation(t, lastTemp, 40);
            coolingSeries.add(engineWorkTime + t, temp);
            if (42.00592274238552 == temp){
                System.out.println(t);
            }

        }


        dataset.addSeries(heatingSeries);
        dataset.addSeries(coolingSeries);
        return dataset;
    }

    @Override
    double getUsefulPower() {
        double Tn = getHeatingTimeConstant(); // T_n

        double expTerm = Math.exp(-this.engineWorkTime / Tn);
        double sqrtPart = Math.sqrt(((1 + ENGINE_LOSS_FACTOR) / (1 - expTerm) - ENGINE_LOSS_FACTOR));
        return ENGINE_POWER * sqrtPart;
    }

    private double getStopEngineTemperatureTransientEquation(double timeSinceStop, double initialTemp, double envTemp) {
        double Tn = getHeatingTimeConstant();
        double expTerm = Math.exp(-timeSinceStop / Tn);

        // T(t) = T_окр + (T_начальная - T_окр) × e^(-t/T_n)
        return envTemp + (initialTemp - envTemp) * expTerm;
    }


}