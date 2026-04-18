package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.components.statemachine.IdleProductionState;
import com.lostintransportation.model.components.statemachine.ProductionState;
import com.lostintransportation.model.components.statemachine.RampProductionState;
import com.lostintransportation.model.components.statemachine.ShockProductionState;
import com.lostintransportation.model.enums.GoodsType;

public class ProductionComponent implements Serializable
{
    private final GoodsProfile goodsProfile;

    private double baseP;
    private double maxP;
    private double minP;
    private double bufferP;
    private double currentP;
    private int tickCounter;

    private ProductionState productionState;

    public ProductionComponent(Set<GoodsType> producedTypes) {
        this.goodsProfile = GoodsProfile.of(producedTypes);

        this.baseP = GameSettings.BASE_PRODUCTION;
        this.maxP = GameSettings.MAX_PRODUCTION;
        this.minP = GameSettings.MIN_PRODUCTION;
        this.bufferP = GameSettings.PRODUCTION_BUFFER;
        this.tickCounter = 0;

        this.productionState = new IdleProductionState();
    }

    public void calculateProductionValue(){
        productionState.adjust(this);
    }

    public void produceGoods(float satisfaction, StorageComponent outputStorage) {
        for(GoodsType good : goodsProfile.allowedTypes()){
            Goods goodProduced = new Goods(good, (int)(currentP * satisfaction));
            outputStorage.store(goodProduced);
        }
    }

    public Set<GoodsType> allowedTypes() {
        return goodsProfile.allowedTypes();
    }

    public Map<GoodsType, Float> viewRates() {
        return goodsProfile.asUnmodifiableMap();
    }

    public void startRamp(){ productionState = new RampProductionState(); }

    public void startShock(){ productionState = new ShockProductionState(); }

    public double getBaseP() { return baseP; }

    public double getMaxP() { return maxP; }

    public double getMinP() { return minP; }

    public double getBufferP() { return bufferP; }

    public double getCurrentP() { return currentP; }

    public int getTickCount() { return tickCounter; }

    public void setTickCount(int tickCount) { tickCounter = tickCount; }

    public void setCurrentP(double pV) { currentP = pV; }

}
