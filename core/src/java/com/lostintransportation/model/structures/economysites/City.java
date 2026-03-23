package com.lostintransportation.model.structures.economysites;

import java.util.Random;
import java.util.Set;
import java.util.function.BinaryOperator;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;

/**
 * Represents a city in the game.
 * Cities are generated during map generation and cannot be moved or destroyed by the player.
 * The City has a population
 */
public class City extends EconomySite 
{
    private int population;
    /**
     * Constructs a new City with the given name and a randomly calculated starting population.
     *
     * @param name the display name of the city
     */
    public City(String name){
        super(name);
        population = new Random().nextInt(GameSettings.CITY_STARTING_POP_MIN, GameSettings.CITY_STARTING_POP_MAX + 1);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.PERSONNEL),
            Set.of(GoodsType.BREAD, GoodsType.MEAT, GoodsType.METAL, GoodsType.PETROL)
        );
    }

    /**
     * Applies a function to change the City's population
     *
     * @param func   a function mapping the current population to a new value
     * @param amount a value used for changing the City's population
     */
    public void changePopulation(BinaryOperator<Integer> func, int amount){
        // TODO: implement population change logic
    }

    public int getPopulation() {
        return population;
    }
}
