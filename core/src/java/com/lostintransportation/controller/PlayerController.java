package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.enums.VehicleState;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.config.GameSettings;

/**
 * Handles actions and changes related to the Player.
 *
 */
public class PlayerController
{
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
        MoneyAmount tickIncome = MoneyAmount.of(player.getTotalIncome() / GameSettings.TICKS_PER_MONTH);
        MoneyAmount tickMaintenanceCost = player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH);

        player.award(tickIncome);
        player.charge(tickMaintenanceCost);
        player.tick();
    }

    /**
     * Calculates net income contribution for one tick.
     *
     * @return tick income minus tick maintenance cost
     */
    public MoneyAmount getTickIncome() {
        MoneyAmount tickIncome = MoneyAmount.of(player.getTotalIncome() / GameSettings.TICKS_PER_MONTH);
        MoneyAmount tickMaintenanceCost = player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH);
        return tickIncome.subtract(tickMaintenanceCost);
    }

    /**
     * Returns total monthly income from all owned assets/sources.
     *
     * @return aggregated income amount
     */
    public MoneyAmount getTotalIncome() {
        return MoneyAmount.of(player.getTotalIncome());
    }

    /**
     * Returns total monthly maintenance cost from all owned assets.
     *
     * @return aggregated maintenance cost
     */
    public MoneyAmount getTotalMaintenanceCost() {
        return player.getTotalMaintenanceCost();
    }

    /**
     * Returns the per-tick maintenance cost.
     *
     * @return tick maintenance cost
     */
    public MoneyAmount getTickMaintenanceCost() {
        return player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH);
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
    public boolean canAfford(MoneyAmount amount) {
        Objects.requireNonNull(player);

        return !amount.isNegative() && player.canAfford(amount);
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
        player.charge(purchasable.getPurchasePrice());
        return new CommandResult.Success();
    }

    /**
     * Deducts an additional one-time cost from player capital.
     *
     * @param amount amount to deduct
     */
    public void chargeExtraCost(MoneyAmount amount) {
        if (!amount.isZero() && !amount.isNegative()) {
            player.charge(amount);
        }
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
    public MoneyAmount getPlayerCapital() {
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
    public void addInitialRoadsToAssets(List<Tile> roadTiles) {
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

        MoneyAmount upgradeCost = vehicle.getUpgradeCost();
        if (!canAfford(upgradeCost)) {
            return new CommandResult.Failure("Not enough capital to upgrade vehicle");
        }

        player.charge(upgradeCost);
        vehicle.upgrade();
        return new CommandResult.Success();
    }
}