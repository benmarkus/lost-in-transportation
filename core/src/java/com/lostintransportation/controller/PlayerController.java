package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Sellable;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.enums.VehicleState;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.config.GameSettings;

/**
 * Handles actions and changes related to the Player.
 *
 */
public class PlayerController{
    private Player player;

    /**
     * Constructs a PlayerController for the player.
     *
     * @param player the Player this controller manages
     */
    public PlayerController(Player player){
        this.player = player;
    }

    /**
     * Applies tick-level income and maintenance changes to player capital.
     */
    public void tick(){
        activateDeferredRoutes();
        double tickIncome = player.getTotalIncome() / GameSettings.TICKS_PER_MONTH;
        double tickMaintenanceCost = player.getTotalMaintenanceCost() / GameSettings.TICKS_PER_MONTH;

        player.addCapital(tickIncome);
        player.removeCapital(tickMaintenanceCost);
    }

    /**
     * Calculates net income contribution for one tick.
     *
     * @return tick income minus tick maintenance cost
     */
    public double getTickIncome() {
        double tickIncome = player.getTotalIncome() / GameSettings.TICKS_PER_MONTH;
        double tickMaintenanceCost = player.getTotalMaintenanceCost() / GameSettings.TICKS_PER_MONTH;
        return tickIncome - tickMaintenanceCost;
    }

    /**
     * Returns total monthly income from all owned assets/sources.
     *
     * @return aggregated income amount
     */
    public int getTotalIncome() {
        return player.getTotalIncome();
    }

    /**
     * Returns total monthly maintenance cost from all owned assets.
     *
     * @return aggregated maintenance cost
     */
    public int getTotalMaintenanceCost() {
        return player.getTotalMaintenanceCost();
    }

    /**
     * Executes a player command immediately and returns its result.
     *
     * @param command command to execute
     * @return result of the command execution
     */
    public CommandResult addCommand(Command command){
        return switch (command.execute()) {
            case CommandResult.Success s -> s;
            case CommandResult.Failure f -> f;
        };
    }

    private void activateDeferredRoutes() {
        for (Vehicle vehicle : getVehicles()) {
            if (!vehicle.hasPendingRoute()) {
                continue;
            }
            if (vehicle.getState() != VehicleState.TRAVELING) {
                vehicle.activatePendingRoute();
            }
        }
    }

    /**
     * Checks whether the player can afford a cost.
     *
     * @param amount amount to check
     * @return true if the player has enough capital
     */
    public boolean canAfford(int amount) {
        return player != null && amount >= 0 && player.canAfford(amount);
    }

    /**
     * Handles the purchase of an asset.
     * Deducts the costs of the assets's purchase price from player's capital
     * and adds the asset to the player's owned assets.
     *
     * @param purchasable the asset purchased
     * @return Success if purchase completed, Failure with reason otherwise
     */
    public CommandResult purchase(Purchasable purchasable){
        Objects.requireNonNull(purchasable);

        if (!canAfford(purchasable.getPurchasePrice())) {
            return new CommandResult.Failure("Not enough capital");
        }
        
        player.addAsset(purchasable);
        player.removeCapital(purchasable.getPurchasePrice());
        return new CommandResult.Success();
    }

    /**
     * Deducts an additional one-time cost from player capital.
     *
     * @param amount amount to deduct
     */
    public void chargeExtraCost(int amount) {
        if (amount > 0) {
            player.removeCapital(amount);
        }
    }

    /**
     * Handles the sale of an asset.
     * Awards the assets's sell price to the player's capital.
     *
     * @param sellable the asset sold
     */
    public void sell(Sellable sellable){
        player.removeAsset(sellable);
        player.addCapital(sellable.getSellPrice());
    }

    /**
     * Returns the player's display name.
     *
     * @return player name
     */
    public String getPlayerName() {
        return player.getName();
    }

    /**
     * Returns current player capital.
     *
     * @return current capital amount
     */
    public int getPlayerCapital() {
        return player.getCapital();
    }

    /**
     * Returns the number of assets currently owned by the player.
     *
     * @return owned asset count
     */
    public int getOwnedAssetCount() {
        return player.getAssets().size();
    }

    /**
     * Marks initial road structures as already-owned player assets.
     *
     * @param roadTiles tiles containing initial roads
     */
    public void addInitialRoadsToAssets(ArrayList<Tile> roadTiles) {
        for (Tile roadTile : roadTiles) {
            player.addAsset((Purchasable) roadTile.getStructure());
        }
    }

    /**
     * Returns all vehicles currently owned by the player.
     *
     * @return list of owned vehicles
     */
    public List<Vehicle> getVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        for (Purchasable asset : player.getAssets()) {
            if (asset instanceof Vehicle v) {
                vehicles.add(v);
            }
        }
        return vehicles;
    }

    /**
     * Upgrades an owned vehicle if the player can afford it.
     *
     * @param vehicle vehicle to upgrade
     * @return Success, or Failure with a specific reason
     */
    public CommandResult upgradeVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);

        int upgradeCost = vehicle.getUpgradeCost();
        if (!canAfford(upgradeCost)) {
            return new CommandResult.Failure("Not enough capital to upgrade vehicle");
        }

        player.removeCapital(upgradeCost);
        vehicle.upgrade();
        return new CommandResult.Success();
    }
}