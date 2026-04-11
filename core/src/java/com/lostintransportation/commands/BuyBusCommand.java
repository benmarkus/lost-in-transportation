package com.lostintransportation.commands;

import com.lostintransportation.commands.interfaces.Command;

/**
 * Command that purchases a bus for the player.
 */
public record BuyBusCommand() implements Command {}
