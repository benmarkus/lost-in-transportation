package com.lostintransportation.model.components.statemachine;

import java.io.Serializable;

import com.lostintransportation.model.components.ProductionComponent;

public final class ShockProductionState implements ProductionState, Serializable
{
    @Override
    public ProductionState adjust(ProductionComponent pComponent){
        int t = pComponent.getTickCount();
        pComponent.setTickCount(t + 1);
        
        if(t >= 56) {pComponent.setTickCount(0); return new RecoveryProductionState();}

        double maxP = pComponent.getMaxP();
        double minP = pComponent.getMinP();
        double bufferP = pComponent.getBufferP();

        double logistic_function = 1.0 / (1.0 + Math.exp(-0.15 * (t - 28)));

        pComponent.setCurrentP(minP + (maxP - bufferP - minP) * (1 - logistic_function));
        
        return this;
    }

    @Override
    public String name() { return "SHOCK"; }
}
