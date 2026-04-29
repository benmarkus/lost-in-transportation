package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.config.GameSettings;

/**
 * Handles actions and changes related to the Player.
 *
 */
public class PlayerController
{
    public void awardTickIncome(Player player) {
        player.award(MoneyAmount.of(player.getTotalIncome() / GameSettings.TICKS_PER_MONTH));
    }

    public void chargeTickMaintenance(Player player) {
        player.charge(player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH));
    }

    public void updateDebtStatus(Player player) {
        player.updateDebtStatus();
    }

    /**
     * Calculates net income contribution for one tick.
     *
     * @return tick income minus tick maintenance cost
     */
    public MoneyAmount getTickIncome(Player player) {
        MoneyAmount tickIncome = MoneyAmount.of(player.getTotalIncome() / GameSettings.TICKS_PER_MONTH);
        MoneyAmount tickMaintenanceCost = player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH);
        return tickIncome.subtract(tickMaintenanceCost);
    }

    /**
     * Returns total monthly income from all owned assets/sources.
     *
     * @return aggregated income amount
     */
    public MoneyAmount getTotalIncome(Player player) {
        return MoneyAmount.of(player.getTotalIncome());
    }

    /**
     * Returns total monthly maintenance cost from all owned assets.
     *
     * @return aggregated maintenance cost
     */
    public MoneyAmount getTotalMaintenanceCost(Player player) {
        return player.getTotalMaintenanceCost();
    }

    /**
     * Returns the per-tick maintenance cost.
     *
     * @return tick maintenance cost
     */
    public MoneyAmount getTickMaintenanceCost(Player player) {
        return player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH);
    }

    /**
     * Checks whether the player can afford a cost.
     *
     * @param amount amount to check
     * @return true if the player has enough capital
     */
    public boolean canAfford(Player player, MoneyAmount amount) {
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
    public CommandResult purchase(Player player, Purchasable purchasable) {
        Objects.requireNonNull(purchasable);

        if (!canAfford(player, purchasable.getPurchasePrice())) {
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
    public void chargeExtraCost(Player player, MoneyAmount amount) {
        if (!amount.isZero() && !amount.isNegative()) {
            player.charge(amount);
        }
    }

    /**
     * Returns the player's display name.
     *
     * @return player name
     */
    public String getPlayerName(Player player) {
        return player.getName();
    }

    /**
     * Returns current player capital.
     *
     * @return current capital amount
     */
    public MoneyAmount getPlayerCapital(Player player) {
        return player.getCapital();
    }

    /**
     * Returns the number of assets currently owned by the player.
     *
     * @return owned asset count
     */
    public int getOwnedAssetCount(Player player) {
        return player.getAssets().size();
    }

    /**
     * Returns all vehicles currently owned by the player.
     *
     * @return list of owned vehicles
     */
    public List<Vehicle> getVehicles(Player player) {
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
    public CommandResult upgradeVehicle(Player player, Vehicle vehicle) {
        Objects.requireNonNull(vehicle);

        MoneyAmount upgradeCost = vehicle.getUpgradeCost();
        if (!canAfford(player, upgradeCost)) {
            return new CommandResult.Failure("Not enough capital to upgrade vehicle");
        }

        player.charge(upgradeCost);
        vehicle.upgrade();
        return new CommandResult.Success();
    }
}
