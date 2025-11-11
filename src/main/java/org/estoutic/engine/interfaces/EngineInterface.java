package org.estoutic.engine.interfaces;

import org.jfree.data.xy.XYSeriesCollection;

/**
 * Интерфейс для двигателей, определяющий основные операции по получению данных для визуализации.
 */
public interface EngineInterface {

    /**
     * Генерирует набор данных для построения графика зависимости температуры от времени.
     *
     * @return Коллекция серий данных XY для построения графика
     */
    XYSeriesCollection getDataset();

    /**
     * Получить полезную мощность двигателя для данного режима работы.
     *
     * @return Полезная мощность, Вт
     */
    double getUsefulPower();

    /**
     * Получить время работы двигателя.
     *
     * @return Время работы, с
     */
    double getEngineWorkTime();
}
