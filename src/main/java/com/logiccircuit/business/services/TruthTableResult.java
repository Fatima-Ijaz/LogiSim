package com.logiccircuit.business.services;

import java.util.List;
import java.util.Map;

/**
 * Container holding a detailed truth table analysis result. Includes labels for
 * input switches, intermediate gates and outputs, the computed rows, symbolic
 * expressions for intermediate/output components and a mapping from labels to
 * component names.
 */
public class TruthTableResult {
    private final List<String> inputLabels;
    private final List<String> intermediateLabels;
    private final List<String> outputLabels;
    private final List<boolean[]> rows;
    private final Map<String, String> expressions; // label -> boolean expression
    private final Map<String, String> labelMap; // label -> component name

    /**
     * Constructs a truth table result container.
     *
     * @param inputLabels labels assigned to input switches
     * @param intermediateLabels labels assigned to intermediate gates
     * @param outputLabels labels assigned to outputs (LEDs)
     * @param rows computed truth table rows
     * @param expressions symbolic boolean expressions keyed by label
     * @param labelMap label -> component name mapping for display
     */
    public TruthTableResult(List<String> inputLabels, List<String> intermediateLabels,
            List<String> outputLabels, List<boolean[]> rows,
            Map<String, String> expressions, Map<String, String> labelMap) {
        this.inputLabels = inputLabels;
        this.intermediateLabels = intermediateLabels;
        this.outputLabels = outputLabels;
        this.rows = rows;
        this.expressions = expressions;
        this.labelMap = labelMap;
    }

    /**
     * @return labels assigned to inputs
     */
    public List<String> getInputLabels() {
        return inputLabels;
    }

    /**
     * @return labels assigned to intermediate gates
     */
    public List<String> getIntermediateLabels() {
        return intermediateLabels;
    }

    /**
     * @return labels assigned to outputs
     */
    public List<String> getOutputLabels() {
        return outputLabels;
    }

    /**
     * @return computed rows for the truth table
     */
    public List<boolean[]> getRows() {
        return rows;
    }

    /**
     * @return symbolic expressions keyed by label
     */
    public Map<String, String> getExpressions() {
        return expressions;
    }

    /**
     * @return mapping from label to component display name
     */
    public Map<String, String> getLabelMap() {
        return labelMap;
    }
}



