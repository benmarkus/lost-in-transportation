package com.lostintransportation.utils;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.lostintransportation.services.GameTickScheduler;

/**
 * Schedules a {@link Runnable} for repeated fixed-rate execution.
 *
 * <p>Wraps a {@link ScheduledExecutorService} and tracks the active
 * {@link java.util.concurrent.ScheduledFuture} so callers can cancel
 * and reschedule without managing the executor directly.</p>
 *
 * <p>A custom executor can be injected via the constructor for testing.</p>
 *
 * @see GameTickScheduler
 */
public class TimedMethodScheduler
{
    private final ScheduledExecutorService executor;
    private volatile ScheduledFuture<?> future;

    public TimedMethodScheduler(ScheduledExecutorService executor) {
        this.executor = executor;
    }

    public TimedMethodScheduler() {
        this(Executors.newSingleThreadScheduledExecutor());
    }

    public synchronized void schedule(Runnable task, long initialDelay, long period) {
        this.future = executor.scheduleAtFixedRate(
            task,
            initialDelay,
            period,
            TimeUnit.MILLISECONDS
        );
    }

    /**
     * Cancels the current scheduled execution and queries the time remaining to provide
     * a smooth transition between schedule changes.
     *
     * @return the time remaining until the next execution in the current schedule or
     * 0, if there's no task scheduled for execution.
     */
    public synchronized long cancel() {
        if (!isScheduled()) {
            return 0;
        }

        long remaining = this.future.getDelay(TimeUnit.MILLISECONDS);
        this.future.cancel(true);
        this.future = null;

        return remaining;
    }

    public boolean isScheduled() {
        return this.future != null;
    }

    /**
     * Cancels any pending task and shuts down the underlying executor,
     * releasing its background thread.
     * Safe to call more than once.
     */
    public synchronized void shutdown() {
        cancel();
        executor.shutdownNow();
    }
}
