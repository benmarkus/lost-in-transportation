package com.lostintransportation.model;

import java.util.List;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.interfaces.Upgradable;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.types.Speed;

import java.util.Set;
import java.util.UUID;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.components.StorageComponent;
import com.lostintransportation.model.enums.TraversalType;
import com.lostintransportation.model.enums.VehicleState;
import com.lostintransportation.model.enums.GoodsType;


/**
 * Represents a vehicle in the game.
 * Vehicles are entities that can move, carry cargo, and be upgraded.
 * This is an abstract class that serves as the base for all vehicle types.
 */
public abstract class Vehicle implements TickingEntity, Upgradable, Purchasable, Maintainable, Describable
{
    protected UUID id;
    protected Speed speed;
    protected VehicleState state;
    protected int level;

    protected final MoneyAmount baseMaintenanceCost;
    protected MoneyAmount currentMaintenanceCost;
    protected MoneyAmount purchaseCost;
    private Route route;
    private Route pendingRoute;
    private TraversalType traversalType;
    // Components for the vehicle, such as storage and traffic management
    private final StorageComponent storageComponent;

    /**
     * Constructs a Vehicle with the specified maintenance cost, purchase cost, and traversal type.
     *
     */
    public Vehicle(MoneyAmount maintenanceCost, MoneyAmount purchaseCost, TraversalType traversalType, Set<GoodsType> allowedTypes, Speed baseSpeed) {
        this.id = UUID.randomUUID();
        this.speed = baseSpeed;
        this.state = VehicleState.NEW;
        this.level = 1;
        this.baseMaintenanceCost = maintenanceCost;
        this.currentMaintenanceCost = maintenanceCost;
        this.purchaseCost = purchaseCost;

        this.storageComponent = new StorageComponent(allowedTypes);

        this.route = null;
        this.pendingRoute = null;
        this.traversalType = traversalType;
    }

    /**
     * Updates the vehicle state for a single time step.
     * Implements any time-based behavior such as moving or consuming resources.
     */
    public void tick() {
        // Implement tick behavior for the vehicle, such as moving or consuming resources
    }

    /**
     * Upgrades the vehicle and increases maintenance costs.
     */
    @Override
    public void upgrade() {
        this.level++;
        this.speed = this.speed.add(GameSettings.UPGRADE_SPEED_INCREMENT);
    }


    public UUID getId()                         { return id; }
    public Speed getSpeed()                     { return speed; }
    public VehicleState getState()              { return state; }
    public int getLevel()                       { return level; }
    public MoneyAmount getBaseMaintenanceCost() { return baseMaintenanceCost; }

    public abstract MoneyAmount getUpgradeCost();
    public abstract String getType();

    @Override
    public List<Attribute> describe() {
        return List.of(
            new Attribute("Type", getType() + "-" + id.toString().substring(0, 4)),
            new Attribute("Level", String.valueOf(level)),
            new Attribute("Speed", speed.toString()),
            new Attribute("Monthly cost", currentMaintenanceCost.toString()),
            new Attribute("Tick cost", currentMaintenanceCost.divide(GameSettings.TICKS_PER_MONTH).toString()),
            new Attribute("Upgrade cost", getUpgradeCost().toString()),
            new Attribute("State", state.toString())
        );
    }

    @Override
    public MoneyAmount getMaintenanceCost()     { return currentMaintenanceCost; }

    @Override
    public abstract MoneyAmount getPurchasePrice();

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    /**
     * Assigns a new route. If the vehicle already has an active route,
     * the new one is staged and can be activated when the current loop ends.
     */
    public void assignRoute(Route newRoute) {
        if (newRoute == null || newRoute.size() == 0) {
            return;
        }

        if (hasRoute()) {
            this.pendingRoute = newRoute;
            return;
        }
        this.route = newRoute;
    }

    public Route getPendingRoute() {
        return pendingRoute;
    }

    public boolean hasPendingRoute() {
        return pendingRoute != null && pendingRoute.size() > 0;
    }

    /**
     * Applies the staged route, intended to be called by movement logic
     * when the current loop returns to its origin station.
     */
    public void activatePendingRoute() {
        if (!hasPendingRoute()) {
            return;
        }
        this.route = this.pendingRoute;
        this.pendingRoute = null;
    }

    public boolean hasRoute() {
        return route != null && route.size() > 0;
    }

    /**
     * Returns the type of infrastructure this vehicle can travel on.
     *
     * @return the traversal type
     */
    public TraversalType getTraversalType() {
        return traversalType;
    }

    /**
     * Returns whether this vehicle can traverse the given tile.
     *
     * @param tile the tile to check
     * @return true if the vehicle can travel over this tile
     */
    public boolean canTraverse(Tile tile) {
        return switch (traversalType) {
            case ROAD -> tile.hasRoad();
        };
    }

    public Set<GoodsType> getAllowedGoodsTypes() {
        return storageComponent.allowedTypes();
    }

    public Goods takeGoods(GoodsType type) {
        return storageComponent.take(type);
    }

    public void storeGoods(Goods goods) {
        storageComponent.store(goods);
    }
}
