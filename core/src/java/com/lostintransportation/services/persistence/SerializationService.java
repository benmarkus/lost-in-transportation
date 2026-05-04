package com.lostintransportation.services.persistence;

import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.util.List;

/**
 * Canonical list of every {@link Serializable} class that participates in the
 * {@link com.lostintransportation.model.GameState} object graph.
 *
 * <p>{@link #computeGraphFingerprint()} combines the JVM-computed
 * {@code serialVersionUID} of every listed class into a single 64-bit value
 * used as the save-file format version.  Because none of the graph classes
 * declares an <em>explicit</em> {@code serialVersionUID}, the JVM derives each
 * UID from the class's own structural fingerprint (field names/types, method
 * signatures).  Consequently, any structural change to any participating class
 * changes the composite fingerprint, and older save files are rejected before
 * deserialization is even attempted — covering the entire object graph, not
 * just {@link com.lostintransportation.model.GameState} itself.
 *
 * <p><strong>Maintenance rule:</strong> whenever a new {@link Serializable}
 * class is added to (or removed from) the object graph, update
 * {@link #GRAPH_CLASSES} accordingly.  The accompanying
 * {@code SerializationRegistryTest} verifies that every entry is actually
 * {@link Serializable} and that no entry has suppressed structural detection
 * by declaring an explicit {@code serialVersionUID}.
 *
 * <p><strong>Private inner types:</strong> {@code Road.VehiclePair} is a
 * private record inside {@link com.lostintransportation.model.structures.Road}
 * and cannot be referenced by name.  It is loaded reflectively so that
 * changes to its fields are still captured in the composite fingerprint.
 */
public final class SerializationService
{
    /**
     * Every {@link Serializable} class reachable from
     * {@link com.lostintransportation.model.GameState} during a save.
     * Abstract classes are included because their own fields contribute a
     * separate UID that is not captured by any concrete subclass.
     */
    static final List<Class<? extends Serializable>> GRAPH_CLASSES;

    static {
        try {
            @SuppressWarnings("unchecked")
            Class<? extends Serializable> vehiclePair =
                (Class<? extends Serializable>) Class.forName(
                    "com.lostintransportation.model.structures.Road$VehiclePair");

            GRAPH_CLASSES = List.of(
                // Core state
                com.lostintransportation.model.GameState.class,
                com.lostintransportation.model.Grid.class,
                com.lostintransportation.model.Tile.class,
                com.lostintransportation.model.Player.class,
                com.lostintransportation.model.Route.class,
                com.lostintransportation.model.Goods.class,

                // Value types
                com.lostintransportation.model.types.Level.class,
                com.lostintransportation.model.types.CappedLevel.class,
                com.lostintransportation.model.types.MoneyAmount.class,
                com.lostintransportation.model.types.Speed.class,

                // Components
                com.lostintransportation.model.components.EconomyComponent.class,
                com.lostintransportation.model.components.ConsumptionComponent.class,
                com.lostintransportation.model.components.ProductionComponent.class,
                com.lostintransportation.model.components.GoodsProfile.class,
                com.lostintransportation.model.components.StorageComponent.class,
                com.lostintransportation.model.components.FinancesComponent.class,
                com.lostintransportation.model.components.CityNeedsComponent.class,
                com.lostintransportation.model.components.TrafficComponent.class,

                // Structure hierarchy
                com.lostintransportation.model.structures.Barren.class,
                com.lostintransportation.model.structures.Water.class,
                com.lostintransportation.model.structures.Mountain.class,
                com.lostintransportation.model.structures.Forest.class,
                com.lostintransportation.model.structures.EconomySite.class,
                com.lostintransportation.model.structures.City.class,
                com.lostintransportation.model.structures.Mine.class,
                com.lostintransportation.model.structures.Farm.class,
                com.lostintransportation.model.structures.Factory.class,
                com.lostintransportation.model.structures.Bakery.class,
                com.lostintransportation.model.structures.Butchery.class,
                com.lostintransportation.model.structures.Road.class,
                vehiclePair, 
                com.lostintransportation.model.structures.Station.class,

                // Vehicle hierarchy
                com.lostintransportation.model.vehicles.Vehicle.class,
                com.lostintransportation.model.vehicles.Truck.class,
                com.lostintransportation.model.vehicles.Bus.class,
                com.lostintransportation.model.vehicles.BreadTruck.class,
                com.lostintransportation.model.vehicles.CrudeOilTruck.class,
                com.lostintransportation.model.vehicles.GrainTruck.class,
                com.lostintransportation.model.vehicles.LivestockTruck.class,
                com.lostintransportation.model.vehicles.MeatTruck.class,
                com.lostintransportation.model.vehicles.MetalTruck.class,
                com.lostintransportation.model.vehicles.OreTruck.class,
                com.lostintransportation.model.vehicles.PetrolTruck.class,

                // Vehicle state machine
                com.lostintransportation.model.vehicles.statemachine.IdleVehicleState.class,
                com.lostintransportation.model.vehicles.statemachine.LoadingVehicleState.class,
                com.lostintransportation.model.vehicles.statemachine.TravelingVehicleState.class,
                com.lostintransportation.model.vehicles.statemachine.ReroutingVehicleState.class,

                // Production state machine
                com.lostintransportation.model.components.statemachine.IdleProductionState.class,
                com.lostintransportation.model.components.statemachine.PeakProductionState.class,
                com.lostintransportation.model.components.statemachine.RampProductionState.class,
                com.lostintransportation.model.components.statemachine.RecoveryProductionState.class,
                com.lostintransportation.model.components.statemachine.ShockProductionState.class
            );
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Combines the JVM-computed {@code serialVersionUID} of every class in
     * {@link #GRAPH_CLASSES} into a single 64-bit fingerprint.
     *
     * <p>This value changes automatically whenever any participating class is
     * structurally modified (field added, removed, or renamed; method signature
     * change), providing graph-wide change detection rather than only checking
     * {@link com.lostintransportation.model.GameState}.
     */
    public static long computeGraphFingerprint() {
        long hash = 1L;
        for (Class<? extends Serializable> cls : GRAPH_CLASSES) {
            ObjectStreamClass osc = ObjectStreamClass.lookup(cls);
            if (osc != null) {
                hash = 31L * hash + osc.getSerialVersionUID();
            }
        }
        return hash;
    }

    private SerializationService() { throw new IllegalStateException(); }
}
