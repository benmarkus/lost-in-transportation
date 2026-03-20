package com.lostintransportation.model;

import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Selectable;

import java.util.UUID;

/**
 * Represents a station in the game.
 * Stations are placed on roads and handle vehicle arrivals and departures.
 */
public class Station implements Purchasable, Selectable {
    private UUID id;
    private int maintenanceCost;
    private Vehicle currentVehicle;

    /**
     * Constructs a new Station with a default maintenance cost of 100.
     */
    public Station() {
        this.id = UUID.randomUUID();
        this.maintenanceCost = 100; // Default maintenance cost, we can change this later
        this.currentVehicle = null;
    }

    /**
     * Gets the unique identifier of the station.
     * 
     * @return the GUID of the station
     */
    public UUID getId() {
        return id;
    }

    /**
     * Gets the maintenance cost of the station.
     * 
     * @return the maintenance cost
     */
    public int getMaintenanceCost() {
        return maintenanceCost;
    }

    /**
     * Gets the vehicle currently at the station.
     * 
     * @return the current Vehicle, or null if no vehicle is present
     */
    public Vehicle getCurrentVehicle() {
        return currentVehicle;
    }

    /**
     * Handles a vehicle arriving at the station.
     * 
     * @param vehicle the Vehicle arriving
     */
    public void handleIncomingVehicle(Vehicle vehicle) {
        this.currentVehicle = vehicle;
    }

    /**
     * Handles a vehicle departing from the station.
     */
    public void handleOutgoingVehicle() {
        this.currentVehicle = null;
    }

    @Override
    public int getPurchasePrice() {
        // TODO: Implement purchase price logic
        return 0;
    }
}
