package com.lostintransportation.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.lostintransportation.config.GameSettings;

public class GameDateFormatter
{
    private static final LocalDateTime     startingDate = GameSettings.STARTING_DATE.atStartOfDay();
    private static final DateTimeFormatter formatter    = DateTimeFormatter.ofPattern("yyyy - MM - dd HH:mm");

    public static LocalDateTime tickNumberToDate(int tick) {
        return startingDate.plus(GameSettings.TICK_DURATION.multipliedBy(tick));
    }

    public static String tickNumberToDateInfo(int tick) {
        return tickNumberToDate(tick).format(formatter);
    }
}
