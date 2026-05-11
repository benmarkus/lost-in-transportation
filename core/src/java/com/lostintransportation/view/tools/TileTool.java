package com.lostintransportation.view.tools;

import com.lostintransportation.model.Tile;

@FunctionalInterface
public interface TileTool
{
    void apply(Tile tile);
}