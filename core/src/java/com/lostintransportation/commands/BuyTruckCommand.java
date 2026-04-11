package com.lostintransportation.commands;

import com.lostintransportation.commands.interfaces.Command;

/**
 * Command that purchases a truck for the player.
 */
public record BuyTruckCommand() implements Command {}
