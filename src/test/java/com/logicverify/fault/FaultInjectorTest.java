
package com.logicverify.fault;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class FaultInjectorTest {

    private final FaultInjector injector =
        new FaultInjector();

    @ParameterizedTest
    @CsvSource({
        "STUCK_AT_0, false, false",
        "STUCK_AT_0, true, false",
        "STUCK_AT_1, false, true",
        "STUCK_AT_1, true, true",
        "BIT_FLIP, false, true",
        "BIT_FLIP, true, false"
    })
    void testFaultModels(
            FaultType type,
            boolean normal,
            boolean expected) {

        Fault fault = new Fault("G1", type);

        boolean actual = injector.applyFault(
            "G1", normal, fault
        );

        assertEquals(expected, actual);
    }

    @Test
    void testNonTargetNode() {

        Fault fault = new Fault(
            "G1", FaultType.STUCK_AT_0
        );

        assertTrue(
            injector.applyFault("G2", true, fault)
        );
    }

    @Test
    void testNoFault() {

        assertTrue(
            injector.applyFault("G1", true, null)
        );

        assertFalse(
            injector.applyFault("G1", false, null)
        );
    }

    @Test
    void testInvalidFaultNodeId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Fault("", FaultType.BIT_FLIP)
        );
    }

    @Test
    void testNullFaultNodeId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Fault(null, FaultType.BIT_FLIP)
        );
    }

    @Test
    void testNullFaultType() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Fault("G1", null)
        );
    }
}
