package com.lostintransportation.model;

import java.util.Random;
import java.util.function.UnaryOperator;
import com.lostintransportation.config.GameSettings;

public class City extends EconomySite{
    private int population;

    public City(String name){
        super(name);
        population = new Random().nextInt(GameSettings.CITY_STARTING_POP_MIN, GameSettings.CITY_STARTING_POP_MAX + 1);
    }

    public void changePopulation(UnaryOperator<Integer> func, int amount){
        // TODO: implement population change logic
    }
}
