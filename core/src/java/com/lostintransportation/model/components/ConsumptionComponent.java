package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class ConsumptionComponent implements Serializable
{
    private final GoodsProfile goodsProfile;
    
    private float satisfaction;

    public ConsumptionComponent(Set<GoodsType> consumedTypes) {
        this.goodsProfile = GoodsProfile.of(consumedTypes);
    }

    public void facilityConsume(double productionValue, StorageComponent inputStorage, int economyType){
        int personnelNeeded = economyType == 1 ? (int)(productionValue/10) : (int)(productionValue/8);
        int goodsNeeded = (int)(productionValue * 0.7);
        boolean satisfied = true;

        Goods personnelTaken = inputStorage.take(GoodsType.PERSONNEL, personnelNeeded);
        if(personnelTaken.getAmount() < personnelNeeded) satisfied = false;

        for(GoodsType good : goodsProfile.allowedTypes()){
            if(good != GoodsType.PERSONNEL){
                Goods goodsTaken = inputStorage.take(good, goodsNeeded);
                if(goodsTaken.getAmount() < goodsNeeded) satisfied = false;
            }
        }

        satisfaction = satisfied ? 1.0f : 0.8f;
    }

    public void cityConsume(StorageComponent inputStorage){
        int totalEaten = 0;

        for(GoodsType good : goodsProfile.allowedTypes()){
            Goods current = inputStorage.view().get(good);
            int eaten = current.getAmount() / 7;
            inputStorage.take(good, eaten);
            totalEaten += eaten;
        }

        satisfaction = (float)(totalEaten / 4.0f);
    }

    public void grow(float factor) {
        this.goodsProfile.scaleCurrent(factor);
    }

    public Set<GoodsType> allowedTypes() {
        return goodsProfile.allowedTypes();
    }

    public Map<GoodsType, Float> viewRates() {
        return goodsProfile.asUnmodifiableMap();
    }

    public float getSatisfaction(){
        return satisfaction;
    }
}
