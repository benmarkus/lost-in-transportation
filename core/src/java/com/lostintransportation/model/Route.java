package com.lostintransportation.model;

import com.lostintransportation.model.structures.Station;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ordered station route assigned to a vehicle.
 */
public class Route implements Serializable
{
    private final ArrayList<Station> stations = new ArrayList<>();

    public Route() {
    }

    public Route(List<Station> stations) {
        setStations(stations);
    }

    public void setStations(List<Station> orderedStations) {
        stations.clear();
        if (orderedStations == null) {
            return;
        }

        for (Station station : orderedStations) {
            if (station != null) {
                stations.add(station);
            }
        }
    }

    public boolean addStation(Station station) {
        if (station == null) {
            return false;
        }
        stations.add(station);
        return true;
    }

    public List<Station> getStations() {
        return Collections.unmodifiableList(stations);
    }

    public int size() {
        return stations.size();
    }

    public void clear() {
        stations.clear();
    }

    public boolean isCircular() {
        if (stations.isEmpty()) {
            return false;
        }
        if (stations.size() == 1) {
            return true;
        }
        return stations.get(0) == stations.get(stations.size() - 1);
    }

    /**
     * Completes a non-circular route by appending the return path.
     * Example: A-B-C becomes A-B-C-B-A.
     */
    public void closeWithReturnPath() {
        if (stations.size() <= 1 || isCircular()) {
            return;
        }

        for (int i = stations.size() - 2; i >= 0; i--) {
            stations.add(stations.get(i));
        }
    }
}
