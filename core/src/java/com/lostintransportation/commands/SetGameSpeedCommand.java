package com.lostintransportation.commands;

import com.lostintransportation.commands.interfaces.Command;
import com.lostintransportation.model.GameSpeed;

/**
 * Command that changes the current game simulation speed.
 *
 * @param speed the target speed to apply
 */
public record SetGameSpeedCommand(GameSpeed speed) implements Command {}
