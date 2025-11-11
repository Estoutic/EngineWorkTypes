package org.estoutic.engine;

public abstract class Engine {

    public final String ENGINE_TYPE = "АИР 90 LA8";
    public final double ENGINE_POWER = 750;  //Вт
    public final double ENGINE_EFFICIENCY = 0.7; // КПД
    public final double ENGINE_WEIGHT = 19.5; // Масса кг
    public final double ENGINE_LOSS_FACTOR = 0.5;
    public final int ENGINE_RPM = 750; // Об/мин
    public final double ENGINE_WORK_MAX_TEMPERATURE = 155;
    public final int ENGINE_ENV_CLASSIC_TEMPERATURE = 40;

    public final int SPECIFIC_HEAT_CAPACITY_OF_COPPER = 385;

    public Double engineWorkTime;

    public double getAllowTemperature(){
        return ENGINE_WORK_MAX_TEMPERATURE - 40;
    }

    abstract double getUsefulPower();


    // ИСПРАВЛЕНО: Потери мощности на основе НОМИНАЛЬНОЙ мощности
    public double getPowerLoss() {
        return ENGINE_POWER * ((1 - ENGINE_EFFICIENCY) / ENGINE_EFFICIENCY);
    }

    // ИСПРАВЛЕНО: Коэффициент теплоотдачи НЕ зависит от температуры
    public double getHeatTransferCoefficient() {
        return getPowerLoss() / getAllowTemperature();
    }

    // ИСПРАВЛЕНО: Постоянная времени нагревания НЕ зависит от температуры
    public double getHeatingTimeConstant() {
        return (SPECIFIC_HEAT_CAPACITY_OF_COPPER * ENGINE_WEIGHT) / getHeatTransferCoefficient();
    }

    // ИСПРАВЛЕНО: Установившееся превышение температуры
    public double getSteadyStateTemperatureRise() {
        return getPowerLoss() / getHeatTransferCoefficient();
    }

    // Переходный процесс при нагревании
    public double getEngineTemperatureTransientEquation(double time, double envTemperature) {
        double steadyStateRise = getSteadyStateTemperatureRise();
        double Tn = getHeatingTimeConstant();
        double expTerm = Math.exp(-time / Tn);

        // T(t) = (T_1 + T_env) * (1 - e^(-t/T_n)) + T_0 * e^(-t/T_n)
        // Предполагаем начальную температуру T_0 = T_env
        return (steadyStateRise + envTemperature) * (1 - expTerm) + envTemperature * expTerm;
    }

    public double getEngineTemperatureTransientEquation(double time, double initialTemp, double envTemperature) {
        double steadyStateRise = getSteadyStateTemperatureRise();
        double Tn = getHeatingTimeConstant();
        double expTerm = Math.exp(-time / Tn);

        // T(t) = T_окр + (T_уст - T_окр) × (1 - e^(-t/T_n)) + (T_0 - T_окр) × e^(-t/T_n)
        // Где T_0 - начальная температура (может быть != T_окр)
        return envTemperature + steadyStateRise * (1 - expTerm) + (initialTemp - envTemperature) * expTerm;
    }
}