package org.estoutic;

import org.estoutic.engine.EngineOne;
import org.estoutic.engine.EngineThree;
import org.estoutic.engine.EngineTwo;
import org.estoutic.visualization.GraphDrawer;

/**
 * Главный класс приложения для моделирования температурных режимов работы электродвигателя.
 * Демонстрирует три стандартных режима работы: S1, S2 и S3.
 */
public class Main {

    public static void main(String[] args) {
        GraphDrawer drawer = new GraphDrawer();

        // Режим S1: Продолжительный режим работы
        EngineOne engineOne = new EngineOne();
        drawer.drawGraphic(
                engineOne.getDataset(),
                "Режим работы S1 (Продолжительный)"
        );

        // Режим S2: Кратковременный режим работы
        EngineTwo engineTwo = new EngineTwo();
        drawer.drawGraphicWithPhases(
                engineTwo.getDataset(),
                "Режим работы S2 (Кратковременный)",
                engineTwo.getEngineWorkTime()
        );

        // Режим S3: Повторно-кратковременный режим работы
        EngineThree engineThree = new EngineThree();
        drawer.drawGraphic(
                engineThree.getDataset(),
                String.format("Режим работы S3 (ПВ = %.0f%%)", engineThree.getDutyCyclePercentage())
        );

        // Вывод полезной мощности для каждого режима
        printEngineInfo(engineOne, "S1");
        printEngineInfo(engineTwo, "S2");
        printEngineInfo(engineThree, "S3");
    }

    /**
     * Выводит информацию о режиме работы двигателя.
     *
     * @param engine Экземпляр двигателя
     * @param modeName Название режима
     */
    private static void printEngineInfo(org.estoutic.engine.interfaces.EngineInterface engine, String modeName) {
        System.out.printf("Режим %s:%n", modeName);
        System.out.printf("  Полезная мощность: %.2f Вт%n", engine.getUsefulPower());
        System.out.printf("  Время работы: %.0f с (%.1f ч)%n",
                engine.getEngineWorkTime(),
                engine.getEngineWorkTime() / 3600.0);
        System.out.println();
    }
}
