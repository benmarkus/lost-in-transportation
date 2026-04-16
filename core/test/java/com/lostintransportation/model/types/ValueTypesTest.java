package com.lostintransportation.model.types;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValueTypesTest {
    @Test
    void levelGrowsAndCompares() {
        Level a = Level.of(2);
        Level b = Level.of(3);
        a.increase();
        assertEquals(3, a.getCurrent());
        assertTrue(a.isGreaterThanOrEqualTo(b));
        assertEquals(0, a.compareTo(b));
    }

    @Test
    void cappedLevelStopsAtMax() {
        CappedLevel level = new CappedLevel(2);
        level.increase();
        level.increase();
        assertEquals(2, level.getCurrent());
        assertTrue(level.reachedMax());
    }

    @Test
    void cappedLevelEqualityUsesCurrentAndMax() {
        assertEquals(new CappedLevel(4, 2), new CappedLevel(4, 2));
        assertNotEquals(new CappedLevel(4, 2), new CappedLevel(5, 2));
    }

    @Test
    void moneyAmountSupportsBasicMath() {
        MoneyAmount amount = MoneyAmount.of(12).add(MoneyAmount.of(8)).subtract(MoneyAmount.of(5));
        assertEquals(15, amount.toLong());
        assertEquals(30, amount.multiply(2).toLong());
        assertEquals(5, amount.divide(3).toLong());
    }

    @Test
    void moneyAmountChecksSignAndZero() {
        assertTrue(MoneyAmount.zero().isZero());
        assertTrue(MoneyAmount.of(-1).isNegative());
        assertTrue(MoneyAmount.of(6).isGreaterThan(MoneyAmount.of(5)));
        assertTrue(MoneyAmount.of(6).isGreaterThanOrEqual(MoneyAmount.of(6)));
        assertTrue(MoneyAmount.of(4).isLessThan(MoneyAmount.of(5)));
        assertTrue(MoneyAmount.of(4).isLessThanOrEqual(MoneyAmount.of(4)));
        assertFalse(MoneyAmount.of(1).isNegative());
    }
}
