package com.lostintransportation.model.enums;

/**
 * Enumeration representing the different types of surface terrain in the game world.
 * Each surface type has different properties that affect movement and gameplay mechanics.
 */
public enum SurfaceType {
    FIELD,
    WATER,
    MOUNTAIN;

    public static SurfaceType fromInt(int value) {
        return switch (value) {
            case -1 -> WATER;
            case 2  -> MOUNTAIN;
            default -> FIELD;
        };
    }
}
