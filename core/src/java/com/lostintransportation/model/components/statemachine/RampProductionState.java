package com.lostintransportation.model.components.statemachine;

import java.io.Serializable;

import com.lostintransportation.model.components.ProductionComponent;

public final class RampProductionState implements ProductionState, Serializable
{
    @Override
    public ProductionState adjust(ProductionComponent pComponent){
        int t = pComponent.getTickCount();
        pComponent.setTickCount(t + 1);
        
        if(t >= 56) {pComponent.setTickCount(0); return new PeakProductionState();}

        double baseP = pComponent.getBaseP();
        double maxP = pComponent.getMaxP();
        double bufferP = pComponent.getBufferP();

        double logistic_function = 1.0 / (1.0 + Math.exp(-0.15 * (t - 28)));

        pComponent.setCurrentP(baseP + (maxP - bufferP - baseP) * logistic_function);
        
        return this;
    }

    @Override
    public String name() { return "RAMP"; }
}
