package com.lostintransportation.gateway.interfaces;

import com.lostintransportation.model.Tile;

@FunctionalInterface
public interface ToolHandler
{
    void handle(Tile tile);
}
