package com.lostintransportation.model.structures;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BinaryOperator;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.SiteNames;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.components.CityNeedsComponent;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

/**
 * Represents a city in the game.
 * Cities are generated during map generation and cannot be moved or destroyed by the player.
 * The City has a population
 */
public final class City extends EconomySite implements Spreadable
{
    private static List<String> namePool = SiteNames.CITY_NAMES;

    private final CityNeedsComponent needsComponent;
    private final Map<Tile, Road> cityRoads = new HashMap<>();

    private int population;
    private int tickCounter;

    /**
     * Constructs a new City with the given name and a randomly calculated starting population.
     *
     * @param name the display name of the city
     */
    public City(String name){
        super(name);
        population = ThreadLocalRandom.current().nextInt(GameSettings.CITY_STARTING_POP_MIN, GameSettings.CITY_STARTING_POP_MAX + 1);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.PERSONNEL),
            Set.of(GoodsType.BREAD, GoodsType.MEAT, GoodsType.METAL, GoodsType.PETROL)
        );
        tickCounter = 0;

        this.needsComponent = new CityNeedsComponent();
    }

    public static String randomName() {
        return namePool.get(ThreadLocalRandom.current().nextInt(namePool.size()));
    }

    /**
     * Applies a function to change the City's population
     *
     * @param func   a function mapping the current population to a new value
     * @param amount a value used for changing the City's population
     */
    public void changePopulation(BinaryOperator<Integer> func, int amount){
        int nextPopulation = func.apply(population, amount);
        nextPopulation = Math.max(0, nextPopulation);
        nextPopulation = Math.min(nextPopulation, GameSettings.CITY_MAX_POPULATION);
        population = nextPopulation;
    }

    @Override
    public void tick() {
        tickCounter++;
        super.tick();
        needsComponent.calculateNeedValues();

        if(tickCounter % 8 == 0){
            float satisfaction = economyComponent.getConsumptionSatisfaction();
            int populationChange = (int)(0.01 * population * Math.max(1, satisfaction / 100.0));
            population += populationChange;
            int personnelOutput = (int)(population * 0.4);
            economyComponent.addToOutputStorage(new Goods(GoodsType.PERSONNEL, personnelOutput));
        }
    }

    public int getPopulation() {
        return population;
    }

    /**
     * Indicates whether city population is at the configured maximum.
     *
     * @return true when city can attempt territorial growth
     */
    public boolean isAtMaxPopulation() {
        return population >= GameSettings.CITY_MAX_POPULATION;
    }

    public Road getRoadForTile(Tile tile){
        if(!cityRoads.containsKey(tile)){
            cityRoads.put(tile, new Road());
        }
        return cityRoads.get(tile);
    }

    @Override
    public boolean spread() {
        return isAtMaxPopulation();
    }

    @Override
    public double spreadChance() {
        return GameSettings.CITY_SPREAD_CHANCE_AT_MAX_POPULATION;
    }

    @Override
    public Structure spreadResult() {
        economyComponent.expand(GameSettings.CITY_COMPONENT_GROWTH_FACTOR);
        return this;
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
