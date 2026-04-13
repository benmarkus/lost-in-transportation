package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Bakery;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Butchery;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.Factory;
import com.lostintransportation.model.structures.Farm;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mine;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Water;
import com.lostintransportation.model.structures.interfaces.Traverser;
import com.lostintransportation.model.types.Speed;

public class TrafficComponent implements Traverser, Serializable
{
    private Speed speed;
    private Route route;
    private Route pendingRoute;
    private Tile currentTile;
    private List<Tile> currentPath = new ArrayList<>();
    private int pathIndex;
    private int routeIndex;

    public TrafficComponent(Speed speed) {
        this.speed = speed;
    }

    @Override
    public boolean canTraverseCity(City city) { return true; }
    @Override
    public boolean canTraverseRoad(Road road) { return true; }
    @Override
    public boolean canTraverseBarren(Barren barren) { return false; }
    @Override
    public boolean canTraverseForest(Forest forest) { return false; }
    @Override
    public boolean canTraverseBakery(Bakery bakery) { return false; }
    @Override
    public boolean canTraverseButchery(Butchery butchery) {
        return false;
    }
    @Override
    public boolean canTraverseFactory(Factory factory) {
        // TODO Auto-generated method stub
        return false;
    }
    @Override
    public boolean canTraverseFarm(Farm farm) {
        // TODO Auto-generated method stub
        return false;
    }
    @Override
    public boolean canTraverseMine(Mine mine) {
        // TODO Auto-generated method stub
        return false;
    }
    @Override
    public boolean canTraverseMountain(Mountain mountain) {
        // TODO Auto-generated method stub
        return false;
    }
    @Override
    public boolean canTraverseWater(Water water) {
        // TODO Auto-generated method stub
        return false;
    }

    public Speed getSpeed()       { return speed; }
    public void setSpeed(Speed s) { this.speed = s; }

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

    public Tile getCurrentTile()                { return currentTile; }
    public void setCurrentTile(Tile tile)       { this.currentTile = tile; }

    public List<Tile> getCurrentPath()          { return Collections.unmodifiableList(currentPath); }
    public void setCurrentPath(List<Tile> path) { this.currentPath = new ArrayList<>(path); }

    public int getPathIndex()                   { return pathIndex; }
    public void setPathIndex(int index)         { this.pathIndex = index; }

    public int getRouteIndex()                  { return routeIndex; }
    public void setRouteIndex(int index)        { this.routeIndex = index; }
}
