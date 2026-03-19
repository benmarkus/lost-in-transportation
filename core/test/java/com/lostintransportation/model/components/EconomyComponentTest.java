package com.lostintransportation.model.components;

import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EconomyComponentTest {

    @Test
    void tick_withEmptyInputStorage_producesZeroGoods() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.tick();
        assertEquals(0, economy.getOutputStorage().view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void tick_withGoodsInInputStorage_producesAtDefaultRate() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.getInputStorage().store(new Goods(GoodsType.PERSONNEL, 1));
        economy.tick();
        int expected = (int) GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE;
        assertEquals(expected, economy.getOutputStorage().view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void tick_clearsInputStorageAfterConsumption() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        economy.getInputStorage().store(new Goods(GoodsType.PERSONNEL, 5));
        economy.tick();
        assertFalse(economy.getInputStorage().hasAny());
    }

    @Test
    void getInputStorage_allowsOnlyConsumedTypes() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        assertTrue(economy.getInputStorage().allowedTypes().contains(GoodsType.PERSONNEL));
        assertFalse(economy.getInputStorage().allowedTypes().contains(GoodsType.ORE));
    }

    @Test
    void getOutputStorage_allowsOnlyProducedTypes() {
        EconomyComponent economy = new EconomyComponent(Set.of(GoodsType.ORE), Set.of(GoodsType.PERSONNEL));
        assertTrue(economy.getOutputStorage().allowedTypes().contains(GoodsType.ORE));
        assertFalse(economy.getOutputStorage().allowedTypes().contains(GoodsType.PERSONNEL));
    }
}
