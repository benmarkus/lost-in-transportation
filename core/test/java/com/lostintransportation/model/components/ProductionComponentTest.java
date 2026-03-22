package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ProductionComponentTest 
{
    @Test
    void produceGoods_returnsDefaultAmountsBeforeAnyAdjustment() {
        ProductionComponent production = new ProductionComponent(Set.of(GoodsType.ORE));
        List<Goods> goods = production.produceGoods();
        assertEquals(1, goods.size());
        int expected = (int) GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE;
        assertEquals(expected, goods.get(0).getAmount());
    }

    @Test
    void produceGoods_returnsDefaultAmountsAfterFullSatisfactionAdjust() {
        ProductionComponent production = new ProductionComponent(Set.of(GoodsType.ORE));
        production.adjust(1.0f);
        List<Goods> goods = production.produceGoods();
        int expected = (int) GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_ORE;
        assertEquals(expected, goods.get(0).getAmount());
    }

    @Test
    void produceGoods_returnsCorrectTypeForEachProducedType() {
        ProductionComponent production = new ProductionComponent(Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL));
        List<Goods> goods = production.produceGoods();
        assertEquals(2, goods.size());
        assertTrue(goods.stream().anyMatch(g -> g.getType() == GoodsType.ORE));
        assertTrue(goods.stream().anyMatch(g -> g.getType() == GoodsType.CRUDE_OIL));
    }

    @Test
    void adjust_zeroSatisfactionProducesZeroGoods() {
        ProductionComponent production = new ProductionComponent(Set.of(GoodsType.GRAIN));
        production.adjust(0f);
        List<Goods> goods = production.produceGoods();
        assertEquals(0, goods.get(0).getAmount());
    }

    @Test
    void adjust_halfSatisfactionProducesHalfDefaultRate() {
        ProductionComponent production = new ProductionComponent(Set.of(GoodsType.GRAIN));
        production.adjust(0.5f);
        int expected = (int) (GameSettings.GOODS_DEFAULT_PRODUCTION_RATE_GRAIN * 0.5f);
        assertEquals(expected, production.produceGoods().get(0).getAmount());
    }
}
