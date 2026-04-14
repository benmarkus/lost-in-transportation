package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.List;
import java.util.Set;
import java.util.Map;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.TickingEntity;

public class EconomyComponent implements TickingEntity, Serializable
{
    private final ProductionComponent   productionComponent;
    private final ConsumptionComponent  consumptionComponent;
    private final StorageComponent      inputStorage;
    private final StorageComponent      outputStorage;

    public EconomyComponent(Set<GoodsType> producedTypes, Set<GoodsType> consumedTypes) {
        this.productionComponent  = new ProductionComponent(producedTypes);
        this.consumptionComponent = new ConsumptionComponent(consumedTypes);
        this.inputStorage       = new StorageComponent(consumedTypes, GameSettings.ECONOMY_SITE_STORAGE_CAPACITY);
        this.outputStorage      = new StorageComponent(producedTypes, GameSettings.ECONOMY_SITE_STORAGE_CAPACITY);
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

    public void addToInputStorage(Goods goods) {
        inputStorage.store(goods);
    }

    /**
     * Expands economy throughput by scaling current production/consumption rates.
     *
     * @param factor multiplicative growth factor
     */
    public void expand(float factor) {
        if (factor <= 0f) {
            return;
        }
        productionComponent.grow(factor);
        consumptionComponent.grow(factor);
        inputStorage.grow(factor);
        outputStorage.grow(factor);
    }

    public Goods takeFromOutputStorage(GoodsType type){
        return outputStorage.take(type);
    }

    public Goods takeFromOutputStorage(GoodsType type, int maxAmount) {
        return outputStorage.take(type, maxAmount);
    }

    public Set<GoodsType> getInputAllowed() {
        return inputStorage.allowedTypes();
    }

    public Set<GoodsType> getOutputAllowed() {
        return outputStorage.allowedTypes();
    }

    public int getInputStorageCapacity()  { 
        return inputStorage.getCapacity(); 
    }
    public int getOutputStorageCapacity() { 
        return outputStorage.getCapacity(); 
    }

    public Map<GoodsType, Goods> getInputView() {
        return inputStorage.view();
    }

    public Map<GoodsType, Goods> getOutputView() {
        return outputStorage.view();
    }

    public Set<GoodsType> getProductionAllowed() {
        return productionComponent.allowedTypes();
    }

    public Map<GoodsType, Float> getProductionView() {
        return productionComponent.viewRates();
    }

    public Set<GoodsType> getConsumptionAllowed() {
        return consumptionComponent.allowedTypes();
    }

    public Map<GoodsType, Float> getConsumptionView() {
        return consumptionComponent.viewRates();
    }
}
