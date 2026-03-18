package com.lostintransportation.model.components;

import java.util.List;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.interfaces.TickingEntity;

public class EconomyComponent implements TickingEntity
{
    private ProductionProfile   productionProfile;
    private ConsumptionProfile  consumptionProfile;
    private StorageComponent    storageComponent;

    public void tick() {
        this.consumptionProfile.consumeGoods(storageComponent.getConsumables());
        List<Goods> goodsProduced = this.productionProfile.produceGoods();
        storageComponent.add(goodsProduced);
    }
}
