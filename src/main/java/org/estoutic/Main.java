package org.estoutic;

import org.estoutic.engine.EngineOne;
import org.estoutic.engine.EngineThree;
import org.estoutic.engine.EngineTwo;

public class Main {
    public static void main(String[] args) {
        GraphDrawer drawer = new GraphDrawer();

        EngineOne engineOne = new EngineOne();
        EngineTwo engineTwo = new EngineTwo();
        EngineThree engineThree = new EngineThree();

//        drawer.drawGraphic(engineOne.getDataset(),"Режим работы S1");

//        drawer.drawGraphicWithPhases(engineTwo.getDataset(), "Режим работы S2", engineTwo.engineWorkTime);

        drawer.drawGraphic(engineThree.getDataset(), "Режим работы S3");

    }


}