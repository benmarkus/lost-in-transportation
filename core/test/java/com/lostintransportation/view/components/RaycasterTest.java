package com.lostintransportation.view.components;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

class RaycasterTest
{
    @Test
    void insideDiamondTrueCases() {
        assertTrue(invokeIsInsideDiamond(0f, 0f, 45, 22));
        assertTrue(invokeIsInsideDiamond(45f, 0f, 45, 22));
        assertTrue(invokeIsInsideDiamond(0f, 22f, 45, 22));
        assertTrue(invokeIsInsideDiamond(22.5f, 11f, 45, 22));
    }

    @Test
    void insideDiamondFalseCases() {
        assertFalse(invokeIsInsideDiamond(46f, 0f, 45, 22));
        assertFalse(invokeIsInsideDiamond(0f, 23f, 45, 22));
        assertFalse(invokeIsInsideDiamond(30f, 12f, 45, 22));
    }

    @Test
    void hitsTileCenterOffset() {
        assertTrue(invokeHitsTile(100f, 100f, 100f, 100f, 45, 22));
        assertFalse(invokeHitsTile(160f, 100f, 100f, 100f, 45, 22));
    }

    private static boolean invokeIsInsideDiamond(float localX, float localY, int halfW, int halfH) {
        try {
            Method method = Raycaster.class.getDeclaredMethod("isInsideDiamond", float.class, float.class, int.class, int.class);
            method.setAccessible(true);
            return (boolean) method.invoke(null, localX, localY, halfW, halfH);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to invoke isInsideDiamond via reflection", e);
        }
    }

    private static boolean invokeHitsTile(float wx, float wy, float cx, float cy, int halfW, int halfH) {
        try {
            Method method = Raycaster.class.getDeclaredMethod("hitsTile", float.class, float.class, float.class, float.class, int.class, int.class);
            method.setAccessible(true);
            return (boolean) method.invoke(null, wx, wy, cx, cy, halfW, halfH);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to invoke hitsTile via reflection", e);
        }
    }
}
