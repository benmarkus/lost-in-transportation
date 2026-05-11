package com.lostintransportation.model.structures;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Goods;

import java.util.List;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.vehicles.Vehicle;

import java.util.UUID;

/**
 * Represents a station in the game.
 * Stations are placed on roads and handle vehicle arrivals and departures.
 */
public class Station implements Purchasable, Maintainable, Describable
{
    private UUID id;
    private Vehicle currentVehicle;
    private EconomySite economySite;

    private MoneyAmount payout;

    /**
     * Constructs a new Station with a default maintenance cost of 100.
     */
    public Station() {
        this.id = UUID.randomUUID();
        this.currentVehicle = null;
        this.payout = MoneyAmount.zero();
    }

    /**
     * Gets the unique identifier of the station.
     *
     * @return the GUID of the station
     */
    public UUID getId() {
        return id;
    }

    public static MoneyAmount price() {
        return GameSettings.STATION_PURCHASE_PRICE;
    }

    @Override
    public MoneyAmount getPurchasePrice() {
        return price();
    }

    public static MoneyAmount maintenanceCost() {
        return GameSettings.STATION_MAINTENANCE_COST;
    }

    @Override
    public MoneyAmount getMaintenanceCost() {
        return maintenanceCost();
    }

    @Override
    public List<Attribute> describe() {
        return List.of(
            new Attribute("Maintenance cost", getMaintenanceCost().toString())
        );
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
        for(GoodsType type : currentVehicle.getAllowedGoodsTypes()){
            if(economySite.getInputAllowed().contains(type)){
                int spaceInInputStorage = economySite.getInputStorageRemaining(type);
                if(spaceInInputStorage > 0){
                    Goods goods = currentVehicle.takeGoods(type, spaceInInputStorage);
                    economySite.addToInputStorage(goods);
                    MoneyAmount reward = economySite.calculateDeliveryReward(goods);
                    this.payout = this.payout.add(reward);
                }
            }
        }

        // LOADING VEHICLE
        for(GoodsType type : currentVehicle.getAllowedGoodsTypes()){
            if(economySite.getOutputAllowed().contains(type)){
                int canLoad = currentVehicle.remaining(type);
                if (canLoad > 0) {
                    Goods goods = economySite.takeFromOutputStorage(type, canLoad);
                    currentVehicle.storeGoods(goods);
                }
            }
        }
    }

    public MoneyAmount awardPayout(){
        MoneyAmount amount = this.payout;
        payout = MoneyAmount.zero();

        return amount;
    }
}
