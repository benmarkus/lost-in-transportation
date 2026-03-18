package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.TickingEntity;

public class EconomyComponent implements TickingEntity
{
    private ProductionProfile   productionProfile;
    private ConsumptionProfile  consumptionProfile;
    private StorageComponent    storageComponent;

    public EconomyComponent(Set<GoodsType> producedTypes, Set<GoodsType> consumedTypes) {
        this.productionProfile  = new ProductionProfile(producedTypes);
        this.consumptionProfile = new ConsumptionProfile(consumedTypes);
        this.storageComponent   = new StorageComponent(productionProfile, consumptionProfile);
    }

    public void tick() {
        if (this.storageComponent.hasConsumables()) {
            List<Goods> consumables = storageComponent.takeAllConsumable();
            float satisfaction = this.consumptionProfile.consumeGoods(consumables);
            this.productionProfile.adjust(satisfaction);
        }

        List<Goods> goodsProduced = this.productionProfile.produceGoods();
        storageComponent.storeProduced(goodsProduced);
    }
}
