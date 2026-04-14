package com.lostintransportation.model.structures;

import java.util.ArrayDeque;
import java.io.Serializable;
import java.util.Queue;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.Maintainable;
import java.util.List;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Represents a road structure in the game.
 * Roads connect tiles and can contain stations and vehicles.
 */
public final class Road implements Structure, Purchasable, Maintainable, Describable
{
    private Station station;
    private record VehiclePair(Vehicle left, Vehicle right) implements Serializable {}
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

    public Vehicle getLeftVehicle() {
        return vehiclesOnRoad.left;
    }

    public Vehicle getRightVehicle() {
        return vehiclesOnRoad.right;
    }

    public int getVehiclesWaitingCount() {
        return vehiclesWaitingToEnter.size();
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
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }

    public static MoneyAmount price() {
        return GameSettings.ROAD_PURCHASE_PRICE;
    }

    @Override
    public MoneyAmount getPurchasePrice() {
        return price();
    }

    @Override
    public List<Attribute> describe() {
        return List.of(
            new Attribute("Maintenance cost", getMaintenanceCost().toString())
        );
    }

    public static MoneyAmount maintenanceCost() {
        return GameSettings.ROAD_MAINTENANCE_COST;
    }

    @Override
    public MoneyAmount getMaintenanceCost() {
        return maintenanceCost();
    }
}
