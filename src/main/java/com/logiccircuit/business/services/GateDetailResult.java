package com.logiccircuit.business.services;

import java.util.List;

/**
 * Result container representing a detailed analysis for a single gate.
 * Contains the input labels affecting the gate, the truth table rows (each
 * row contains input bits followed by the gate's output), and a derived
 * boolean expression (sum-of-products) describing the gate behavior.
 */
public class GateDetailResult {
    private List<String> inputLabels;
    private List<boolean[]> rows; // each row: input bits followed by output bit at end
    private String expression;

    /**
     * Constructs the result container.
     *
     * @param inputLabels labels assigned to input switches
     * @param rows truth table rows where the last column is the gate output
     * @param expression derived boolean expression for the gate
     */
    public GateDetailResult(List<String> inputLabels, List<boolean[]> rows, String expression) {
        this.inputLabels = inputLabels;
        this.rows = rows;
        this.expression = expression;
    }

    /**
     * Returns the input labels used in the analysis.
     *
     * @return list of input labels
     */
    public List<String> getInputLabels() {
        return inputLabels;
    }

    /**
     * Returns the truth table rows computed for the gate.
     *
     * @return list of boolean arrays representing rows
     */
    public List<boolean[]> getRows() {
        return rows;
    }

    /**
     * Returns the derived boolean expression describing the gate output.
     *
     * @return expression string (sum-of-products or similar)
     */
    public String getExpression() {
        return expression;
    }
}



