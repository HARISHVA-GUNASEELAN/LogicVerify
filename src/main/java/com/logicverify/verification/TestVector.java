
package com.logicverify.verification;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class TestVector {

    private final String id;

    private final Map<String, Boolean> inputs;

    private final Map<String, Boolean> expectedOutputs;

    public TestVector(
            String id,
            Map<String, Boolean> inputs,
            Map<String, Boolean> expectedOutputs) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                "Test vector ID cannot be empty"
            );
        }

        validateValues(inputs, "Inputs");

        validateValues(expectedOutputs, "Expected outputs");

        this.id = id;

        this.inputs = Collections.unmodifiableMap(
            new LinkedHashMap<>(inputs)
        );

        this.expectedOutputs = Collections.unmodifiableMap(
            new LinkedHashMap<>(expectedOutputs)
        );
    }

    private void validateValues(
            Map<String, Boolean> values,
            String name) {

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException(
                name + " cannot be empty"
            );
        }

        for (Map.Entry<String, Boolean> entry :
                values.entrySet()) {

            if (entry.getKey() == null ||
                    entry.getKey().isBlank() ||
                    entry.getValue() == null) {

                throw new IllegalArgumentException(
                    name + " contains invalid values"
                );
            }
        }
    }

    public String getId() {
        return id;
    }

    public Map<String, Boolean> getInputs() {
        return inputs;
    }

    public Map<String, Boolean> getExpectedOutputs() {
        return expectedOutputs;
    }

    @Override
    public String toString() {

        return id + ": " + inputs
            + " -> Expected: " + expectedOutputs;
    }
}
