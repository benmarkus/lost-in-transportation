package com.lostintransportation.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Player;

class PlayerControllerTest {
    private static class FixedIncomePlayer extends Player {
        private final int totalIncome;
        private final int totalMaintenanceCost;

        FixedIncomePlayer(String name, int totalIncome, int totalMaintenanceCost) {
            super(name);
            this.totalIncome = totalIncome;
            this.totalMaintenanceCost = totalMaintenanceCost;
        }

        @Override
        public int getTotalIncome() {
            return totalIncome;
        }

        @Override
        public int getTotalMaintenanceCost() {
            return totalMaintenanceCost;
        }
    }

    @Test
    void tick_distributesMonthlyIncomeAcrossTicksWithoutLoss() {
        FixedIncomePlayer player = new FixedIncomePlayer("Tester", 100, 0);
        PlayerController controller = new PlayerController(player);
        int initialCapital = player.getCapital();

        for (int i = 0; i < GameSettings.TICKS_PER_MONTH; i++) {
            controller.tick();
        }

        assertEquals(initialCapital + 100, player.getCapital());
    }

    @Test
    void tick_distributesMonthlyMaintenanceAcrossTicksWithoutLoss() {
        FixedIncomePlayer player = new FixedIncomePlayer("Tester", 0, 8);
        PlayerController controller = new PlayerController(player);
        int initialCapital = player.getCapital();

        for (int i = 0; i < GameSettings.TICKS_PER_MONTH; i++) {
            controller.tick();
        }

        assertEquals(initialCapital - 8, player.getCapital());
    }
}
