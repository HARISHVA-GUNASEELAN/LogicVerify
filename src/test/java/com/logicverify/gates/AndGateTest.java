
package com.logicverify.gates;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AndGateTest {

    private final LogicGate gate = new AndGate();

    @Test
    void testBothInputsLow() {
        assertFalse(gate.evaluate(false, false));
    }

    @Test
    void testFirstInputLow() {
        assertFalse(gate.evaluate(false, true));
    }

    @Test
    void testSecondInputLow() {
        assertFalse(gate.evaluate(true, false));
    }

    @Test
    void testBothInputsHigh() {
        assertTrue(gate.evaluate(true, true));
    }

    @Test
    void testInvalidInputCount() {
        assertThrows(
            IllegalArgumentException.class,
            () -> gate.evaluate(true)
        );
    }
}
