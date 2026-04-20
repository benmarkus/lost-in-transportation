package com.lostintransportation.model.components.statemachine;

import java.io.Serializable;

import com.lostintransportation.model.components.ProductionComponent;

public final class RecoveryProductionState implements ProductionState, Serializable
{
    @Override
    public ProductionState adjust(ProductionComponent pComponent){
        int t = pComponent.getTickCount();
        pComponent.setTickCount(t + 1);
        
        if(t >= 28) {pComponent.setTickCount(0); return new IdleProductionState();}

        double baseP = pComponent.getBaseP();
        double minP = pComponent.getMinP();

        double logistic_function = 1.0 / (1.0 + Math.exp(-0.15 * (t - 14)));

        pComponent.setCurrentP(minP + (baseP - minP) * logistic_function);
        
        return this;
    }

    @Override
    public String name() { return "RECOVERY"; }
}
