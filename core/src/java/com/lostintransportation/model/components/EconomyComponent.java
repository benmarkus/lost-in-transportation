package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.TickingEntity;

public class EconomyComponent implements TickingEntity
{
    private final ProductionProfile   productionProfile;
    private final ConsumptionProfile  consumptionProfile;
    private final StorageComponent    inputStorage;
    private final StorageComponent    outputStorage;

    public EconomyComponent(Set<GoodsType> producedTypes, Set<GoodsType> consumedTypes) {
        this.productionProfile  = new ProductionProfile(producedTypes);
        this.consumptionProfile = new ConsumptionProfile(consumedTypes);
        this.inputStorage       = new StorageComponent(consumedTypes);
        this.outputStorage      = new StorageComponent(producedTypes);
    }

    @Override
    public void tick() {
        if (inputStorage.hasAny()) {
            List<Goods> consumables = inputStorage.takeAll();
            float satisfaction = consumptionProfile.consumeGoods(consumables);
            productionProfile.adjust(satisfaction);
        }

        outputStorage.store(productionProfile.produceGoods());
    }

    public StorageComponent getInputStorage() {
        return inputStorage;
    }

    public StorageComponent getOutputStorage() {
        return outputStorage;
    }
}
