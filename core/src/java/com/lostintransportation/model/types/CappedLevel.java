package com.lostintransportation.model.types;

public class CappedLevel extends Level
{
    private final int max;

    public CappedLevel(int max) {
        super(1);
        this.max = max;
    }

    public CappedLevel(int max, int startingValue) {
        super(startingValue);
        this.max = max;
    }

    @Override
    public void increase() {
        if (current < max) {
            current++;
        }
    }

    public boolean reachedMax() {
        return current >= max;
    }
}
