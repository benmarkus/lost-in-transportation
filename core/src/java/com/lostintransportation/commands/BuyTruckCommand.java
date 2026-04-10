package com.lostintransportation.commands;

import com.lostintransportation.model.interfaces.Command;

/**
 * Command that purchases a truck for the player.
 */
public record BuyTruckCommand() implements Command {}
