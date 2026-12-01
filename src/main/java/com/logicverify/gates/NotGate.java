package com.logicverify.gates;

public class NotGate implements LogicGate {

    @Override
    public boolean evaluate(boolean... inputs) {
        if (inputs == null || inputs.length != getInputCount()) {
            throw new IllegalArgumentException(
                "NOT gate requires exactly 1 input"
            );
        }

        return !inputs[0];
    }

    @Override
    public int getInputCount() {
        return 1;
    }

    @Override
    public String getName() {
        return "NOT";
    }
}
