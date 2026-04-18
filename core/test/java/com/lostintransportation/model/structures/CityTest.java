package com.lostintransportation.model.structures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;

class CityTest {
    @Test
    void changePopulationClampsToZero() {
        City city = new City("C");
        city.changePopulation((a, b) -> a - b, Integer.MAX_VALUE);
        assertEquals(0, city.getPopulation());
    }

    @Test
    void changePopulationClampsToMax() {
        City city = new City("C");
        city.changePopulation((a, b) -> GameSettings.CITY_MAX_POPULATION + 1, 0);
        assertEquals(GameSettings.CITY_MAX_POPULATION, city.getPopulation());
        assertTrue(city.isAtMaxPopulation());
    }

    @Test
    void spreadFalseBelowMax() {
        City city = new City("C");
        city.changePopulation((a, b) -> 1, 0);
        assertFalse(city.spread());
    }

    @Test
    void tickProducesPersonnel() {
        City city = new City("C");
        for(int i = 0; i < 8; i++) city.tick();
        assertTrue(city.getOutputView().get(GoodsType.PERSONNEL).getAmount() > 0);
    }

    @Test
    void spreadResultGrowsStorageCapacity() {
        City city = new City("C");
        city.changePopulation((a, b) -> GameSettings.CITY_MAX_POPULATION, 0);
        int inputBefore  = city.getInputStorageCapacity();
        int outputBefore = city.getOutputStorageCapacity();
        city.spreadResult();
        assertTrue(city.getInputStorageCapacity()  > inputBefore);
        assertTrue(city.getOutputStorageCapacity() > outputBefore);
    }
}