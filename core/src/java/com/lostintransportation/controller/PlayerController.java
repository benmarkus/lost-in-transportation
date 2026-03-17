package com.lostintransportation.controller;

import com.lostintransportation.model.Road;
import com.lostintransportation.model.Tile;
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
     */
    public void tick(){
        executeCommands();
    }

    /**
     * Handles player-side logic when game tick advances.
     * Flushes queued commands and applies maintenance at month boundaries.
     *
     * @param previousTick tick number before increment
     * @param currentTick tick number after increment
     */
    public void onGameTickAdvanced(int previousTick, int currentTick) {
        tick();

        LocalDateTime previousDate = GameDateFormatter.tickNumberToDate(previousTick);
        LocalDateTime currentDate = GameDateFormatter.tickNumberToDate(currentTick);
        if (previousDate.getYear() != currentDate.getYear()
                || previousDate.getMonth() != currentDate.getMonth()) {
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
     * Places a road on a tile if grid constraints and player budget both allow it.
     *
     * @param gridController grid controller used for placement rules
     * @param tile target tile
     * @return true if road purchase and placement succeeded
     */
    public boolean placeRoad(GridController gridController, Tile tile) {
        if (gridController == null || tile == null) {
            return false;
        }

        Road candidateRoad = gridController.createRoadStructure();
        if (!player.canAfford(candidateRoad.getPurchasePrice())) {
            return false;
        }

        if (!gridController.addRoad(tile)) {
            return false;
        }

        purchase(candidateRoad);
        return true;
    }

    /**
     * Deducts periodic maintenance for all currently owned assets.
     */
    public void applyMaintenanceTick() {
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
     */
    private void purchase(Purchasable purchasable){
        player.addAsset(purchasable);
        deductCosts(purchasable.getPurchasePrice());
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

    public Player getPlayer() {
        return player;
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
}