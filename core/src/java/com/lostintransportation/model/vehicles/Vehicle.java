package com.lostintransportation.model.vehicles;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.components.StorageComponent;
import com.lostintransportation.model.components.TrafficComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Upgradable;
import com.lostintransportation.model.types.Level;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.types.Speed;
import com.lostintransportation.model.vehicles.statemachine.IdleVehicleState;
import com.lostintransportation.model.vehicles.statemachine.VehicleState;

/**
 * Represents a vehicle in the game.
 * Vehicles are entities that can move, carry cargo, and be upgraded.
 * This is an abstract class that serves as the base for all vehicle types.
 */
public abstract class Vehicle implements Upgradable, Purchasable, Maintainable, Describable
{
    protected UUID id;
    private final StorageComponent storageComponent;
    private final TrafficComponent trafficComponent;
    private VehicleState state;
    protected Level level;

    protected final MoneyAmount baseMaintenanceCost;
    protected       MoneyAmount currentMaintenanceCost;
    protected       MoneyAmount purchaseCost;

    /**
     * Constructs a Vehicle with the specified maintenance cost, purchase cost, and traversal type.
     */
    protected Vehicle(MoneyAmount maintenanceCost, MoneyAmount purchaseCost, Set<GoodsType> allowedTypes, Speed baseSpeed, int initialStorageCapacity) {
        this.id = UUID.randomUUID();
        this.level = Level.of(1);
        this.baseMaintenanceCost = maintenanceCost;
        this.currentMaintenanceCost = maintenanceCost;
        this.purchaseCost = purchaseCost;
        this.storageComponent = new StorageComponent(allowedTypes, initialStorageCapacity);
        this.trafficComponent = new TrafficComponent(baseSpeed);
        this.state = new IdleVehicleState();
    }


    @Override public MoneyAmount getMaintenanceCost() { return currentMaintenanceCost; }

    /**
     * Upgrades the vehicle and increases its speed.
     */
    @Override
    public void upgrade() {
        this.level.increase();
        trafficComponent.setSpeed(trafficComponent.getSpeed().add(GameSettings.UPGRADE_SPEED_INCREMENT));
    }

    @Override
    public List<Attribute> describe() {
        return List.<Attribute>of(
            new Attribute("Type", getType() + "-" + id.toString().substring(0, 4)),
            new Attribute("Level", String.valueOf(level.getCurrent())),
            new Attribute("Speed", getSpeed().toString()),
            new Attribute("Monthly cost", currentMaintenanceCost.toString()),
            new Attribute("Tick cost", currentMaintenanceCost.divide(GameSettings.TICKS_PER_MONTH).toString()),
            new Attribute("Upgrade cost", getUpgradeCost().toString()),
            new Attribute("State", getState().name()),
            new Attribute("Max cargo", String.valueOf(getStorageCapacity()))
        );
    }


    @Override
    public abstract MoneyAmount getPurchasePrice();
    public abstract MoneyAmount getUpgradeCost();
    public abstract String      getType();

    public UUID         getId()                     { return id; }

    public VehicleState getState()                  { return state; }
    public void         setState(VehicleState next) { this.state = next; }

    public Speed        getSpeed()                  { return trafficComponent.getSpeed(); }
    public Level        getLevel()                  { return level; }

    public Set<GoodsType> getAllowedGoodsTypes()                { return storageComponent.allowedTypes(); }
    public Goods          takeGoods(GoodsType type)             { return storageComponent.take(type); }
    public Goods          takeGoods(GoodsType type, int amount) {return storageComponent.take(type, amount); }
    public void           storeGoods(Goods goods)               { storageComponent.store(goods); }
    public void           discardCargo()                        { storageComponent.takeAll(); }
    public int            remaining(GoodsType type)             { return storageComponent.remaining(type); }
    public int            getStorageCapacity()                  { return storageComponent.getCapacity(); }

    protected void setStorageCapacity(int capacity) { storageComponent.setCapacity(capacity); }
    protected void setMaintenanceCost(MoneyAmount cost) { this.currentMaintenanceCost = cost; }

    public boolean      canTraverse(Tile tile)      { return trafficComponent.canTraverse(tile); }
    public boolean      hasRoute()                  { return trafficComponent.hasRoute(); }
    public Route        getRoute()                  { return trafficComponent.getRoute(); }
    public void         assignRoute(Route newRoute) { trafficComponent.assignRoute(newRoute); }
    public boolean      hasPendingRoute()           { return trafficComponent.hasPendingRoute(); }
    public Route        getPendingRoute()           { return trafficComponent.getPendingRoute(); }
    public void         activatePendingRoute()      { trafficComponent.activatePendingRoute(); }
    public Tile         getCurrentTile()            { return trafficComponent.getCurrentTile(); }
    public void         setCurrentPath(List<Tile> path) { trafficComponent.setCurrentPath(path); }
    public void         setCurrentTile(Tile tile)   { trafficComponent.setCurrentTile(tile); }
    public List<Tile>   getCurrentPath()          { return trafficComponent.getCurrentPath(); }
    public int          getPathIndex()              { return trafficComponent.getPathIndex(); }
    public int          getRouteIndex()             { return trafficComponent.getRouteIndex(); }
    public void         setRouteIndex(int index)    { trafficComponent.setRouteIndex(index); }
    public void         setPathIndex(int index)     { trafficComponent.setPathIndex(index); }
}