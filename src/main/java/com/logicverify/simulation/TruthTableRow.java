
package com.logicverify.simulation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class TruthTableRow {

    private final Map<String, Boolean> inputs;
    private final Map<String, Boolean> outputs;

    public TruthTableRow(
            Map<String, Boolean> inputs,
            Map<String, Boolean> outputs) {

        this.inputs = Collections.unmodifiableMap(
            new LinkedHashMap<>(inputs)
        );

        this.outputs = Collections.unmodifiableMap(
            new LinkedHashMap<>(outputs)
        );
    }

    public Map<String, Boolean> getInputs() {
        return inputs;
    }

    public Map<String, Boolean> getOutputs() {
        return outputs;
    }

    @Override
    public String toString() {
        return inputs + " -> " + outputs;
    }
}
