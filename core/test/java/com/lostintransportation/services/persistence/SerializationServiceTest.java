package com.lostintransportation.services.persistence;

import org.junit.jupiter.api.Test;

import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

class SerializationServiceTest {

    @Test
    void graphContainsGameState() {
        assertTrue(
            SerializationService.GRAPH_CLASSES.contains(com.lostintransportation.model.GameState.class)
        );
    }

    @Test
    void graphContainsRoadVehiclePairByName() {
        boolean hasVehiclePair = SerializationService.GRAPH_CLASSES.stream()
            .anyMatch(cls -> cls.getName().equals("com.lostintransportation.model.structures.Road$VehiclePair"));

        assertTrue(hasVehiclePair);
    }

    @Test
    void allRegisteredClassesImplementSerializable() {
        for (Class<? extends Serializable> cls : SerializationService.GRAPH_CLASSES) {
            assertTrue(
                Serializable.class.isAssignableFrom(cls),
                cls.getName() + " is registered but does not implement Serializable"
            );
        }
    }

    @Test
    void allRegisteredClassesHaveObjectStreamDescriptor() {
        for (Class<? extends Serializable> cls : SerializationService.GRAPH_CLASSES) {
            assertNotNull(
                ObjectStreamClass.lookup(cls),
                cls.getName() + " has no ObjectStreamClass descriptor"
            );
        }
    }

    @Test
    void fingerprintIsDeterministic() {
        long first = SerializationService.computeGraphFingerprint();
        long second = SerializationService.computeGraphFingerprint();
        assertEquals(first, second);
    }

    @Test
    void fingerprintIsNonZero() {
        assertNotEquals(0L, SerializationService.computeGraphFingerprint());
    }

    @Test
    void constructorThrows() throws Exception {
        Constructor<SerializationService> ctor = SerializationService.class.getDeclaredConstructor();
        ctor.setAccessible(true);

        Exception ex = assertThrows(Exception.class, ctor::newInstance);
        assertNotNull(ex.getCause());
        assertInstanceOf(IllegalStateException.class, ex.getCause());
    }
}
