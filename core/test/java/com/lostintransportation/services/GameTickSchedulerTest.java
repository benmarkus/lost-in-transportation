package com.lostintransportation.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.utils.TimedMethodScheduler;

class GameTickSchedulerTest {
    static class TestManager extends GameManager {
        private final GameSpeed speed;
        
        TestManager(GameSpeed speed) { 
            super(new Logger("t", Logger.NONE)); 
            this.speed = speed; 
        }
        @Override public GameSpeed getGameSpeed() {
            return speed; 
        }
    }

    static class TestScheduler extends TimedMethodScheduler {
        long remaining;
        int calls;
        int shutdownCalls;
        long delay = -1;
        long period = -1;

        @Override 
        public synchronized long cancel() { 
            return remaining; 
        }
        @Override 
        public synchronized void schedule(Runnable t, long d, long p) { 
            calls++; 
            delay = d; 
            period = p; 
        }
        @Override 
        public synchronized void shutdown() { 
            shutdownCalls++; 
        }
    }

    @Test
    void paused_no_schedule() {
        TestScheduler s = new TestScheduler();
        GameTickScheduler g = new GameTickScheduler(new TestManager(GameSpeed.PAUSED), s);
        g.updateScheduling();
        assertEquals(0, s.calls);
    }

    @Test
    void ultrafast_sets_delay_and_period() {
        TestScheduler s = new TestScheduler();
        s.remaining = 1;
        GameTickScheduler g = new GameTickScheduler(new TestManager(GameSpeed.ULTRAFAST), s);
        g.updateScheduling();
        assertEquals(1, s.calls);
        assertEquals(3, s.delay);
        assertEquals(250, s.period);
    }

    @Test
    void normal_sets_1s_period() {
        TestScheduler s = new TestScheduler();
        GameTickScheduler g = new GameTickScheduler(new TestManager(GameSpeed.NORMAL), s);
        g.updateScheduling();
        assertEquals(1, s.calls);
        assertEquals(1000, s.delay);
        assertEquals(1000, s.period);
    }

    @Test
    void fast_clamps_delay_to_zero() {
        TestScheduler s = new TestScheduler();
        s.remaining = 5;
        GameTickScheduler g = new GameTickScheduler(new TestManager(GameSpeed.FAST), s);
        g.updateScheduling();
        assertEquals(0, s.delay);
        assertEquals(500, s.period);
    }

    @Test
    void shutdown_calls_scheduler() {
        TestScheduler s = new TestScheduler();
        GameTickScheduler g = new GameTickScheduler(new TestManager(GameSpeed.NORMAL), s);
        g.shutdown();
        assertEquals(1, s.shutdownCalls);
    }

    @Test
    void null_manager_throws() {
        TestScheduler s = new TestScheduler();
        assertThrows(NullPointerException.class, () -> new GameTickScheduler(null, s));
    }
}