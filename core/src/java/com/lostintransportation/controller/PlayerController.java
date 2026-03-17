package com.lostintransportation.controller;

import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.Sellable;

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
    }

    /**
     * Processes the pending commands in the queue in the current game tick.
     */
    public void tick(){
        executeCommands();
    }

    /**
     * Executes every command currently buffered in the CommandQueue
     */
    private void executeCommands(){
        // TODO
    }

    /**
     * Handles the purchase of an asset.
     * Deducts the costs of the assets's purchase price from player's capital
     * and adds the asset to the player's owned assets.
     * 
     * @param purchasable the asset purchased
     */
    private void purchase(Purchasable purchasable){
        // TODO: adding asset to player's list
        deductCosts(purchasable.getPurchasePrice());
    }

    /**
     * Handles the sale of an asset.
     * Awards the assets's sell price to the player's capital.
     * 
     * @param sellable the asset sold
     */
    private void sell(Sellable sellable){
        // TODO: removing asset from player's list
        awardPayment(sellable.getSellPrice());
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