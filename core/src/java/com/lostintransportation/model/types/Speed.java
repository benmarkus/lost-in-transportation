package com.lostintransportation.model.types;

import java.io.Serializable;

public final class Speed implements Comparable<Speed>, Serializable
{
    private final int value;

    private Speed(int value) {
        if (value < 0) throw new IllegalArgumentException("Speed cannot be negative");
        this.value = value;
    }

    public static Speed of(int value) {
        return new Speed(value);
    }

    /**
     * Returns a new Speed increased by {@code increment}.
     */
    public Speed add(int increment) {
        return new Speed(this.value + increment);
    }

    /**
     * Raw speed value, for use in movement arithmetic.
     */
    public int getValue() {
        return value;
    }

    public boolean isZero() {
        return value == 0;
    }

    @Override
    public int compareTo(Speed other) {
        return Integer.compare(this.value, other.value);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Speed)) return false;
        return this.value == ((Speed) obj).value;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
