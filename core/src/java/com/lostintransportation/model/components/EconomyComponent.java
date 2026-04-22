package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.Set;
import java.util.Collections;
import java.util.EnumMap;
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
    
    private final int economyType;
    private int tickCounter;

    public EconomyComponent(Set<GoodsType> producedTypes, Set<GoodsType> consumedTypes) {
        tickCounter = 0;
        economyType = (int) producedTypes.stream().filter(t -> t != GoodsType.PERSONNEL).count();
        
        this.productionComponent  = new ProductionComponent(producedTypes);
        this.consumptionComponent = new ConsumptionComponent(consumedTypes);
        this.inputStorage       = new StorageComponent(consumedTypes, GameSettings.ECONOMY_SITE_STORAGE_CAPACITY);
        this.outputStorage      = new StorageComponent(producedTypes, GameSettings.ECONOMY_SITE_STORAGE_CAPACITY);
    }

    @Override
    public void tick() {
        tickCounter++;
        productionComponent.calculateProductionValue();

        if(tickCounter % 8 == 0){
            if(economyType == 0){
                consumptionComponent.cityConsume(inputStorage);
            } else{
                double productionValue = productionComponent.getCurrentP();

                consumptionComponent.facilityConsume(productionValue, inputStorage, economyType);
                float satisfaction = consumptionComponent.getSatisfaction();

                productionComponent.produceGoods(satisfaction, outputStorage);
            }
        }
    }

    public void addToInputStorage(Goods goods) {
        inputStorage.store(goods);
    }

    public void addToOutputStorage(Goods goods){
        outputStorage.store(goods);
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
        if(economyType == 0) return Collections.emptyMap();

        float currentP = (float) productionComponent.getCurrentP();

        Map<GoodsType, Float> view = new EnumMap<>(GoodsType.class);
        for(GoodsType type : productionComponent.allowedTypes()) {
            view.put(type, currentP);
        }
        
        return view;
    }

    public Set<GoodsType> getConsumptionAllowed() {
        return consumptionComponent.allowedTypes();
    }

    public Map<GoodsType, Float> getConsumptionView() {
        if(economyType == 0) return Collections.emptyMap();

        float goodsNeeded = (float)(productionComponent.getCurrentP() * 0.7);
        float personnelNeeded = (float)(productionComponent.getCurrentP() / (economyType == 1 ? 10 : 8));

        Map<GoodsType, Float> view = new EnumMap<>(GoodsType.class);
        for(GoodsType type : consumptionComponent.allowedTypes()) {
            if(type != GoodsType.PERSONNEL) view.put(type, goodsNeeded);
        }
        if(consumptionComponent.allowedTypes().contains(GoodsType.PERSONNEL)) {
            view.put(GoodsType.PERSONNEL, personnelNeeded);
        }

        return view;
    }

    public int getEconomyType(){
        return economyType;
    }

    public float getConsumptionSatisfaction(){
        return consumptionComponent.getSatisfaction();
    }

    public String getProductionStateName(){
        return productionComponent.getProductionStateName();
    }
}
