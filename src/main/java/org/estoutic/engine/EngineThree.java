package org.estoutic.engine;

import org.estoutic.engine.interfaces.EngineInterface;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import static org.estoutic.engine.EngineConstants.ENGINE_LOSS_FACTOR;
import static org.estoutic.engine.EngineConstants.ENGINE_POWER;
import static org.estoutic.simulation.SimulationConstants.*;

/**
 * Двигатель в режиме S3 (повторно-кратковременный режим работы).
 * Режим характеризуется чередованием периодов работы под нагрузкой и периодов остановки.
 * Температура двигателя не достигает установившегося значения ни при работе, ни при паузах.
 */
public class EngineThree extends Engine implements EngineInterface {

    private static final double WORK_TIME_HOURS = 50.0;
    private static final double WORK_TIME_SECONDS = WORK_TIME_HOURS * 60.0;

    private final double cycleTime;

    /**
     * Создает экземпляр двигателя в режиме S3.
     */
    public EngineThree() {
        super(WORK_TIME_SECONDS);
        this.cycleTime = getEngineWorkTime() / S3_NUMBER_OF_CYCLES;
    }

    @Override
    public XYSeriesCollection getDataset() {
        XYSeriesCollection dataset = new XYSeriesCollection();
        XYSeries series = new XYSeries("S3");

        double heatingTime = cycleTime * S3_DUTY_CYCLE_RATIO;
        double coolingTime = cycleTime * (1 - S3_DUTY_CYCLE_RATIO);

        double currentTemp = ENVIRONMENT_TEMP_STANDARD;

        for (int cycle = 0; cycle < S3_NUMBER_OF_CYCLES; cycle++) {
            double cycleStartTime = cycle * cycleTime;

            // Фаза нагрева (работа двигателя)
            double tempAtEndOfHeating = currentTemp;
            for (double t = 0; t <= heatingTime; t += TIME_STEP_SECONDS) {
                double absoluteTime = cycleStartTime + t;
                double temp = getEngineTemperatureTransientEquation(
                        t,
                        currentTemp,
                        ENVIRONMENT_TEMP_STANDARD
                );
                series.add(absoluteTime, temp);
                tempAtEndOfHeating = temp;
            }

            // Фаза охлаждения (остановка двигателя)
            for (double t = TIME_STEP_SECONDS; t <= coolingTime; t += TIME_STEP_SECONDS) {
                double absoluteTime = cycleStartTime + heatingTime + t;
                double temp = getStopEngineTemperatureTransientEquation(
                        t,
                        tempAtEndOfHeating,
                        ENVIRONMENT_TEMP_STANDARD
                );
                series.add(absoluteTime, temp);

                // Запоминаем температуру на конец цикла для следующего цикла
                if (Math.abs(t - coolingTime) < TIME_STEP_SECONDS / 2) {
                    currentTemp = temp;
                }
            }
        }

        dataset.addSeries(series);
        return dataset;
    }

    @Override
    public double getUsefulPower() {
        // Формула для расчета полезной мощности в режиме S3
        double dutyCycle = S3_DUTY_CYCLE_RATIO;
        double denominatorPart = Math.sqrt(
                dutyCycle / (dutyCycle + (1 + ENGINE_LOSS_FACTOR) * (1 - dutyCycle))
        );
        return ENGINE_POWER / denominatorPart;
    }

    /**
     * Вычисляет продолжительность включения (ПВ) для режима S3.
     * ПВ = (время работы) / (время работы + время паузы)
     *
     * @return Продолжительность включения в процентах (0-100)
     */
    public double getDutyCyclePercentage() {
        return S3_DUTY_CYCLE_RATIO * 100;
    }

    /**
     * Получить длительность одного цикла работы.
     *
     * @return Длительность цикла в секундах
     */
    public double getCycleTime() {
        return cycleTime;
    }
}
