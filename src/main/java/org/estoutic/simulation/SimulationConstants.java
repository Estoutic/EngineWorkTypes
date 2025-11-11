package org.estoutic.simulation;

/**
 * Константы для параметров симуляции и окружающей среды.
 */
public final class SimulationConstants {

    private SimulationConstants() {
        throw new AssertionError("Utility class should not be instantiated");
    }

    /** Температура окружающей среды (стандартная), °C */
    public static final double ENVIRONMENT_TEMP_STANDARD = 40.0;

    /** Температура окружающей среды (холодная), °C */
    public static final double ENVIRONMENT_TEMP_COLD = 20.0;

    /** Шаг времени для расчета, секунды */
    public static final double TIME_STEP_SECONDS = 10.0;

    // Константы для режима S3
    /** Количество циклов работы в режиме S3 */
    public static final int S3_NUMBER_OF_CYCLES = 5;

    /** Коэффициент времени работы в цикле (ПВ - продолжительность включения) */
    public static final double S3_DUTY_CYCLE_RATIO = 0.4; // 40% времени работы, 60% паузы
}
