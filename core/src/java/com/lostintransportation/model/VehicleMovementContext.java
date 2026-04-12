package com.lostintransportation.model;

import java.util.List;

import com.lostintransportation.model.structures.Station;

/**
 * Provides movement-related services to vehicle state handlers.
 * Implemented by the controller layer so state handlers stay model-pure.
 */
public interface VehicleMovementContext
{
    Tile getTileForStation(Station station);
    List<Tile> findPath(Tile from, Tile to, Vehicle vehicle);
}
