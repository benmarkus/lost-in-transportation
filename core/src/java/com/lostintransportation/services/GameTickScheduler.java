package com.lostintransportation.services;

import java.util.Objects;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.utils.TimedMethodScheduler;


public class GameTickScheduler
{
    private final TimedMethodScheduler scheduler;
    private final GameManager gameManager;
    private volatile GameSpeed gameSpeed;

    public GameTickScheduler(GameManager gameManager, TimedMethodScheduler scheduler) {
        Objects.requireNonNull(gameManager);
        this.gameManager = gameManager;
        this.scheduler = scheduler;
        this.gameSpeed = gameManager.getGameSpeed();
    }

    public GameTickScheduler(GameManager gameManager) {
        this(gameManager, new TimedMethodScheduler());
    }

    /**
     * Serves as the central API for {@link GameTickScheduler}.
     *
     * <p>Queries the encapsulated GameManager's GameSpeed field and sets execution schedule
     * based on the GameSpeed value read.</p>
     *
     */
    public synchronized void updateScheduling() {
        this.gameSpeed = gameManager.getGameSpeed();
        long remainingTime = scheduler.cancel();

        if (this.gameSpeed != GameSpeed.PAUSED) {
            long period = getTickRateInMilliseconds();
            long initialDelay = remainingTime > 0
                ? Math.max(this.gameSpeed.speed - remainingTime, 0)
                : period;
            scheduler.schedule(gameManager::tick, initialDelay, period);
        }
    }

    /**
     * Cancels any pending tick and shuts down the underlying executor thread.
     * Safe to call more than once.
     */
    public synchronized void shutdown() {
        scheduler.shutdown();
    }

    private int getTickRateInMilliseconds() {
        if (this.gameSpeed == GameSpeed.PAUSED) {
            return 0;
        }

        return 1000 / this.gameSpeed.speed;
    }
}
