package com.lostintransportation.commands;

import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.interfaces.Command;

/**
 * Command that changes the current game simulation speed.
 *
 * @param speed the target speed to apply
 */
public record SetGameSpeedCommand(GameSpeed speed) implements Command {}
