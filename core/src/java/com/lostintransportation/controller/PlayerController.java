package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.List;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Sellable;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.model.enums.VehicleState;
import com.lostintransportation.config.GameSettings;

/**
 * Handles actions and changes related to the Player.
 * 
 */
public class PlayerController{
    private Player player;
    private CommandQueue cQueue;
    private ToolType toolType = ToolType.NONE;

    /**
     * Constructs a PlayerController for the player.
     * 
     * @param player the Player this controller manages
     */
    public PlayerController(Player player){
        this.player = player;
        this.cQueue = new CommandQueue();
    }

    /**
     * Processes the pending commands in the queue in the current game tick.
     * Applies tick-level income and maintenance changes to player capital.
     */
    public void tick(){
        executeCommands();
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
     * Enqueues a command for execution during the next controller tick.
     *
     * @param command command to enqueue
     */
    public void addCommand(Command command){
        cQueue.addCommand(command);
    }

    /**
     * Executes every command currently buffered in the CommandQueue
     */
    private void executeCommands(){
        cQueue.flush();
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
     * @return true if purchase completed, false otherwise
     */
    public boolean purchase(Purchasable purchasable){
        if (purchasable == null || !canAfford(purchasable.getPurchasePrice())) {
            return false;
        }
        player.addAsset(purchasable);
        player.removeCapital(purchasable.getPurchasePrice());
        return true;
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
     * Gets the currently selected interaction tool.
     *
     * @return active tool type
     */
    public ToolType getToolType(){
        return toolType;
    }

    /**
     * Sets the active interaction tool.
     *
     * @param toolType tool to activate
     */
    public void setToolType(ToolType toolType){
        this.toolType = toolType;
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
     * @return true if upgrade succeeded
     */
    public boolean upgradeVehicle(Vehicle vehicle) {
        if (vehicle == null || !player.getAssets().contains(vehicle)) {
            return false;
        }

        int upgradeCost = vehicle.getUpgradeCost();
        if (!canAfford(upgradeCost)) {
            return false;
        }

        player.removeCapital(upgradeCost);
        vehicle.upgrade();
        return true;
    }
}