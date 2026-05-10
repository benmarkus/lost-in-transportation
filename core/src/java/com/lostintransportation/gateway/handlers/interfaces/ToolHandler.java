package com.lostintransportation.gateway.handlers.interfaces;

import com.lostintransportation.model.Tile;

@FunctionalInterface
public interface ToolHandler
{
    void handle(Tile tile);
}
