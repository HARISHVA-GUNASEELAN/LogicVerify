
package com.logicverify.gates;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LogicGateTest {

    @ParameterizedTest
    @CsvSource({
        "false, false, false, false, true, true, false, true",
        "false, true,  false, true,  true, false, true, false",
        "true,  false, false, true,  true, false, true, false",
        "true,  true,  true,  true,  false, false, false, true"
    })
    void testBinaryGates(
            boolean a,
            boolean b,
            boolean andExpected,
            boolean orExpected,
            boolean nandExpected,
            boolean norExpected,
            boolean xorExpected,
            boolean xnorExpected) {

        assertAll(
            () -> assertEquals(andExpected,
                new AndGate().evaluate(a, b), "AND failed"),

            () -> assertEquals(orExpected,
                new OrGate().evaluate(a, b), "OR failed"),

            () -> assertEquals(nandExpected,
                new NandGate().evaluate(a, b), "NAND failed"),

            () -> assertEquals(norExpected,
                new NorGate().evaluate(a, b), "NOR failed"),

            () -> assertEquals(xorExpected,
                new XorGate().evaluate(a, b), "XOR failed"),

            () -> assertEquals(xnorExpected,
                new XnorGate().evaluate(a, b), "XNOR failed")
        );
    }

    @ParameterizedTest
    @CsvSource({
        "false, true",
        "true, false"
    })
    void testNotGate(boolean input, boolean expected) {
        assertEquals(expected, new NotGate().evaluate(input));
    }

    static Stream<Arguments> gateProvider() {
        return Stream.of(
            Arguments.of(new AndGate()),
            Arguments.of(new OrGate()),
            Arguments.of(new NotGate()),
            Arguments.of(new NandGate()),
            Arguments.of(new NorGate()),
            Arguments.of(new XorGate()),
            Arguments.of(new XnorGate())
        );
    }

    @ParameterizedTest
    @MethodSource("gateProvider")
    void testInvalidInputs(LogicGate gate) {

        assertAll(
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gate.evaluate()
            ),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gate.evaluate(true, false, true)
            ),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gate.evaluate((boolean[]) null)
            )
        );
    }
}
