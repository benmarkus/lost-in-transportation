package com.lostintransportation.model.enums;

/**
 * Enumeration representing the different types of structures in the game world.
 */
public enum StructureType {
    BARREN,
    CITY,
    FACILITY;

    public static StructureType fromInt(int value){
        return switch (value) {
            case 2  -> CITY;
            case 3  -> FACILITY;
            default -> BARREN;
        };
    }
}
