package com.lostintransportation.commands;

import com.lostintransportation.commands.interfaces.Command;
import com.lostintransportation.model.Tile;

/**
 * Command that places a road on the given tile.
 *
 * @param tile the tile to place the road on
 */
public record BuildRoadCommand(Tile tile) implements Command {}
