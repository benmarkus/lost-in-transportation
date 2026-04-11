package com.lostintransportation.model.structures;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.interfaces.Upgradable;
import com.lostintransportation.model.interfaces.Structure;
/**
 * Represents a forest in the game.
 * Forests can spread to adjacent tiles and can be upgraded to increase their level.
 */
public class Forest implements Structure, TickingEntity, Spreadable, Upgradable
{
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
        if (isAtMaxLevel()) {
            return;
        }

        double growthChance = switch (level) {
            case 1 -> GameSettings.FOREST_GROWTH_CHANCE_LEVEL_1;
            case 2 -> GameSettings.FOREST_GROWTH_CHANCE_LEVEL_2;
            case 3 -> GameSettings.FOREST_GROWTH_CHANCE_LEVEL_3;
            default -> 0.0;
        };

        if (Math.random() < growthChance) {
            upgrade();
        }
    }

    /**
     * Spreads the forest to an adjacent tile.
     */
    @Override
    public boolean spread() {
        if (level < GameSettings.FOREST_MIN_SPREAD_LEVEL) {
            return false;
        }

        return Math.random() < GameSettings.FOREST_SPREAD_CHANCE_AT_MAX_LEVEL;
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
     * Indicates whether this forest has reached the maximum spread-capable level.
     *
     * @return true if level is 4
     */
    public boolean isAtMaxLevel() {
        return level >= GameSettings.FOREST_MAX_LEVEL;
    }

    /**
     * Upgrades the forest, increasing its level.
     */
    @Override
    public void upgrade() {
        if (this.level < GameSettings.FOREST_MAX_LEVEL) {
            this.level++;
        }
    }
}
