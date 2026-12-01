package com.logicverify.gates;

public class OrGate implements LogicGate {

    @Override
    public boolean evaluate(boolean... inputs) {
        if (inputs == null || inputs.length != getInputCount()) {
            throw new IllegalArgumentException(
                "OR gate requires exactly 2 inputs"
            );
        }

        return inputs[0] || inputs[1];
    }

    @Override
    public int getInputCount() {
        return 2;
    }

    @Override
    public String getName() {
        return "OR";
    }
}
