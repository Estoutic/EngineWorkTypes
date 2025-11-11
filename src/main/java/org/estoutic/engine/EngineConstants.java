package org.estoutic.engine;

/**
 * Физические константы двигателя АИР 90 LA8.
 * Все значения основаны на технической документации.
 */
public final class EngineConstants {

    private EngineConstants() {
        throw new AssertionError("Utility class should not be instantiated");
    }

    /** Тип двигателя */
    public static final String ENGINE_TYPE = "АИР 90 LA8";

    /** Номинальная мощность двигателя, Вт */
    public static final double ENGINE_POWER = 750.0;

    /** Коэффициент полезного действия (КПД) */
    public static final double ENGINE_EFFICIENCY = 0.7;

    /** Масса двигателя, кг */
    public static final double ENGINE_WEIGHT = 19.5;

    /** Коэффициент потерь */
    public static final double ENGINE_LOSS_FACTOR = 0.5;

    /** Номинальная скорость вращения, об/мин */
    public static final int ENGINE_RPM = 750;

    /** Максимальная рабочая температура, °C */
    public static final double ENGINE_WORK_MAX_TEMPERATURE = 155.0;

    /** Удельная теплоемкость меди, Дж/(кг·°C) */
    public static final int SPECIFIC_HEAT_CAPACITY_OF_COPPER = 385;

    /** Допустимое превышение температуры над температурой среды, °C */
    public static final double TEMPERATURE_MARGIN = 40.0;
}
