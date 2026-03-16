package com.lostintransportation.model;

import java.util.function.UnaryOperator;

public class City extends EconomySite{
    private int STARTING_POP_MIN;
    private int STARTING_POP_MAX;
    private int population;

    public City(String name){
        super(name);
        // TODO: set up the population initialization
    }

    public void changePopulation(UnaryOperator func, int amount){
        // TODO: implement population change logic
    }
}
