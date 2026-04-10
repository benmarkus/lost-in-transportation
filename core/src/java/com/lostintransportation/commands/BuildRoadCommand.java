package com.lostintransportation.commands;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Command;

/**
 * Command that places a road on the given tile.
 *
 * @param tile the tile to place the road on
 */
public record BuildRoadCommand(Tile tile) implements Command {}
