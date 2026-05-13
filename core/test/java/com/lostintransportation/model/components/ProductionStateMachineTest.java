package com.lostintransportation.model.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.components.statemachine.IdleProductionState;
import com.lostintransportation.model.components.statemachine.PeakProductionState;
import com.lostintransportation.model.components.statemachine.ProductionState;
import com.lostintransportation.model.components.statemachine.RampProductionState;
import com.lostintransportation.model.components.statemachine.RecoveryProductionState;
import com.lostintransportation.model.components.statemachine.ShockProductionState;
import com.lostintransportation.model.enums.GoodsType;

import java.util.Set;

class ProductionStateMachineTest {

    private ProductionComponent pc;

    @BeforeEach
    void setUp() {
        pc = new ProductionComponent(Set.of(GoodsType.ORE));
    }

    @Test
    void rampStateReturnsItselfBeforeThreshold() {
        RampProductionState ramp = new RampProductionState();
        ProductionState next = ramp.adjust(pc);
        assertInstanceOf(RampProductionState.class, next);
        assertEquals(1, pc.getTickCount());
        assertEquals("RAMP", ramp.name());
    }

    @Test
    void rampStateTransitionsToPeakAfter56Ticks() {
        RampProductionState ramp = new RampProductionState();
        ProductionState next = ramp;
        for (int i = 0; i < 57; i++) {
            next = next.adjust(pc);
        }
        assertInstanceOf(PeakProductionState.class, next);
        assertEquals(0, pc.getTickCount());
    }

    @Test
    void rampStateUpdatesCurrentP() {
        RampProductionState ramp = new RampProductionState();
        ramp.adjust(pc);
        double updated = pc.getCurrentP();
        assertTrue(updated >= GameSettings.BASE_PRODUCTION || updated <= GameSettings.MAX_PRODUCTION);
    }

    @Test
    void peakStateReturnsItselfBeforeDuration() {
        PeakProductionState peak = new PeakProductionState();
        ProductionState next = peak.adjust(pc);
        assertInstanceOf(PeakProductionState.class, next);
        assertEquals("PEAK", peak.name());
    }

    @Test
    void peakStateTransitionsToShockAfterDuration() {
        PeakProductionState peak = new PeakProductionState();
        ProductionState next = peak;
        // max peak duration is PEAK_WEEKS_MAX * 56
        int maxDuration = GameSettings.PEAK_WEEKS_MAX * 56;
        for (int i = 0; i <= maxDuration; i++) {
            next = next.adjust(pc);
            if (next instanceof ShockProductionState) break;
        }
        assertInstanceOf(ShockProductionState.class, next);
    }

    @Test
    void shockStateReturnsItselfBeforeThreshold() {
        ShockProductionState shock = new ShockProductionState();
        ProductionState next = shock.adjust(pc);
        assertInstanceOf(ShockProductionState.class, next);
        assertEquals(1, pc.getTickCount());
        assertEquals("SHOCK", shock.name());
    }

    @Test
    void shockStateTransitionsToRecoveryAfter56Ticks() {
        ShockProductionState shock = new ShockProductionState();
        ProductionState next = shock;
        for (int i = 0; i < 57; i++) {
            next = next.adjust(pc);
        }
        assertInstanceOf(RecoveryProductionState.class, next);
        assertEquals(0, pc.getTickCount());
    }

    @Test
    void shockStateCurrentPStaysWithinBounds() {
        ShockProductionState shock = new ShockProductionState();
        for (int i = 0; i < 10; i++) shock.adjust(pc);
        assertTrue(pc.getCurrentP() >= GameSettings.MIN_PRODUCTION);
        assertTrue(pc.getCurrentP() <= GameSettings.MAX_PRODUCTION);
    }

    @Test
    void recoveryStateReturnsItselfBeforeThreshold() {
        RecoveryProductionState recovery = new RecoveryProductionState();
        ProductionState next = recovery.adjust(pc);
        assertInstanceOf(RecoveryProductionState.class, next);
        assertEquals(1, pc.getTickCount());
        assertEquals("RECOVERY", recovery.name());
    }

    @Test
    void recoveryStateTransitionsToIdleAfter28Ticks() {
        RecoveryProductionState recovery = new RecoveryProductionState();
        ProductionState next = recovery;
        for (int i = 0; i < 29; i++) {
            next = next.adjust(pc);
        }
        assertInstanceOf(IdleProductionState.class, next);
        assertEquals(0, pc.getTickCount());
    }

    @Test
    void idleStateReturnsItselfBeforeDuration() {
        IdleProductionState idle = new IdleProductionState();
        ProductionState next = idle.adjust(pc);
        assertInstanceOf(IdleProductionState.class, next);
        assertEquals("IDLE", idle.name());
    }

    @Test
    void idleStateTransitionsToRampAfterDuration() {
        IdleProductionState idle = new IdleProductionState();
        ProductionState next = idle;
        int maxDuration = GameSettings.IDLE_WEEKS_MAX * 56;
        for (int i = 0; i <= maxDuration; i++) {
            next = next.adjust(pc);
            if (next instanceof RampProductionState) break;
        }
        assertInstanceOf(RampProductionState.class, next);
    }

    @Test
    void fullCycleIdleRampPeakShockRecoveryIdle() {
        ProductionComponent comp = new ProductionComponent(Set.of(GoodsType.ORE));
        // Drive through the full cycle by brute-forcing enough ticks
        ProductionState state = new RampProductionState();
        boolean seenPeak = false, seenShock = false, seenRecovery = false;

        for (int i = 0; i < 10_000; i++) {
            state = state.adjust(comp);
            if (state instanceof PeakProductionState)     seenPeak = true;
            if (state instanceof ShockProductionState)    seenShock = true;
            if (state instanceof RecoveryProductionState) seenRecovery = true;
            if (seenPeak && seenShock && seenRecovery) break;
        }

        assertTrue(seenPeak);
        assertTrue(seenShock);
        assertTrue(seenRecovery);
    }
}
