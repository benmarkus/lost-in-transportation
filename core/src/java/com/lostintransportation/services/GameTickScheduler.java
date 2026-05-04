package com.lostintransportation.services;

import java.util.Objects;

import com.lostintransportation.controller.interfaces.TickController;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.utils.TimedMethodScheduler;


public class GameTickScheduler
{
    private final TimedMethodScheduler scheduler;
    private final TickController tickable;

    public GameTickScheduler(TickController tickable, TimedMethodScheduler scheduler) {
        Objects.requireNonNull(tickable);
        this.tickable = tickable;
        this.scheduler = scheduler;
    }

    public GameTickScheduler(TickController tickable) {
        this(tickable, new TimedMethodScheduler());
    }

    public synchronized void updateScheduling(GameSpeed speed) {
        long remainingTime = scheduler.cancel();

        if (speed != GameSpeed.PAUSED) {
            long period = getTickRateInMilliseconds(speed);
            long initialDelay = remainingTime > 0
                ? Math.max(speed.speed - remainingTime, 0)
                : period;
            scheduler.schedule(() -> tickable.tick(), initialDelay, period);
        }
    }

    /**
     * Cancels any pending tick and shuts down the underlying executor thread.
     * Safe to call more than once.
     */
    public synchronized void shutdown() {
        scheduler.shutdown();
    }

    private int getTickRateInMilliseconds(GameSpeed speed) {
        return 1000 / speed.speed;
    }
}
