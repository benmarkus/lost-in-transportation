package com.lostintransportation.gateway.commands;

import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.model.Tile;

/**
 * Command that places a station on the given tile.
 *
 * @param tile the tile to place the station on
 */
public record BuildStationCommand(Tile tile) implements Command {}
