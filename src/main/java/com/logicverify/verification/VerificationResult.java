
package com.logicverify.verification;

import java.util.*;

public class VerificationResult {

    private final TestVector testVector;

    private final Map<String, Boolean> actualOutputs;

    private final List<OutputMismatch> mismatches;

    public VerificationResult(
            TestVector testVector,
            Map<String, Boolean> actualOutputs) {

        if (testVector == null || actualOutputs == null) {
            throw new IllegalArgumentException(
                "Test vector and actual outputs cannot be null"
            );
        }

        if (!testVector.getExpectedOutputs().keySet()
                .equals(actualOutputs.keySet())) {

            throw new IllegalArgumentException(
                "Expected and actual output IDs must match"
            );
        }

        this.testVector = testVector;

        this.actualOutputs = Collections.unmodifiableMap(
            new LinkedHashMap<>(actualOutputs)
        );

        List<OutputMismatch> detectedMismatches =
            new ArrayList<>();

        for (String id :
                testVector.getExpectedOutputs().keySet()) {

            boolean expected =
                testVector.getExpectedOutputs().get(id);

            Boolean actual = this.actualOutputs.get(id);

            if (actual == null) {
                throw new IllegalArgumentException(
                    "Invalid actual output value for: " + id
                );
            }

            if (expected != actual) {

                detectedMismatches.add(
                    new OutputMismatch(id, expected, actual)
                );
            }
        }

        this.mismatches = List.copyOf(detectedMismatches);
    }

    public TestVector getTestVector() {
        return testVector;
    }

    public Map<String, Boolean> getActualOutputs() {
        return actualOutputs;
    }

    public Map<String, Boolean> getExpectedOutputs() {
        return testVector.getExpectedOutputs();
    }

    public List<OutputMismatch> getMismatches() {
        return mismatches;
    }

    public int getMismatchCount() {
        return mismatches.size();
    }

    public boolean isPassed() {
        return mismatches.isEmpty();
    }

    public String getStatus() {
        return isPassed() ? "PASS" : "FAIL";
    }

    @Override
    public String toString() {

        return testVector.getId()
            + " - " + getStatus()
            + " | Mismatches: " + getMismatchCount();
    }
}
