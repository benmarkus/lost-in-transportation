package com.lostintransportation.model.interfaces;

import java.io.Serializable;

/**
 * Represents an object that can be purchased in the game.
 * Provides information about the purchase price and maintenance costs.
 */
public interface Purchasable extends Serializable {
    /**
     * Gets the purchase price of the object.
     * 
     * @return the purchase price in currency units
     */
    public abstract int getPurchasePrice();
    
    /**
     * Gets the maintenance cost of the object.
     * 
     * @return the maintenance cost per time period
     */
    public abstract int getMaintenanceCost();
}