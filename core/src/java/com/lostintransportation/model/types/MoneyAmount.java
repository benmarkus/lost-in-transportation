package com.lostintransportation.model.types;

public class MoneyAmount implements Comparable<MoneyAmount>
{
    private final long amount;

    private MoneyAmount(long amount) {
        this.amount = amount;
    }

    public static MoneyAmount of(long amount) {
        return new MoneyAmount(amount);
    }

    public static MoneyAmount zero(){
        return new MoneyAmount(0);
    }

    public MoneyAmount add(MoneyAmount other) {
        return new MoneyAmount(this.amount + other.amount);
    }

    public MoneyAmount subtract(MoneyAmount other) {
        return new MoneyAmount(this.amount - other.amount);
    }

    public MoneyAmount divide(int divisor) {
        return new MoneyAmount(this.amount / divisor);
    }

    @Override
    public int compareTo(MoneyAmount other) {
        return Long.compare(this.amount, other.amount);
    }

    public boolean isGreaterThan(MoneyAmount other) {
        return this.compareTo(other) > 0;
    }

    public boolean isGreaterThanOrEqual(MoneyAmount other) {
        return this.compareTo(other) >= 0;
    }

    public boolean isLessThan(MoneyAmount other) {
        return this.compareTo(other) < 0;
    }

    public boolean isLessThanOrEqual(MoneyAmount other) {
        return this.compareTo(other) <= 0;
    }

    public boolean isZero() {
        return this.amount == 0;
    }

    public boolean isNegative() {
        return this.amount < 0;
    }

    @Override
    public String toString() {
        return String.valueOf(amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MoneyAmount)) return false;
        MoneyAmount that = (MoneyAmount) o;
        return amount == that.amount;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(amount);
    }

}
