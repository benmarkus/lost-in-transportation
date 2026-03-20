package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.TickingEntity;

public class EconomyComponent implements TickingEntity
{
    private final ProductionComponent   productionComponent;
    private final ConsumptionComponent  consumptionComponent;
    private final StorageComponent      inputStorage;
    private final StorageComponent      outputStorage;

    public EconomyComponent(Set<GoodsType> producedTypes, Set<GoodsType> consumedTypes) {
        this.productionComponent  = new ProductionComponent(producedTypes);
        this.consumptionComponent = new ConsumptionComponent(consumedTypes);
        this.inputStorage       = new StorageComponent(consumedTypes);
        this.outputStorage      = new StorageComponent(producedTypes);
    }

    @Override
    public void tick() {
        if (inputStorage.hasAny()) {
            List<Goods> consumables = inputStorage.takeAll();
            float satisfaction = consumptionComponent.consumeGoods(consumables);
            productionComponent.adjust(satisfaction);
        }

        outputStorage.store(productionComponent.produceGoods());
    }

    public StorageComponent getInputStorage() {
        return inputStorage;
    }

    public StorageComponent getOutputStorage() {
        return outputStorage;
    }

    public ProductionComponent getProductionComponent() {
        return productionComponent;
    }

    public ConsumptionComponent getConsumptionComponent() {
        return consumptionComponent;
    }
}
