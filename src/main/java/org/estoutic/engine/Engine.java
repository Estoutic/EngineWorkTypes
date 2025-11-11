package org.estoutic.engine;

import static org.estoutic.engine.EngineConstants.*;

/**
 * Базовый абстрактный класс для моделирования теплового режима работы электродвигателя.
 * Реализует математическую модель нагрева и охлаждения двигателя.
 */
public abstract class Engine {

    private final double engineWorkTime;

    /**
     * Конструктор базового класса.
     *
     * @param engineWorkTime Время работы двигателя в секундах
     */
    protected Engine(double engineWorkTime) {
        if (engineWorkTime <= 0) {
            throw new IllegalArgumentException("Engine work time must be positive");
        }
        this.engineWorkTime = engineWorkTime;
    }

    /**
     * Получить время работы двигателя.
     *
     * @return Время работы в секундах
     */
    public double getEngineWorkTime() {
        return engineWorkTime;
    }

    /**
     * Вычисляет допустимое превышение температуры над температурой среды.
     *
     * @return Допустимое превышение температуры, °C
     */
    public double getAllowTemperature() {
        return ENGINE_WORK_MAX_TEMPERATURE - TEMPERATURE_MARGIN;
    }

    /**
     * Вычисляет полезную мощность двигателя для конкретного режима работы.
     * Переопределяется в подклассах для каждого режима (S1, S2, S3).
     *
     * @return Полезная мощность, Вт
     */
    public abstract double getUsefulPower();

    /**
     * Вычисляет потери мощности на основе номинальной мощности и КПД.
     *
     * @return Потери мощности, Вт
     */
    public double getPowerLoss() {
        return ENGINE_POWER * ((1 - ENGINE_EFFICIENCY) / ENGINE_EFFICIENCY);
    }

    /**
     * Вычисляет коэффициент теплоотдачи двигателя.
     * Коэффициент НЕ зависит от температуры.
     *
     * @return Коэффициент теплоотдачи, Вт/°C
     */
    public double getHeatTransferCoefficient() {
        return getPowerLoss() / getAllowTemperature();
    }

    /**
     * Вычисляет постоянную времени нагревания двигателя.
     * Постоянная времени НЕ зависит от температуры.
     *
     * @return Постоянная времени нагревания, с
     */
    public double getHeatingTimeConstant() {
        return (SPECIFIC_HEAT_CAPACITY_OF_COPPER * ENGINE_WEIGHT) / getHeatTransferCoefficient();
    }

    /**
     * Вычисляет установившееся превышение температуры.
     *
     * @return Установившееся превышение температуры, °C
     */
    public double getSteadyStateTemperatureRise() {
        return getPowerLoss() / getHeatTransferCoefficient();
    }

    /**
     * Вычисляет температуру двигателя в процессе нагревания (переходный процесс).
     * Предполагается, что начальная температура равна температуре окружающей среды.
     *
     * @param time Время с начала нагрева, с
     * @param envTemperature Температура окружающей среды, °C
     * @return Температура двигателя, °C
     */
    public double getEngineTemperatureTransientEquation(double time, double envTemperature) {
        return getEngineTemperatureTransientEquation(time, envTemperature, envTemperature);
    }

    /**
     * Вычисляет температуру двигателя в процессе нагревания (переходный процесс).
     * Позволяет задать начальную температуру, отличную от температуры окружающей среды.
     *
     * @param time Время с начала нагрева, с
     * @param initialTemp Начальная температура двигателя, °C
     * @param envTemperature Температура окружающей среды, °C
     * @return Температура двигателя, °C
     */
    public double getEngineTemperatureTransientEquation(double time, double initialTemp, double envTemperature) {
        double steadyStateRise = getSteadyStateTemperatureRise();
        double Tn = getHeatingTimeConstant();
        double expTerm = Math.exp(-time / Tn);

        // T(t) = T_окр + (T_уст - T_окр) × (1 - e^(-t/T_n)) + (T_0 - T_окр) × e^(-t/T_n)
        // Где T_0 - начальная температура (может быть != T_окр)
        return envTemperature + steadyStateRise * (1 - expTerm) + (initialTemp - envTemperature) * expTerm;
    }

    /**
     * Вычисляет температуру двигателя в процессе остывания (после выключения).
     *
     * @param timeSinceStop Время с момента остановки, с
     * @param initialTemp Начальная температура (на момент остановки), °C
     * @param envTemperature Температура окружающей среды, °C
     * @return Температура двигателя, °C
     */
    public double getStopEngineTemperatureTransientEquation(double timeSinceStop, double initialTemp, double envTemperature) {
        double Tn = getHeatingTimeConstant();
        double expTerm = Math.exp(-timeSinceStop / Tn);

        // T(t) = T_окр + (T_начальная - T_окр) × e^(-t/T_n)
        return envTemperature + (initialTemp - envTemperature) * expTerm;
    }
}
