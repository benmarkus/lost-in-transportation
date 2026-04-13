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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CappedLevel)) return false;
        CappedLevel other = (CappedLevel) obj;
        return this.current == other.current && this.max == other.max;
    }

    @Override
    public int hashCode() {
        return 31 * Integer.hashCode(current) + Integer.hashCode(max);
    }
}
