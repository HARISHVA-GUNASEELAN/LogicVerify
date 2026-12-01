
package com.logicverify.verification;

public class OutputMismatch {

    private final String outputId;

    private final boolean expected;

    private final boolean actual;

    public OutputMismatch(
            String outputId,
            boolean expected,
            boolean actual) {

        if (outputId == null || outputId.isBlank()) {
            throw new IllegalArgumentException(
                "Output ID cannot be empty"
            );
        }

        if (expected == actual) {
            throw new IllegalArgumentException(
                "Expected and actual values must differ"
            );
        }

        this.outputId = outputId;
        this.expected = expected;
        this.actual = actual;
    }

    public String getOutputId() {
        return outputId;
    }

    public boolean getExpected() {
        return expected;
    }

    public boolean getActual() {
        return actual;
    }

    @Override
    public String toString() {

        return outputId
            + ": Expected = " + (expected ? 1 : 0)
            + ", Actual = " + (actual ? 1 : 0);
    }
}
