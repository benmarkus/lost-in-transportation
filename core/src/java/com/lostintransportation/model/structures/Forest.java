package com.lostintransportation.model.structures;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.interfaces.Upgradable;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;
import com.lostintransportation.model.types.CappedLevel;

/**
 * Represents a forest in the game.
 * Forests can spread to adjacent tiles and can be upgraded to increase their level.
 */
public final class Forest implements Structure, TickingEntity, Spreadable, Upgradable
{
    private final CappedLevel level;
    /**
     * Constructs a new Forest with level 1.
     */
    public Forest() {
        this.level = new CappedLevel(GameSettings.FOREST_MAX_LEVEL);
    }

    public Forest(int startingLevel) {
        this.level = new CappedLevel(GameSettings.FOREST_MAX_LEVEL, startingLevel);
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }

    /**
     * Updates the forest state for a single time step.
     * Implements time-based behavior such as spreading or growing.
     */
    @Override
    public void grow() {
        if (level.reachedMax()) {
            return;
        }

        double growthChance = switch (level.getCurrent()) {
            case 1 -> GameSettings.FOREST_GROWTH_CHANCE_LEVEL_1;
            case 2 -> GameSettings.FOREST_GROWTH_CHANCE_LEVEL_2;
            case 3 -> GameSettings.FOREST_GROWTH_CHANCE_LEVEL_3;
            default -> 0.0;
        };

        if (Math.random() < growthChance) {
            upgrade();
        }
    }

    @Override
    public void tick() {
        grow();
    }

    /**
     * Spreads the forest to an adjacent tile.
     */
    @Override
    public boolean reachedSpreadThreshold() {
        return reachedGrowthThreshold();
    }

    @Override
    public double spreadChance() {
        return GameSettings.FOREST_SPREAD_CHANCE_AT_MAX_LEVEL;
    }

    @Override
    public Structure spreadResult() {
        return new Forest();
    }

    public boolean reachedGrowthThreshold() {
        return this.level.isGreaterThanOrEqualTo(GameSettings.FOREST_MIN_SPREAD_LEVEL);
    }

    public int getLevel() {
        return level.getCurrent();
    }

    /**
     * Upgrades the forest, increasing its level.
     */
    @Override
    public void upgrade() {
        level.increase();
    }
}
