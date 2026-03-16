package com.lostintransportation.model.enums;

import com.lostintransportation.model.Facility;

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
