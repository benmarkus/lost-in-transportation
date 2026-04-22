package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StorageComponentTest {

    @Test
    void hasAny_returnsFalseWhenEmpty() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        assertFalse(storage.hasAny());
    }

    @Test
    void hasAny_returnsTrueAfterStoringNonZeroGoods() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        storage.store(new Goods(GoodsType.ORE, 5));
        assertTrue(storage.hasAny());
    }

    @Test
    void store_setsAmountForAllowedType() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        storage.store(new Goods(GoodsType.ORE, 10));
        assertEquals(10, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void store_addsAmountForSameTypeInsteadOfOverwriting() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        storage.store(new Goods(GoodsType.ORE, 4));
        storage.store(new Goods(GoodsType.ORE, 6));
        assertEquals(10, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void store_throwsForDisallowedType() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        assertThrows(IllegalArgumentException.class, () -> storage.store(new Goods(GoodsType.GRAIN, 5)));
    }

    @Test
    void store_clampsTotalAtCapacity() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 10);
        storage.store(new Goods(GoodsType.ORE, 7));
        storage.store(new Goods(GoodsType.ORE, 8));
        assertEquals(10, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void remaining_reflectsAvailableCapacity() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 10);
        storage.store(new Goods(GoodsType.ORE, 3));
        assertEquals(7, storage.remaining(GoodsType.ORE));
    }

    @Test
    void takeLimited_takesOnlyUpToMaxAmount() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        storage.store(new Goods(GoodsType.ORE, 8));
        Goods taken = storage.take(GoodsType.ORE, 5);
        assertEquals(5, taken.getAmount());
        assertEquals(3, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void takeLimited_takesAllWhenMaxExceedsStored() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        storage.store(new Goods(GoodsType.ORE, 4));
        Goods taken = storage.take(GoodsType.ORE, 10);
        assertEquals(4, taken.getAmount());
        assertEquals(0, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void grow_scalesCapacityByFactor() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 10);
        storage.grow(2.0f);
        assertEquals(20, storage.getCapacity());
    }

    @Test
    void grow_doesNotShrinkExistingContents() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 10);
        storage.store(new Goods(GoodsType.ORE, 10));
        storage.grow(2.0f);
        assertEquals(20, storage.getCapacity());
        assertEquals(10, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void storeList_storesAllGoods() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE, GoodsType.GRAIN), 100);
        storage.store(List.of(new Goods(GoodsType.ORE, 3), new Goods(GoodsType.GRAIN, 7)));
        assertEquals(3, storage.view().get(GoodsType.ORE).getAmount());
        assertEquals(7, storage.view().get(GoodsType.GRAIN).getAmount());
    }

    @Test
    void take_returnsStoredGoodsAndResetsToZero() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        storage.store(new Goods(GoodsType.ORE, 8));
        Goods taken = storage.take(GoodsType.ORE);
        assertEquals(8, taken.getAmount());
        assertEquals(0, storage.view().get(GoodsType.ORE).getAmount());
    }

    @Test
    void take_throwsForDisallowedType() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        assertThrows(IllegalArgumentException.class, () -> storage.take(GoodsType.GRAIN));
    }

    @Test
    void takeAll_returnsAllGoodsAndResetsEachToZero() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE, GoodsType.METAL), 100);
        storage.store(new Goods(GoodsType.ORE, 4));
        storage.store(new Goods(GoodsType.METAL, 6));

        List<Goods> taken = storage.takeAll();
        int oreAmount   = taken.stream().filter(g -> g.getType() == GoodsType.ORE).mapToInt(Goods::getAmount).sum();
        int metalAmount = taken.stream().filter(g -> g.getType() == GoodsType.METAL).mapToInt(Goods::getAmount).sum();

        assertEquals(4, oreAmount);
        assertEquals(6, metalAmount);
        assertFalse(storage.hasAny());
    }

    @Test
    void view_isUnmodifiable() {
        StorageComponent storage = new StorageComponent(Set.of(GoodsType.ORE), 100);
        assertThrows(UnsupportedOperationException.class,
            () -> storage.view().put(GoodsType.ORE, new Goods(GoodsType.ORE, 1)));
    }
}
