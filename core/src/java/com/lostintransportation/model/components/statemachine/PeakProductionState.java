package com.lostintransportation.model.components.statemachine;

import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.components.ProductionComponent;

public final class PeakProductionState implements ProductionState, Serializable
{
    private final int peakDuration;
    private int peakTicks;

    public PeakProductionState(){
        int weeks = ThreadLocalRandom.current().nextInt(
            GameSettings.PEAK_WEEKS_MIN, 
            GameSettings.PEAK_WEEKS_MAX
        );
        this.peakDuration = weeks * 56;
        this.peakTicks = 0;
    }

    @Override
    public ProductionState adjust(ProductionComponent pComponent){
        peakTicks++;

        double maxP = pComponent.getMaxP();
        double bufferP = pComponent.getBufferP();
        double h = maxP - bufferP;

        pComponent.setCurrentP(h + bufferP * Math.sin(peakTicks * 0.1));

        if(peakTicks >= peakDuration) {
            pComponent.setTickCount(0);
            return new ShockProductionState();
        }
        
        return this;
    }

    @Override
    public String name() { return "PEAK"; }
}
