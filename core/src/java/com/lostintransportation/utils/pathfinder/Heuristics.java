package com.lostintransportation.utils.pathfinder;

import com.lostintransportation.model.Tile;

public final class Heuristics 
{
    public static int manhattan(Tile a, Tile b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    public static int chebyshev(Tile a, Tile b) {
        int dx = Math.abs(a.getX() - b.getX());
        int dy = Math.abs(a.getY() - b.getY());
        return Math.max(dx, dy);
    }

    public static int euclidean(Tile a, Tile b) {
        int dx = a.getX() - b.getX();
        int dy = a.getY() - b.getY();
        return (int) Math.sqrt(dx * dx + dy * dy);
    }

    private Heuristics() { throw new IllegalStateException(); }
}