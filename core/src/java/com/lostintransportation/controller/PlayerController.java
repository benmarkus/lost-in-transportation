package com.lostintransportation.controller;

import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Sellable;
import com.lostintransportation.services.GameDateFormatter;

import java.time.LocalDateTime;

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
     * @param previousTick tick value before increment
     * @param currentTick tick value after increment
     */
    public void tick(int previousTick, int currentTick){
        executeCommands();
        LocalDateTime previousDate = GameDateFormatter.tickNumberToDate(previousTick);
        LocalDateTime currentDate = GameDateFormatter.tickNumberToDate(currentTick);
        if (previousDate.getYear() != currentDate.getYear() || previousDate.getMonth() != currentDate.getMonth()) {
            applyMaintenanceTick();
        }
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
     * Deducts periodic maintenance for all currently owned assets.
     */
    private void applyMaintenanceTick() {
        int totalMaintenance = player.getTotalMaintenanceCost();
        if (totalMaintenance > 0) {
            deductCosts(totalMaintenance);
        }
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
        deductCosts(purchasable.getPurchasePrice());
        return true;
    }

    /**
     * Handles the sale of an asset.
     * Awards the assets's sell price to the player's capital.
     * 
     * @param sellable the asset sold
     */
    private void sell(Sellable sellable){
        awardPayment(sellable.getSellPrice());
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

    /**
     * Deducts a cost from the player's capital.
     * 
     * @param amount the amount deducted
     */
    private void deductCosts(int amount){
        player.removeCapital(amount);
    }

    /**
     * Awards a payment to the player's capital.
     * 
     * @param amount the amount awarded
     */
    private void awardPayment(int amount){
        player.addCapital(amount);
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