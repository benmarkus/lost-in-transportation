package com.lostintransportation.model.structures;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BinaryOperator;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.SiteNames;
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

    private CityNeedsComponent needsComponent;
    private int population;
    private int cargoTrafficStreak;
    private int passengerTrafficStreak;
    private int lastPersonnelOutput;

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
        cargoTrafficStreak = 0;
        passengerTrafficStreak = 0;
        lastPersonnelOutput = 0;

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
        boolean hadCargoTraffic = totalInputAmount() > 0;

        super.tick();

        int currentPersonnelOutput = currentPersonnelOutputAmount();
        boolean hadPassengerTraffic = currentPersonnelOutput > lastPersonnelOutput;

        updateTrafficStreaks(hadCargoTraffic, hadPassengerTraffic);
        tryPopulationGrowth(hadCargoTraffic, hadPassengerTraffic);

        lastPersonnelOutput = currentPersonnelOutput;

        needsComponent.calculateNeedValues();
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

    private void updateTrafficStreaks(boolean hadCargoTraffic, boolean hadPassengerTraffic) {
        cargoTrafficStreak = hadCargoTraffic ? cargoTrafficStreak + 1 : 0;
        passengerTrafficStreak = hadPassengerTraffic ? passengerTrafficStreak + 1 : 0;
    }

    private void tryPopulationGrowth(boolean hadCargoTraffic, boolean hadPassengerTraffic) {
        if (isAtMaxPopulation()) {
            return;
        }

        double growthChance = GameSettings.CITY_BASE_POP_GROWTH_CHANCE;
        if (hadCargoTraffic) {
            growthChance += GameSettings.CITY_CARGO_TRAFFIC_GROWTH_BONUS;
        }
        if (hadPassengerTraffic) {
            growthChance += GameSettings.CITY_PASSENGER_TRAFFIC_GROWTH_BONUS;
        }
        if (cargoTrafficStreak >= GameSettings.CITY_REGULAR_TRAFFIC_STREAK_TICKS) {
            growthChance += GameSettings.CITY_REGULAR_CARGO_GROWTH_BONUS;
        }
        if (passengerTrafficStreak >= GameSettings.CITY_REGULAR_TRAFFIC_STREAK_TICKS) {
            growthChance += GameSettings.CITY_REGULAR_PASSENGER_GROWTH_BONUS;
        }

        if (ThreadLocalRandom.current().nextDouble() < Math.min(growthChance, 1.0)) {
            changePopulation(Integer::sum, GameSettings.CITY_POPULATION_GROWTH_STEP);
        }
    }

    private int totalInputAmount() {
        return getInputView().values().stream().mapToInt(goods -> goods.getAmount()).sum();
    }

    private int currentPersonnelOutputAmount() {
        return getOutputView().get(GoodsType.PERSONNEL).getAmount();
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
