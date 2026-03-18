package com.lostintransportation.controller;

import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Sellable;
import com.lostintransportation.config.GameSettings;

/**
 * Handles actions and changes related to the Player.
 * 
 */
public class PlayerController{
    private Player player;
    private CommandQueue cQueue;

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
     * Applies monthly maintenance when a month boundary is crossed.
     *
     * @param currentTick tick value after increment
     */
    public void tick(){
        executeCommands();

        int tickIncome = player.getIncome() / GameSettings.TICKS_PER_MONTH;
        int tickMaintenanceCost = player.getTotalMaintenanceCost() / GameSettings.TICKS_PER_MONTH;

        player.addCapital(tickIncome);
        player.removeCapital(tickMaintenanceCost);
    }

    public int getTotalIncome() {
        int tickIncome = player.getIncome() / GameSettings.TICKS_PER_MONTH;
        int tickMaintenanceCost = player.getTotalMaintenanceCost() / GameSettings.TICKS_PER_MONTH;
        return tickIncome - tickMaintenanceCost;
    }

    /**
     * Executes every command currently buffered in the CommandQueue
     */
    private void executeCommands(){
        cQueue.flush();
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
    private void sell(Sellable sellable){
        player.removeAsset(sellable);
        player.addCapital(sellable.getSellPrice());
    }

    public String getPlayerName() {
        return player.getName();
    }

    public int getPlayerCapital() {
        return player.getCapital();
    }

    public int getOwnedAssetCount() {
        return player.getAssets().size();
    }

}