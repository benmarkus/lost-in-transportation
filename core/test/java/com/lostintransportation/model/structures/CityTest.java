package com.lostintransportation.model.structures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;

class CityTest {
    @Test
    void tickProducesPersonnel() {
        City city = new City("C");
        for (int i = 0; i < 8; i++) city.updateProductionState();
        city.consumeGoods();
        city.produceGoods();
        assertTrue(city.getOutputView().get(GoodsType.PERSONNEL).getAmount() > 0);
    }

    @Test
    void spreadResultGrowsStorageCapacity() {
        City city = new City("C");
        int inputBefore  = city.getInputStorageCapacity();
        int outputBefore = city.getOutputStorageCapacity();
        city.spreadResult();
        assertTrue(city.getInputStorageCapacity()  > inputBefore);
        assertTrue(city.getOutputStorageCapacity() > outputBefore);
    }
}
