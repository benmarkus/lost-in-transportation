package com.lostintransportation.model.structures;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.structures.economysites.EconomySite;

import java.util.UUID;

/**
 * Represents a station in the game.
 * Stations are placed on roads and handle vehicle arrivals and departures.
 */
public class Station implements Purchasable {
    private UUID id;
    private Vehicle currentVehicle;
    private EconomySite economySite;

    /**
     * Constructs a new Station with a default maintenance cost of 100.
     */
    public Station() {
        this.id = UUID.randomUUID();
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
        return GameSettings.STATION_MAINTENANCE_COST;
    }

    public void setEconomySite(EconomySite economySite){
        this.economySite = economySite;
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

    public void serveVehicle(){
        if(currentVehicle == null || economySite == null) return;

        // UNLOADING VEHICLE
        for(GoodsType type : currentVehicle.getStorageComponent().allowedTypes()){
            if(economySite.getInputAllowed().contains(type)){
                Goods goods = currentVehicle.getStorageComponent().take(type);
                economySite.getEconomyComponent().addToInputStorage(goods);
            }
        }

        // LOADING VEHICLE
        for(GoodsType type : currentVehicle.getStorageComponent().allowedTypes()){
            if(economySite.getOutputAllowed().contains(type)){
                Goods goods = economySite.getEconomyComponent().takeFromOutputStorage(type);
                currentVehicle.getStorageComponent().store(goods);
            }
        }
    }

    @Override
    public int getPurchasePrice() {
        return GameSettings.STATION_PURCHASE_PRICE;
    }
}
