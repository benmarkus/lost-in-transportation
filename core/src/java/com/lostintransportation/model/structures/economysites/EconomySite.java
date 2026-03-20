package com.lostintransportation.model.structures.economysites;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.interfaces.TickingEntity;

import java.util.UUID;

/**
 * Abstract base class for economical structures in the game.
 * The EconomySite has a unique id and a name
 */
public abstract class EconomySite implements Structure, TickingEntity {
    private UUID id;
    private String name;
    protected EconomyComponent economyComponent;

    /**
     * Constructs a new EconomySite with the given name and a randomly generated
     * unique id.
     *
     * @param name the display name of the site
     */
    public EconomySite(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
    }

    /**
     * Updates the site every game tick.
     */
    public void tick() {
        System.out.println(this.name + " ticks.");
        this.economyComponent.tick();
    }

    /**
     * Returns the unique id of this site.
     *
     * @return the unique id of the site
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the name of this site.
     *
     * @return the name of the site
     */
    public String getName() {
        return name;
    }

    public String getType() {
        return this.getClass().getSimpleName();
    }

    public EconomyComponent getEconomyComponent() {
        return economyComponent;
    }
}
