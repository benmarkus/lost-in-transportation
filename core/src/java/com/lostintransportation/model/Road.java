package com.lostintransportation.model;

import java.util.ArrayDeque;
import java.util.Queue;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Sellable;
import com.lostintransportation.model.interfaces.Structure;

/**
 * Represents a road structure in the game.
 * Roads connect tiles and can contain stations and vehicles.
 */
public class Road implements Structure, Purchasable, Sellable {
    private Station station;
    private record VehiclePair(Vehicle left, Vehicle right) {}
    private VehiclePair vehiclesOnRoad;
    private Queue<Vehicle> vehiclesWaitingToEnter;

    /**
     * Constructs an empty Road with no station.
     */
    public Road() {
        this.station = null;
        this.vehiclesOnRoad = new VehiclePair(null, null);
        this.vehiclesWaitingToEnter = new ArrayDeque<>();
    }

    /**
     * Gets the station on this road.
     * 
     * @return the Station, or null if there is no station
     */
    public Station getStation() {
        return station;
    }

    /**
     * Checks if this road has a station.
     * 
     * @return true if a station is present, false otherwise
     */
    public boolean hasStation() {
        return station != null;
    }

    /**
     * Adds a station to this road.
     * 
     * @param station the Station to add
     */
    public void addStation(Station station) {
        this.station = station;
    }

    /**
     * Removes the station from this road.
     */
    public void removeStation() {
        this.station = null;
    }

    @Override
    public int getPurchasePrice() {
        return GameSettings.ROAD_PURCHASE_PRICE;
    }

    @Override
    public int getSellPrice() {
        return GameSettings.ROAD_SELL_PRICE;
    }

    @Override
    public int getMaintenanceCost() {
        return GameSettings.ROAD_MAINTENANCE_COST;
    }
}
