package com.lostintransportation.commands;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Command;

/**
 * Command that places a station on the given tile.
 *
 * @param tile the tile to place the station on
 */
public record BuildStationCommand(Tile tile) implements Command {}
