package com.lostintransportation.model;

import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.interfaces.Upgradable;
import com.lostintransportation.model.types.MoneyAmount;

import java.util.UUID;

import com.lostintransportation.model.enums.VehicleState;

/**
 * Represents a vehicle in the game.
 * Vehicles are entities that can move, carry cargo, and be upgraded.
 * This is an abstract class that serves as the base for all vehicle types.
 */
public abstract class Vehicle implements TickingEntity, Upgradable, Purchasable, Maintainable, Describable
{
    protected UUID id;
    protected int speed;
    protected VehicleState state;
    protected int level;

    protected final MoneyAmount baseMaintenanceCost;
    protected MoneyAmount currentMaintenanceCost;
    protected MoneyAmount purchaseCost;
    // Components for the vehicle, such as storage and traffic management

    /**
     * Constructs a Vehicle with the specified maintenance cost and purchase cost.
     *
     */
    public Vehicle(MoneyAmount maintenanceCost, MoneyAmount purchaseCost) {
        this.id = UUID.randomUUID();
        this.speed = 0;
        this.state = VehicleState.NEW;
        this.level = 1;
        this.baseMaintenanceCost = maintenanceCost;
        this.currentMaintenanceCost = maintenanceCost;
        this.purchaseCost = purchaseCost;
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
    }


    public UUID getId()                         { return id; }
    public int getSpeed()                       { return speed; }
    public VehicleState getState()              { return state; }
    public int getLevel()                       { return level; }
    public MoneyAmount getBaseMaintenanceCost() { return baseMaintenanceCost; }

    public abstract MoneyAmount getUpgradeCost();
    public abstract String getType();

    @Override
    public String describe() {
        return getType() + "-" + id + ":\n speed: " + speed + "\n maintenance cost: " + currentMaintenanceCost + "\n level: " + level + "\n state: " + state;
    }

    @Override
    public MoneyAmount getMaintenanceCost()     { return currentMaintenanceCost; }

    @Override
    public abstract MoneyAmount getPurchasePrice();
}
