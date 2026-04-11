package com.lostintransportation.model.enums;

/**
 * Enumeration representing the different types of structures in the game world.
 */
public enum StructureType {
    BARREN,
    FOREST,
    ROAD,
    CITY,
    MINE,
    FACTORY,
    FARM,
    BAKERY,
    BUTCHERY;

    public static StructureType fromInt(int value){
        return switch (value) {
            case 2 -> CITY;
            case 3 -> MINE;
            case 4 -> FACTORY;
            case 5 -> FARM;
            case 6 -> BAKERY;
            case 7 -> BUTCHERY;
            case 8 -> ROAD;
            case 9, 10, 11, 12 -> FOREST;
            default -> BARREN;
        };
    }
}
