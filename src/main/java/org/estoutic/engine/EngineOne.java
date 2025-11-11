package org.estoutic.engine;

import org.estoutic.engine.interfaces.EngineInterface;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import static org.estoutic.engine.EngineConstants.ENGINE_POWER;
import static org.estoutic.simulation.SimulationConstants.*;

/**
 * Двигатель в режиме S1 (продолжительный режим работы).
 * Двигатель работает непрерывно при постоянной нагрузке до достижения установившегося теплового состояния.
 */
public class EngineOne extends Engine implements EngineInterface {

    private static final double WORK_TIME_HOURS = 180.0;
    private static final double WORK_TIME_SECONDS = WORK_TIME_HOURS * 60.0;

    /**
     * Создает экземпляр двигателя в режиме S1.
     */
    public EngineOne() {
        super(WORK_TIME_SECONDS);
    }

    @Override
    public XYSeriesCollection getDataset() {
        XYSeriesCollection dataset = new XYSeriesCollection();

        // График для стандартной температуры окружающей среды (40°C)
        XYSeries seriesStandard = new XYSeries(
                String.format("Температура среды: %.0f°C", ENVIRONMENT_TEMP_STANDARD)
        );
        for (double t = 0; t <= getEngineWorkTime(); t += TIME_STEP_SECONDS) {
            double temp = getEngineTemperatureTransientEquation(t, ENVIRONMENT_TEMP_STANDARD);
            seriesStandard.add(t, temp);
        }

        // График для холодной температуры окружающей среды (20°C)
        XYSeries seriesCold = new XYSeries(
                String.format("Температура среды: %.0f°C", ENVIRONMENT_TEMP_COLD)
        );
        for (double t = 0; t <= getEngineWorkTime(); t += TIME_STEP_SECONDS) {
            double temp = getEngineTemperatureTransientEquation(t, ENVIRONMENT_TEMP_COLD);
            seriesCold.add(t, temp);
        }

        dataset.addSeries(seriesStandard);
        dataset.addSeries(seriesCold);

        return dataset;
    }

    @Override
    public double getUsefulPower() {
        // В режиме S1 полезная мощность равна номинальной
        return ENGINE_POWER;
    }
}
