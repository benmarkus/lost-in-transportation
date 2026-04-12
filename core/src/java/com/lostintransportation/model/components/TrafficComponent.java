package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.lostintransportation.model.Route;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.TraversalType;
import com.lostintransportation.model.types.Speed;

public class TrafficComponent implements Serializable
{
    private Speed speed;
    private Route route;
    private Route pendingRoute;
    private final TraversalType traversalType;
    private Tile currentTile;
    private List<Tile> currentPath = new ArrayList<>();
    private int pathIndex;
    private int routeIndex;

    public TrafficComponent(TraversalType traversalType, Speed speed) {
        this.traversalType = traversalType;
        this.speed = speed;
    }

    public Speed getSpeed()          { return speed; }
    public void setSpeed(Speed s)    { this.speed = s; }

    public Route getRoute() { return route; }

    public void assignRoute(Route newRoute) {
        if (newRoute == null || newRoute.size() == 0) return;
        if (hasRoute()) { this.pendingRoute = newRoute; return; }
        this.route = newRoute;
    }

    public Route getPendingRoute()   { return pendingRoute; }
    public boolean hasPendingRoute() { return pendingRoute != null && pendingRoute.size() > 0; }

    public void activatePendingRoute() {
        if (!hasPendingRoute()) return;
        this.route = this.pendingRoute;
        this.pendingRoute = null;
    }

    public boolean hasRoute() { return route != null && route.size() > 0; }

    public TraversalType getTraversalType() { return traversalType; }

    public boolean canTraverse(Tile tile) {
        return switch (traversalType) {
            case ROAD -> tile.hasRoad();
        };
    }

    public Tile getCurrentTile()                { return currentTile; }
    public void setCurrentTile(Tile tile)       { this.currentTile = tile; }

    public List<Tile> getCurrentPath()          { return Collections.unmodifiableList(currentPath); }
    public void setCurrentPath(List<Tile> path) { this.currentPath = new ArrayList<>(path); }

    public int getPathIndex()                   { return pathIndex; }
    public void setPathIndex(int index)         { this.pathIndex = index; }

    public int getRouteIndex()                  { return routeIndex; }
    public void setRouteIndex(int index)        { this.routeIndex = index; }
}
