package com.lostintransportation.model.components.statemachine;

import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.components.ProductionComponent;

public final class IdleProductionState implements ProductionState, Serializable
{
    private final int idleDuration;
    private int idleTicks;

    public IdleProductionState(){
        int weeks = ThreadLocalRandom.current().nextInt(
            GameSettings.IDLE_WEEKS_MIN, 
            GameSettings.IDLE_WEEKS_MAX
        );
        this.idleDuration = weeks * 56;
        this.idleTicks = 0;
    }

    @Override
    public ProductionState adjust(ProductionComponent pComponent){
        idleTicks++;    

        double baseP = pComponent.getBaseP();
        double bufferP = pComponent.getBufferP();
        double currentP = pComponent.getCurrentP();

        if(currentP <= baseP) pComponent.setCurrentP(currentP + ThreadLocalRandom.current().nextDouble(1.0, bufferP/2));
        if(currentP > baseP) pComponent.setCurrentP(currentP - ThreadLocalRandom.current().nextDouble(1.0, bufferP/2));
        
        if(idleTicks >= idleDuration) {
            pComponent.setTickCount(0);
            return new RampProductionState();
        }

        return this;
    }

    @Override
    public String name() { return "IDLE"; }
}
