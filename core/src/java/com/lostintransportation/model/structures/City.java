package com.lostintransportation.model.structures;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.SiteNames;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.components.CityNeedsComponent;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;
import com.lostintransportation.model.types.MoneyAmount;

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

    public int getPopulation() { return population; }

    public City(String name){
        super(name);
        population = ThreadLocalRandom.current().nextInt(GameSettings.CITY_STARTING_POP_MIN, GameSettings.CITY_STARTING_POP_MAX + 1);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.PERSONNEL),
            Set.of(GoodsType.BREAD, GoodsType.MEAT, GoodsType.METAL, GoodsType.PETROL)
        );
        this.needsComponent = new CityNeedsComponent();
    }

    public static String randomName() {
        return namePool.get(ThreadLocalRandom.current().nextInt(namePool.size()));
    }

    @Override
    public void updateProductionState() {
        super.updateProductionState();
        needsComponent.calculateNeedValues();
    }

    @Override
    public void consumeGoods() {
        economyComponent.cityConsume();
        float satisfaction = economyComponent.getConsumptionSatisfaction();
        int populationChange = (int)(0.01 * population * Math.max(1, satisfaction / 100.0));
        population += populationChange;
    }

    @Override
    public void produceGoods() {
        int personnelOutput = (int)(population * 0.4);
        economyComponent.addToOutputStorage(new Goods(GoodsType.PERSONNEL, personnelOutput));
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
    public boolean reachedSpreadThreshold() {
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

    @Override
    public MoneyAmount calculateDeliveryReward(Goods goods){
        float totalValue = goods.getBaseValue();
        float multiplier = 1f;

        double currentNeed = needsComponent.getCurrentNeed(goods.getType());
        double baseNeed = needsComponent.getBaseNeed(goods.getType());
        double denominator = 100.0 - baseNeed;
        
        if(denominator > 0) {
            multiplier += (float) ((currentNeed - baseNeed) / denominator);
        }

        needsComponent.onDelivery(goods.getType(), goods.getAmount());
        return MoneyAmount.of((long) (totalValue * multiplier));
    }
}
