package com.logicverify.gates;

public interface LogicGate {

    boolean evaluate(boolean... inputs);

    int getInputCount();

    String getName();
}
