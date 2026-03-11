package com.lostintransportation.config;

/**
 * Configurable game settings such as starting resources, and gameplay limits.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class GameSettings
{
    public static final int STARTING_CAPITAL = 10_000;

    // unexecutable constructor on purpose
    private GameSettings() { throw new IllegalStateException(); }
}
