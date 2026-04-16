package com.lostintransportation.model.structures;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ForestTest {
    @Test
    void defaultLevelIsOne() {
        assertEquals(1, new Forest().getLevel());
    }
}
