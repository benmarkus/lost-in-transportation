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
        "Cegled", "Ozd", "Hatvan", "Jaszbereny", "Varpalota", "Almasfuzito",
        "Bekescsaba", "Siofok", "Keszthely", "Godollo", "Baja", "Vac",
        "Szarvas", "Balassagyarmat", "Komarom", "Paks", "Dabas", "Karcag",
        "Gyongyos", "Csongrad", "Makó", "Szigetszentmiklos", "Gyula", "Kazincbarcika",
        "Hajduszoboszlo", "Tatahaz", "Szentendre", "Bonyhad", "Kiskunfelegyhaza", "Kiskoros",
        "Tapolca", "Monor", "Dunakeszi", "Szarhalom", "Mor", "Sarbogard"
    };
    private static final String[] MINE_NAMES = { 
        "Tata",
        "Aggtelek", 
        "Fuzitoi Tabla", 
        "Eszak-dunantul Bauxit Muvek",
        "Mecseki Tarnasor",
        "Bukk Foldalatti",
        "Tarjani Banyatelep",
        "Gerecse Kofejto",
        "Bakony Erezo",
        "Pilis Melymu",
        "Matra Akna",
        "Soproni Kavicsmu",
    };
    private static final String[] FACTORY_NAMES = { 
        "77 Electronics", 
        "Goontherm", 
        "MasterDecent", 
        "Smasug SDK",
        "Varpalota Nitro",
        "Bivajdi",
        "Duna Steel Works",
        "Pannon Motors",
        "Alfold Assembly",
        "Raba Dynamics",
        "Tisza Textil",
        "Vasas Gepgyar",
        "Alma Circuit",
        "Kelet Precision",
        "Woco Ipartechnika",
    };
    private static final String[] FARM_NAMES = { 
        "Hazasodna a Gazda Farm",
        "Berki puszta",
        "Aranykalasz Major",
        "Tisza-parti Gazdasag",
        "Napraforgo Udvar",
        "Szelmalom Tanyakert",
        "Homokhati Major",
        "Csipkebogyo Tanya",
        "Zoldhalom Birtok",
        "Kekto Gazdasag",
    };
    private static final String[] BAKERY_NAMES = { 
        "Champion Bakery Siofok", 
        "Europa Bakery", 
        "Soos Bakery", 
        "Gerbaud", 
        "Aluljaros",
        "Kovasz Muhely",
        "Peksarok",
        "Hajnal Cipok",
        "Arany Hej",
        "Liszt es Lang",
        "Magvas Konyha",
        "Kifli Muvek",
        "Rozs Udvar",
    };
    private static final String[] BUTCHERY = { 
        "MasterDecent", 
        "RIP Saga Sarvar", 
        "Totally Ethically Sourced Meat", 
        "Imi bacsi",
        "Hentesudvar",
        "Piros Koteny",
        "Friss Hus Pont",
        "Bicskasarok",
        "Sonka Haz",
        "Marha Mester",
        "Fustos Kamra",
        "Kolbasz Muhely",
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
