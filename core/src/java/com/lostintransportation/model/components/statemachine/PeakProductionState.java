package com.lostintransportation.model.components.statemachine;

import java.io.Serializable;

import com.lostintransportation.model.components.ProductionComponent;

public final class PeakProductionState implements ProductionState, Serializable
{
    @Override
    public ProductionState adjust(ProductionComponent pComponent){
        int t = pComponent.getTickCount();
        pComponent.setTickCount(t + 1);

        double maxP = pComponent.getMaxP();
        double bufferP = pComponent.getBufferP();
        double h = maxP - bufferP;

        pComponent.setCurrentP(h + bufferP * Math.sin(t * 0.1));
        
        return this;
    }

    @Override
    public String name() { return "PEAK"; }
}
