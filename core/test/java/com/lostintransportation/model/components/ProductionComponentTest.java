package com.lostintransportation.model.components;

import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ProductionComponentTest 
{
    @Test
    void produceGoods_storesDefaultAmountSatisfied() {
	    ProductionComponent production = new ProductionComponent(Set.of(GoodsType.ORE));
	    StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 10000);
	    production.produceGoods(1.0f, storage);
        int expected = (int) GameSettings.BASE_PRODUCTION;
        assertEquals(expected, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void produceGoods_storesReducedAmountUnsatisfied() {
	    ProductionComponent production = new ProductionComponent(Set.of(GoodsType.ORE));
	    StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 10000);
	    production.produceGoods(0.7f, storage);
        int expected = (int) (GameSettings.BASE_PRODUCTION * 0.7f);
        assertEquals(expected, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void produceGoods_storesDefaultAmountForMultipleGoodsSatisfied() {
	    ProductionComponent production = new ProductionComponent(Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL));
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL), 10000);
        production.produceGoods(1.0f, storage);
	    int expected = (int) GameSettings.BASE_PRODUCTION;
        assertEquals(expected, storage.view().get(GoodsType.ORE).getAmount());
        assertEquals(expected, storage.view().get(GoodsType.CRUDE_OIL).getAmount());
    }

    @Test
    void produceGoods_storesDefaultAmountForMultipleGoodsUnsatisfied() {
	    ProductionComponent production = new ProductionComponent(Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL));
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL), 10000);
        production.produceGoods(0.7f, storage);
	    int expected = (int) (GameSettings.BASE_PRODUCTION * 0.7f);
        assertEquals(expected, storage.view().get(GoodsType.ORE).getAmount());
        assertEquals(expected, storage.view().get(GoodsType.CRUDE_OIL).getAmount());
    }
}
