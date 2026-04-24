package com.lostintransportation.gateway.commands;

import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.model.GameSpeed;

/**
 * Command that changes the current game simulation speed.
 *
 * @param speed the target speed to apply
 */
public record SetGameSpeedCommand(GameSpeed speed) implements Command {}
