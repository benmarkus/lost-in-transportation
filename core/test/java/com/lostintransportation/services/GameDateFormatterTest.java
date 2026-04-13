package com.lostintransportation.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;

class GameDateFormatterTest
{
    @Test
    void tick0_returnsStart() {
        LocalDateTime expected = GameSettings.STARTING_DATE.atStartOfDay();
        assertEquals(expected, GameDateFormatter.tickNumberToDate(0));
    }

    @Test
    void info_formatsDate() {
        // 8 ticks * 3 hours/tick = 24 hours.
        String expected = "2026 - 01 - 02 00:00";
        assertEquals(expected, GameDateFormatter.tickNumberToDateInfo(8));
    }
}
