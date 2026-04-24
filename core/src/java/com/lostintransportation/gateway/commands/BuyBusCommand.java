package com.lostintransportation.gateway.commands;

import com.lostintransportation.gateway.commands.interfaces.Command;

/**
 * Command that purchases a bus for the player.
 */
public record BuyBusCommand() implements Command {}
