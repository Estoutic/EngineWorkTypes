package org.estoutic.engine;

import org.estoutic.engine.interfaces.EngineInterface;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import static org.estoutic.engine.EngineConstants.ENGINE_LOSS_FACTOR;
import static org.estoutic.engine.EngineConstants.ENGINE_POWER;
import static org.estoutic.simulation.SimulationConstants.*;

/**
 * Двигатель в режиме S2 (кратковременный режим работы).
 * Двигатель работает при постоянной нагрузке в течение заданного времени,
 * недостаточного для достижения установившейся температуры, после чего следует
 * остановка на время, достаточное для охлаждения до температуры окружающей среды.
 */
public class EngineTwo extends Engine implements EngineInterface {

    private static final double WORK_TIME_HOURS = 60.0;
    private static final double WORK_TIME_SECONDS = WORK_TIME_HOURS * 60.0;
    private static final double COOLING_TIME_MULTIPLIER = 3.0;

    /**
     * Создает экземпляр двигателя в режиме S2.
     */
    public EngineTwo() {
        super(WORK_TIME_SECONDS);
    }

    @Override
    public XYSeriesCollection getDataset() {
        XYSeriesCollection dataset = new XYSeriesCollection();

        // Фаза нагрева
        XYSeries heatingSeries = new XYSeries("Нагрев");
        double lastTemp = ENVIRONMENT_TEMP_STANDARD;

        for (double t = 0; t <= getEngineWorkTime(); t += TIME_STEP_SECONDS) {
            double temp = getEngineTemperatureTransientEquation(t, ENVIRONMENT_TEMP_STANDARD);
            heatingSeries.add(t, temp);
            lastTemp = temp;
        }

        // Фаза охлаждения
        XYSeries coolingSeries = new XYSeries("Охлаждение");
        coolingSeries.add(getEngineWorkTime(), lastTemp);

        double coolingTime = getEngineWorkTime() * COOLING_TIME_MULTIPLIER;
        for (double t = TIME_STEP_SECONDS; t <= coolingTime; t += TIME_STEP_SECONDS) {
            double temp = getStopEngineTemperatureTransientEquation(
                    t,
                    lastTemp,
                    ENVIRONMENT_TEMP_STANDARD
            );
            coolingSeries.add(getEngineWorkTime() + t, temp);
        }

        dataset.addSeries(heatingSeries);
        dataset.addSeries(coolingSeries);

        return dataset;
    }

    @Override
    public double getUsefulPower() {
        double Tn = getHeatingTimeConstant();
        double expTerm = Math.exp(-getEngineWorkTime() / Tn);
        double sqrtPart = Math.sqrt(((1 + ENGINE_LOSS_FACTOR) / (1 - expTerm) - ENGINE_LOSS_FACTOR));

        return ENGINE_POWER * sqrtPart;
    }
}
