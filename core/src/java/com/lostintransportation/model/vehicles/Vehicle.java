package com.lostintransportation.model.vehicles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.components.StorageComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.enums.TraversalType;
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
    protected Speed speed;
    protected Level level;
    private final StorageComponent storageComponent;
    private VehicleState state;

    protected final MoneyAmount baseMaintenanceCost;
    protected MoneyAmount currentMaintenanceCost;
    protected MoneyAmount purchaseCost;

    private Route route;
    private Route pendingRoute;
    private TraversalType traversalType;
    private Tile currentTile;
    private List<Tile> currentPath = new ArrayList<>();
    private int pathIndex;
    private int routeIndex;

    /**
     * Constructs a Vehicle with the specified maintenance cost, purchase cost, and traversal type.
     */
    protected Vehicle(MoneyAmount maintenanceCost, MoneyAmount purchaseCost, TraversalType traversalType, Set<GoodsType> allowedTypes, Speed baseSpeed) {
        this.id = UUID.randomUUID();
        this.speed = baseSpeed;
        this.level = Level.of(1);
        this.baseMaintenanceCost = maintenanceCost;
        this.currentMaintenanceCost = maintenanceCost;
        this.purchaseCost = purchaseCost;
        this.storageComponent = new StorageComponent(allowedTypes);
        this.route = null;
        this.pendingRoute = null;
        this.traversalType = traversalType;
        this.state = new IdleVehicleState();
    }

    /**
     * Upgrades the vehicle and increases its speed.
     */
    @Override
    public void upgrade() {
        this.level.increase();
        this.speed = this.speed.add(GameSettings.UPGRADE_SPEED_INCREMENT);
    }

    public UUID getId()                         { return id; }
    public Speed getSpeed()                     { return speed; }
    public Level getLevel()                      { return level; }
    public MoneyAmount getBaseMaintenanceCost() { return baseMaintenanceCost; }

    public VehicleState getState() { return state; }

    public abstract MoneyAmount getUpgradeCost();
    public abstract String getType();

    @Override
    public List<Attribute> describe() {
        return List.of(
            new Attribute("Type", getType() + "-" + id.toString().substring(0, 4)),
            new Attribute("Level", String.valueOf(level.getCurrent())),
            new Attribute("Speed", speed.toString()),
            new Attribute("Monthly cost", currentMaintenanceCost.toString()),
            new Attribute("Tick cost", currentMaintenanceCost.divide(GameSettings.TICKS_PER_MONTH).toString()),
            new Attribute("Upgrade cost", getUpgradeCost().toString()),
            new Attribute("State", getState().name())
        );
    }

    @Override
    public MoneyAmount getMaintenanceCost() { return currentMaintenanceCost; }

    @Override
    public abstract MoneyAmount getPurchasePrice();


    public Route getRoute()        { return route; }
    public void setRoute(Route r)  { this.route = r; }

    public void assignRoute(Route newRoute) {
        if (newRoute == null || newRoute.size() == 0) return;
        if (hasRoute()) { this.pendingRoute = newRoute; return; }
        this.route = newRoute;
    }

    public Route getPendingRoute()   { return pendingRoute; }
    public boolean hasPendingRoute() { return pendingRoute != null && pendingRoute.size() > 0; }

    public void activatePendingRoute() {
        if (!hasPendingRoute()) return;
        this.route = this.pendingRoute;
        this.pendingRoute = null;
    }

    public boolean hasRoute() { return route != null && route.size() > 0; }

    public TraversalType getTraversalType() { return traversalType; }

    public boolean canTraverse(Tile tile) {
        return switch (traversalType) {
            case ROAD -> tile.hasRoad();
        };
    }

    public void setState(VehicleState next) { this.state = next; }

    public Tile getCurrentTile()                   { return currentTile; }
    public void setCurrentTile(Tile tile)          { this.currentTile = tile; }

    public List<Tile> getCurrentPath()             { return Collections.unmodifiableList(currentPath); }
    public void setCurrentPath(List<Tile> path)    { this.currentPath = new ArrayList<>(path); }

    public int getPathIndex()                      { return pathIndex; }
    public void setPathIndex(int index)            { this.pathIndex = index; }

    public int getRouteIndex()                     { return routeIndex; }
    public void setRouteIndex(int index)           { this.routeIndex = index; }

    public Set<GoodsType> getAllowedGoodsTypes()   { return storageComponent.allowedTypes(); }
    public Goods takeGoods(GoodsType type)         { return storageComponent.take(type); }
    public void storeGoods(Goods goods)            { storageComponent.store(goods); }
    public void discardCargo()                     { storageComponent.takeAll(); }
}
