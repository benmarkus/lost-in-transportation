package com.lostintransportation.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.Purchasable;

/**
 * Represents the player in the game.
 * The player has a name, starting capital and a list of owned assets.
 */
public class Player implements Serializable {
    private String name;
    private int capital;
    private List<Purchasable> assets;

    /**
     * Constructs a new Player with a specified name and starting capital.
     * The user can change the starting capital in the settings
     * @param name the name of the player
     */
    public Player(String name){
        this.name = name;
        this.capital = GameSettings.STARTING_CAPITAL;
        this.assets = new ArrayList<>();
    }

    /**
     * Increases the player's capital by a specific amount.
     * Called when the player completes a delivery or sells an asset.
     * 
     * @param amount the amount added to the player's capital, must be a positive number
     */
    public void addCapital(double amount){
        capital = (int) (capital + amount);
    }

    /**
     * Decreases the player's capital by a specific amount.
     * Called when the player pays maintenance costs or purchases an asset.
     * 
     * @param amount the amount removed from the player's capital, must be a positive number
     */
    public void removeCapital(double amount){
        capital = (int) (capital - amount);
    }

    /**
     * Checks whether the player can afford a given amount.
     *
     * @param amount the amount to check
     * @return true if player has at least this much capital
     */
    public boolean canAfford(int amount) {
        return amount >= 0 && capital >= amount;
    }

    /**
     * Adds a purchasable asset to the player inventory.
     *
     * @param asset the asset to add
     */
    public void addAsset(Purchasable asset) {
        if (asset != null) {
            assets.add(asset);
        }
    }

    /**
     * Removes a purchasable asset from the player inventory.
     *
     * @param asset the asset to remove
     * @return true if the asset was found and removed
     */
    public boolean removeAsset(Purchasable asset) {
        return assets.remove(asset);
    }

    /**
     * Sums all maintenance costs for currently owned assets.
     *
     * @return total maintenance cost
     */
    public int getTotalMaintenanceCost() {
        int total = 0;
        for (Purchasable asset : assets) {
            total += asset.getMaintenanceCost();
        }
        return total;
    }

    /**
     * Returns the player's gross monthly income.
     *
     * @return monthly income amount
     */
    public int getTotalIncome() {
        return 10000; // Placeholder for income calculation logic
    }

    /**
     * Returns the player's name.
     * 
     * @return the name of the player
     */
    public String getName(){
        return name;
    }

    /**
     * Returns the player's capital.
     * 
     * @return the current capital
     */
    public int getCapital(){
        return capital;
    }

    /**
     * Returns the list of every asset currently owned by the player.
     * 
     * @return a list of assets
     */
    public List<Purchasable> getAssets(){
        return assets;
    }
}