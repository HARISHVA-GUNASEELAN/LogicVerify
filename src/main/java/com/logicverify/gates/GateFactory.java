
package com.logicverify.gates;

import java.util.Locale;

public final class GateFactory {

    private GateFactory() {
    }

    public static LogicGate createGate(String type) {

        if (type == null || type.isBlank()) {

            throw new IllegalArgumentException(
                "Gate type cannot be empty"
            );
        }

        return switch (
                type.trim().toUpperCase(Locale.ROOT)) {

            case "AND" -> new AndGate();

            case "OR" -> new OrGate();

            case "NOT" -> new NotGate();

            case "NAND" -> new NandGate();

            case "NOR" -> new NorGate();

            case "XOR" -> new XorGate();

            case "XNOR" -> new XnorGate();

            default -> throw new IllegalArgumentException(
                "Unsupported gate type: " + type
            );
        };
    }
}
