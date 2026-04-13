package com.lostintransportation.model.types;

import java.io.Serializable;

public class Level implements Serializable, Comparable<Level>
{
    protected int current;

    public static Level of(int value) {
        return new Level(value);
    }

    public Level(int value) {
        this.current = value;
    }

    public void increase() {
        if (current < Integer.MAX_VALUE) {
            current++;
        }
    }

    public int getCurrent() {
        return current;
    }

    public boolean isGreaterThanOrEqualTo(Level other) {
        return this.compareTo(other) >= 0;
    }

    @Override
    public int compareTo(Level other) {
        return Integer.compare(this.current, other.current);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Level)) return false;
        return this.current == ((Level) obj).current;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(current);
    }

}
