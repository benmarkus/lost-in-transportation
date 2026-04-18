package com.lostintransportation.model.components;

import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EconomyComponentTest {

    @Test
    void tick_withEmptyInputStorage_producesAtDefaultRate() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.tick();
        int expected = (int) GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE;
        assertEquals(expected, economy.getOutputView().get(GoodsType.ORE).getAmount());
    }

    @Test
    void tick_withGoodsInInputStorage_producesAtDefaultRate() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.addToInputStorage(new Goods(GoodsType.PERSONNEL, 1));
        economy.tick();
        int expected = (int) GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE;
        assertEquals(expected, economy.getOutputView().get(GoodsType.ORE).getAmount());
    }

    @Test
    void tick_clearsInputStorageAfterConsumption() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.addToInputStorage(new Goods(GoodsType.PERSONNEL, 5));
        economy.tick();
        assertEquals(0, economy.getInputView().get(GoodsType.PERSONNEL).getAmount());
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
        for (int i = 0; i < cap + 5; i++) {
            economy.tick();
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
