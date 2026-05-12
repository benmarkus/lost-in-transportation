package com.lostintransportation.view.tools;

import java.util.Objects;
import java.util.function.Consumer;

import com.lostintransportation.model.Tile;

public final class SelectTileTool implements TileTool
{
    private final Consumer<Tile> onTileSelected;

    public SelectTileTool(Consumer<Tile> onTileSelected) {
        this.onTileSelected = Objects.requireNonNull(onTileSelected);
    }

    @Override
    public void apply(Tile tile) {
        onTileSelected.accept(tile);
    }
}