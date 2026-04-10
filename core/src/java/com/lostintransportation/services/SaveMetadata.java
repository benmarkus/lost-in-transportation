package com.lostintransportation.services;

import java.nio.file.Path;

/**
 * Lightweight summary of a save file, extracted without holding the full GameState in memory.
 */
public final class SaveMetadata {
    public final Path   path;
    public final String playerName;
    public final String inGameDate;
    public final int    capital;
    public final int    assetCount;

    public SaveMetadata(Path path, String playerName, String inGameDate, int capital, int assetCount) {
        this.path       = path;
        this.playerName = playerName;
        this.inGameDate = inGameDate;
        this.capital    = capital;
        this.assetCount = assetCount;
    }
}
