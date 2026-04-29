package com.lostintransportation.model.components;

import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EconomyComponentTest {

    @Test
    void tick_withEmptyInputStorage_producesAtReducedRate() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        for (int i = 0; i < 8; i++) economy.updateProductionState();
        economy.facilityConsume();
        economy.produceGoods();
        int actual = economy.getOutputView().get(GoodsType.ORE).getAmount();
        int minExpected = (int)((GameSettings.BASE_PRODUCTION - GameSettings.PRODUCTION_BUFFER / 2) * 0.8f );
        int maxExpected = (int)((GameSettings.BASE_PRODUCTION + GameSettings.PRODUCTION_BUFFER / 2) * 1.0f );
        assertTrue(actual >= minExpected && actual <= maxExpected);
    }

    @Test
    void tick_withGoodsInInputStorage_producesAtDefaultRate() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.addToInputStorage(new Goods(GoodsType.PERSONNEL, 1000));
        for (int i = 0; i < 8; i++) economy.updateProductionState();
        economy.facilityConsume();
        economy.produceGoods();
        int actual = economy.getOutputView().get(GoodsType.ORE).getAmount();
        int minExpected = (int)(GameSettings.BASE_PRODUCTION - GameSettings.PRODUCTION_BUFFER / 2);
        int maxExpected = (int)(GameSettings.BASE_PRODUCTION + GameSettings.PRODUCTION_BUFFER / 2);
        assertTrue(actual >= minExpected && actual <= maxExpected);
    }

    @Test
    void tick_consumesGoodsFromInputStorage() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.addToInputStorage(new Goods(GoodsType.PERSONNEL, 1000));
        for (int i = 0; i < 8; i++) economy.updateProductionState();
        economy.facilityConsume();
        economy.produceGoods();
        int remaining = economy.getInputView().get(GoodsType.PERSONNEL).getAmount();
        assertTrue(remaining < 1000);
        assertTrue(economy.getInputAllowed().contains(GoodsType.PERSONNEL));
    }

    @Test
    void getInputView_isUnmodifiable() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        assertThrows(
            UnsupportedOperationException.class,
            () -> economy.getInputView().put(GoodsType.PERSONNEL, new Goods(GoodsType.PERSONNEL, 99))
        );
    }

    @Test
    void getInputStorage_allowsOnlyConsumedTypes() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        assertTrue(economy.getInputAllowed().contains(GoodsType.PERSONNEL));
        assertFalse(economy.getInputAllowed().contains(GoodsType.ORE));
    }

    @Test
    void getOutputStorage_allowsOnlyProducedTypes() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        assertTrue(economy.getOutputAllowed().contains(GoodsType.ORE));
        assertFalse(economy.getOutputAllowed().contains(GoodsType.PERSONNEL));
    }

    @Test
    void initialStorageCapacityMatchesSetting() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        assertEquals(GameSettings.ECONOMY_SITE_STORAGE_CAPACITY, economy.getInputStorageCapacity());
        assertEquals(GameSettings.ECONOMY_SITE_STORAGE_CAPACITY, economy.getOutputStorageCapacity());
    }

    @Test
    void outputStorage_capsAtCapacity() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        int cap = GameSettings.ECONOMY_SITE_STORAGE_CAPACITY;
        // Fill storage completely, then tick again — stored amount must not exceed cap
        for (int i = 1; i <= cap + 5; i++) {
            economy.updateProductionState();
            if (i % 8 == 0) economy.facilityConsume();
        economy.produceGoods();
        }
        assertTrue(economy.getOutputView().get(GoodsType.ORE).getAmount() <= cap);
    }

    @Test
    void expand_growsStorageCapacity() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        int inputBefore  = economy.getInputStorageCapacity();
        int outputBefore = economy.getOutputStorageCapacity();
        economy.expand(GameSettings.CITY_COMPONENT_GROWTH_FACTOR);
        assertTrue(economy.getInputStorageCapacity()  > inputBefore);
        assertTrue(economy.getOutputStorageCapacity() > outputBefore);
    }
}
