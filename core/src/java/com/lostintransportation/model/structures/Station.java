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

    private int payout;

    /**
     * Constructs a new Station with a default maintenance cost of 100.
     */
    public Station() {
        this.id = UUID.randomUUID();
        this.currentVehicle = null;
        this.payout = 0;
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
                Goods goods = currentVehicle.takeGoods(type);
                economySite.addToInputStorage(goods);

                if(economySite instanceof City city && goods.getAmount() > 0){
                    payout += (int) calculateDeliveryReward(goods, city);
                    city.onDelivery(type, goods.getAmount());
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

    private float calculateDeliveryReward(Goods goods, City city) {
        float baseValue = goods.getBaseValue();
        double currentNeed = city.getCurrentNeed(goods.getType());
        double baseNeed = city.getBaseNeed(goods.getType());
        float needBonus = 1f + (float)((currentNeed - baseNeed) / (100.0 - baseNeed));

        return baseValue * needBonus;
    }

    public int collectPayout(){
        int amount = payout;
        payout = 0;
        return amount;
    }
}
