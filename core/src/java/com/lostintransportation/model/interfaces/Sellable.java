package com.lostintransportation.model.interfaces;

/**
 * Represents an object that can be sold in the game.
 * Provides information about the sell price.
 */
public interface Sellable extends Purchasable {
    /**
     * Gets the sell price of the object.
     * 
     * @return the sell price in currency units
     */
    public int getSellPrice();
}
