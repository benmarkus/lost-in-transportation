package com.lostintransportation.model.components.statemachine;

import java.io.Serializable;

import com.lostintransportation.model.components.ProductionComponent;

public final class IdleProductionState implements ProductionState, Serializable
{
    @Override
    public ProductionState adjust(ProductionComponent pComponent){
        pComponent.setCurrentP(pComponent.getBaseP());
        
        return this;
    }

    @Override
    public String name() { return "IDLE"; }
}
