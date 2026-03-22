package com.lostintransportation.model.structures;

import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.interfaces.Upgradable;
import com.lostintransportation.model.interfaces.Structure;
/**
 * Represents a forest in the game.
 * Forests can spread to adjacent tiles and can be upgraded to increase their level.
 */
public class Forest implements Structure, TickingEntity, Spreadable, Upgradable {
    private int level;

    /**
     * Constructs a new Forest with level 1.
     */
    public Forest() {
        this.level = 1;
    }

    /**
     * Updates the forest state for a single time step.
     * Implements time-based behavior such as spreading or growing.
     */
    @Override
    public void tick() {
        // Implement tick behavior for the forest, such as spreading or growing
    }

    /**
     * Spreads the forest to an adjacent tile.
     *
     * @param t the Tile to spread to
     */
    @Override
    public void spread() {
        // Implement spreading behavior for the forest, such as increasing its level or affecting nearby entities
    }

    /**
     * Gets the current level of the forest.
     *
     * @return the forest level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Upgrades the forest, increasing its level.
     */
    @Override
    public void upgrade() {
        this.level++;
        //TODO: Implement upgrade logic to increase the forest's spreading ability or other effects based on the new level
    }
}
