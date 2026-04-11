package com.lostintransportation.model.types;

public class Level implements java.io.Serializable
{
    private final int maxAmount;
    private int current;

    public Level(int maxAmount, int startingAmount) {
        this.maxAmount = maxAmount;
        this.current = startingAmount;
    }

    public Level(int maxAmount) {
        this.maxAmount = maxAmount;
        this.current = 1;
    }

    public void increase() {
        if (current < maxAmount) {
            current++;
        }
    }

    public boolean reachedMax() {
        return current == maxAmount;
    }

    public int getCurrent() {
        return current;
    }
}
