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

    private int tickCounter;

    public EconomyComponent(Set<GoodsType> producedTypes, Set<GoodsType> consumedTypes) {
        this.productionComponent  = new ProductionComponent(producedTypes);
        this.consumptionComponent = new ConsumptionComponent(consumedTypes);
        this.inputStorage       = new StorageComponent(consumedTypes, GameSettings.ECONOMY_SITE_STORAGE_CAPACITY);
        this.outputStorage      = new StorageComponent(producedTypes, GameSettings.ECONOMY_SITE_STORAGE_CAPACITY);

        tickCounter = 0;
    }

    @Override
    public void tick() {
        productionComponent.calculateProductionValue();
        tickCounter++;
        if(tickCounter % 8 == 0){
            // lowkey adds 4x amount of goods for some reason and i cant find why
            outputStorage.store(productionComponent.produceGoods());
            // TODO: consumption
        }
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
