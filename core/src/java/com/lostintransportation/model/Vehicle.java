package com.lostintransportation.model;

import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.interfaces.Upgradable;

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
public abstract class Vehicle implements TickingEntity, Upgradable, Purchasable {
    private UUID id;
    private int speed;
    private VehicleState state;
    private int level;
    private int maintenanceCost;
    private int purchaseCost;
    private Route route;
    private Route pendingRoute;
    private TraversalType traversalType;
    // Components for the vehicle, such as storage and traffic management
    private final StorageComponent storageComponent;

    /**
     * Constructs a Vehicle with the specified maintenance cost, purchase cost, and traversal type.
     *
     */
    public Vehicle(int maintenanceCost, int purchaseCost, TraversalType traversalType, Set<GoodsType> allowedTypes) {
        this.id = UUID.randomUUID();
        this.speed = 0;
        this.state = VehicleState.NEW;
        this.level = 1;
        this.maintenanceCost = maintenanceCost;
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
    * Gets the type of the vehicle as a string.
    *
    * @return the type of the vehicle
    */
    public abstract String getType();

    /**
     * Upgrades the vehicle and increases maintenance costs.
     */
    @Override
    public void upgrade() {
        this.level++;
        this.maintenanceCost = (int) Math.ceil(this.maintenanceCost * GameSettings.UPGRADE_MAINTENANCE_MULTIPLIER);
    }

    /**
     * Gets the current upgrade price of the vehicle.
     *
     * @return the upgrade price in currency units
     */
    public int getUpgradeCost() {
        return Math.max(1, (int) Math.ceil(this.purchaseCost * GameSettings.UPGRADE_COST_RATIO * this.level));
    }

    /**
     * Gets the unique identifier of the vehicle.
     *
     * @return the GUID of the vehicle
     */
    public UUID getId() {
        return id;
    }

    /**
     * Gets the speed of the vehicle.
     *
     * @return the speed value
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * Gets the current state of the vehicle.
     *
     * @return the VehicleState
     */
    public VehicleState getState() {
        return state;
    }

    /**
     * Gets the upgrade level of the vehicle.
     *
     * @return the current level
     */
    public int getLevel() {
        return level;
    }

    public void storeGoods(Goods goods) {
    storageComponent.store(goods);
    }

    public Goods takeGoods(GoodsType type) {
        return storageComponent.take(type);
    }

    public Set<GoodsType> getAllowedGoodsTypes() {
        return storageComponent.allowedTypes();
    }

    /**
     * Sets the speed of the vehicle.
     *
     * @param speed the new speed value
     */
    public void setSpeed(int speed) {
        this.speed = speed;
    }


    /**
     * Sets the state of the vehicle.
     *
     * @param state the new VehicleState
     */
    public void setState(VehicleState state) {
        this.state = state;
    }

    /**
    * Gets the maintenance cost of the vehicle.
    *
    * @return the maintenance cost per time period
    */
    @Override
    public int getMaintenanceCost() {
        return maintenanceCost;
    }

    /**
     * Gets the purchase price of the vehicle.
     *
     * @return the purchase price in currency units
     */
    @Override
    public int getPurchasePrice() {
        return purchaseCost;
    }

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
}
