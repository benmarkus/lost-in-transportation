package com.lostintransportation.model.interfaces;

import com.lostintransportation.model.types.MoneyAmount;

import java.io.Serializable;

/**
 * Represents an object that can be purchased in the game.
 * Provides information about the purchase price and maintenance costs.
 */
public interface Purchasable
extends Serializable {
    /**
     * Gets the purchase price of the object.
     *
     * @return the purchase price in currency units
     */
    MoneyAmount getPurchasePrice();
}