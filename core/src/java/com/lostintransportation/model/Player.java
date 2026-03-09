package com.lostintransportation.model;

import java.util.ArrayList;
import java.util.List;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.Purchasable;

/**
 * Represents the player in the game.
 * The player has a name, starting capital and a list of owned assets.
 */
public class Player{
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
    public void addCapital(int amount){
        capital += amount;
    }

    /**
     * Decreases the player's capital by a specific amount.
     * Called when the player pays maintenance costs or purchases an asset.
     * 
     * @param amount the amount removed from the player's capital, must be a positive number
     */
    public void removeCapital(int amount){
        capital -= amount;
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