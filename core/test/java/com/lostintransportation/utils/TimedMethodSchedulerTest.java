package com.lostintransportation.utils;

import org.junit.jupiter.api.Test;

import com.lostintransportation.utils.TimedMethodScheduler;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TimedMethodSchedulerTest
{
    @Test
    void isScheduled_returnsFalse_initially() {
        TimedMethodScheduler scheduler = new TimedMethodScheduler();
        assertFalse(scheduler.isScheduled());
    }

    @Test
    void isScheduled_returnsTrue_afterSchedule() {
        TimedMethodScheduler scheduler = new TimedMethodScheduler();
        scheduler.schedule(() -> {}, Long.MAX_VALUE, Long.MAX_VALUE);
        assertTrue(scheduler.isScheduled());
        scheduler.cancel();
    }

    @Test
    void isScheduled_returnsFalse_afterCancel() {
        TimedMethodScheduler scheduler = new TimedMethodScheduler();
        scheduler.schedule(() -> {}, Long.MAX_VALUE, Long.MAX_VALUE);
        scheduler.cancel();
        assertFalse(scheduler.isScheduled());
    }

    @Test
    void cancel_returnsZero_whenNotScheduled() {
        TimedMethodScheduler scheduler = new TimedMethodScheduler();
        assertEquals(0, scheduler.cancel());
    }

    @Test
    void cancel_returnsPositiveRemainingTime_whenScheduled() {
        TimedMethodScheduler scheduler = new TimedMethodScheduler();
        scheduler.schedule(() -> {}, Long.MAX_VALUE, Long.MAX_VALUE);
        long remaining = scheduler.cancel();
        assertTrue(remaining > 0);
    }

    @Test
    void schedule_taskExecutesAndIncrementsCounter() throws InterruptedException {
        TimedMethodScheduler scheduler = new TimedMethodScheduler();
        AtomicInteger counter = new AtomicInteger(0);

        scheduler.schedule(counter::incrementAndGet, 0, 50);
        Thread.sleep(180);
        scheduler.cancel();

        assertTrue(counter.get() >= 3, "Expected at least 3 increments but got: " + counter.get());
    }
}
