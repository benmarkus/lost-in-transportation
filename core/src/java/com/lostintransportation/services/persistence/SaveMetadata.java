package com.lostintransportation.services.persistence;

import java.io.Serializable;
import java.nio.file.Path;

/**
 * Lightweight save-file header written as raw primitives at the start of every .lit file.
 * Fields are written with DataOutput/read with DataInput, so the class name and package
 * never affect save compatibility.
 */
public final class SaveMetadata implements Serializable {
    private static final long serialVersionUID = 1L;
    public final long   formatVersion;
    public final String playerName;
    public final String inGameDate;
    public final long   capital;
    public final int    assetCount;

    /**
     * Transient fields on purpose, these serve data transfer purposes
     * after being loaded from disks to communicate with View.
     * Should not be serialized.
     */
    public transient Path    path;
    public transient boolean compatible;

    public SaveMetadata(long formatVersion, String playerName, String inGameDate, long capital, int assetCount) {
        this.formatVersion = formatVersion;
        this.playerName    = playerName;
        this.inGameDate    = inGameDate;
        this.capital       = capital;
        this.assetCount    = assetCount;
    }
}
