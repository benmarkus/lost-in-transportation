package com.lostintransportation.config;

import java.util.Random;

import com.lostintransportation.model.enums.StructureType;

public class SiteNames {

    private static final Random RANDOM = new Random();

    private static final String[] CITY_NAMES = { 
        "Budapest", "Debrecen", "Miskolc", "Pecs", "Gyor", "Nyiregyhaza", 
        "Kecskemet", "Szekesfehervar", "Szombathely", "Erd", "Tatabanya", 
        "Kaposvar", "Sopron", "Eger", "Nagykanizsa", "Veszprem", 
        "Zalaegerszeg", "Szolnok", "Salgotarjan", "Dunaujvaros", "Esztergom", 
        "Hodmezovasarhely", "Szekszard", "Papa", "Mosonmagyarovar", "Ajka", 
        "Cegled", "Ozd", "Hatvan", "Jaszbereny", "Varpalota", "Almasfuzito"
    };
    private static final String[] MINE_NAMES = { 
        "Tata",
        "Aggtelek", 
        "Fuzitoi Tabla", 
        "Eszak-dunantul Bauxit Muvek",
    };
    private static final String[] FACTORY_NAMES = { 
        "77 Electronics", 
        "Goontherm", 
        "MasterDecent", 
        "Smasug SDK",
        "Varpalota Nitro",
        "Bivajdi",
    };
    private static final String[] FARM_NAMES = { 
        "Hazasodna a Gazda Farm",
        "Berki puszta",
    };
    private static final String[] BAKERY_NAMES = { 
        "Champion Bakery Siofok", 
        "Europa Bakery", 
        "Soos Bakery", 
        "Gerbaud", 
        "Aluljaros",
    };
    private static final String[] BUTCHERY = { 
        "MasterDecent", 
        "RIP Saga Sarvar", 
        "Totally Ethically Sourced Meat", 
        "Imi bacsi",
    };

    public static String random(StructureType type) {
        String[] pool = switch (type) {
            case CITY     -> CITY_NAMES;
            case MINE     -> MINE_NAMES;
            case FACTORY  -> FACTORY_NAMES;
            case FARM     -> FARM_NAMES;
            case BAKERY   -> BAKERY_NAMES;
            case BUTCHERY -> BUTCHERY;
            default       -> throw new IllegalArgumentException("No name pool for: " + type);
        };
        return pool[RANDOM.nextInt(pool.length)];
    }
}
