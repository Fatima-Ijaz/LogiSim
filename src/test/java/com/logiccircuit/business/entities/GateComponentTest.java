package com.logiccircuit.business.entities;

import com.logiccircuit.business.entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for GateComponent (AND, OR, NOT, NAND, NOR, XOR, XNOR gates)
 */
public class GateComponentTest {
    private GateComponent andGate;
    private GateComponent orGate;
    private GateComponent notGate;
    private GateComponent nandGate;
    private GateComponent norGate;
    private GateComponent xorGate;
    private GateComponent xnorGate;

    @BeforeEach
    public void setUp() {
        andGate = new GateComponent(GateComponent.GateType.AND, 0, 0);
        orGate = new GateComponent(GateComponent.GateType.OR, 0, 0);
        notGate = new GateComponent(GateComponent.GateType.NOT, 0, 0);
        nandGate = new GateComponent(GateComponent.GateType.NAND, 0, 0);
        norGate = new GateComponent(GateComponent.GateType.NOR, 0, 0);
        xorGate = new GateComponent(GateComponent.GateType.XOR, 0, 0);
        xnorGate = new GateComponent(GateComponent.GateType.XNOR, 0, 0);
    }

    // ============ AND Gate Tests ============
    @Test
    public void testANDGateFalseAndFalse() {
        boolean[] inputs = {false, false};
        boolean[] output = andGate.execute(inputs);
        assertFalse(output[0], "AND(false, false) should be false");
    }

    @Test
    public void testANDGateFalseAndTrue() {
        boolean[] inputs = {false, true};
        boolean[] output = andGate.execute(inputs);
        assertFalse(output[0], "AND(false, true) should be false");
    }

    @Test
    public void testANDGateTrueAndFalse() {
        boolean[] inputs = {true, false};
        boolean[] output = andGate.execute(inputs);
        assertFalse(output[0], "AND(true, false) should be false");
    }

    @Test
    public void testANDGateTrueAndTrue() {
        boolean[] inputs = {true, true};
        boolean[] output = andGate.execute(inputs);
        assertTrue(output[0], "AND(true, true) should be true");
    }

    // ============ OR Gate Tests ============
    @Test
    public void testORGateFalseOrFalse() {
        boolean[] inputs = {false, false};
        boolean[] output = orGate.execute(inputs);
        assertFalse(output[0], "OR(false, false) should be false");
    }

    @Test
    public void testORGateFalseOrTrue() {
        boolean[] inputs = {false, true};
        boolean[] output = orGate.execute(inputs);
        assertTrue(output[0], "OR(false, true) should be true");
    }

    @Test
    public void testORGateTrueOrFalse() {
        boolean[] inputs = {true, false};
        boolean[] output = orGate.execute(inputs);
        assertTrue(output[0], "OR(true, false) should be true");
    }

    @Test
    public void testORGateTrueOrTrue() {
        boolean[] inputs = {true, true};
        boolean[] output = orGate.execute(inputs);
        assertTrue(output[0], "OR(true, true) should be true");
    }

    // ============ NOT Gate Tests ============
    @Test
    public void testNOTGateWithFalse() {
        boolean[] inputs = {false};
        boolean[] output = notGate.execute(inputs);
        assertTrue(output[0], "NOT(false) should be true");
    }

    @Test
    public void testNOTGateWithTrue() {
        boolean[] inputs = {true};
        boolean[] output = notGate.execute(inputs);
        assertFalse(output[0], "NOT(true) should be false");
    }

    @Test
    public void testNOTGateInputCount() {
        assertEquals(1, notGate.getInputCount(), "NOT gate should have 1 input");
    }

    // ============ NAND Gate Tests ============
    @Test
    public void testNANDGateFalseAndFalse() {
        boolean[] inputs = {false, false};
        boolean[] output = nandGate.execute(inputs);
        assertTrue(output[0], "NAND(false, false) should be true");
    }

    @Test
    public void testNANDGateFalseAndTrue() {
        boolean[] inputs = {false, true};
        boolean[] output = nandGate.execute(inputs);
        assertTrue(output[0], "NAND(false, true) should be true");
    }

    @Test
    public void testNANDGateTrueAndTrue() {
        boolean[] inputs = {true, true};
        boolean[] output = nandGate.execute(inputs);
        assertFalse(output[0], "NAND(true, true) should be false");
    }

    // ============ NOR Gate Tests ============
    @Test
    public void testNORGateFalseNorFalse() {
        boolean[] inputs = {false, false};
        boolean[] output = norGate.execute(inputs);
        assertTrue(output[0], "NOR(false, false) should be true");
    }

    @Test
    public void testNORGateFalseNorTrue() {
        boolean[] inputs = {false, true};
        boolean[] output = norGate.execute(inputs);
        assertFalse(output[0], "NOR(false, true) should be false");
    }

    @Test
    public void testNORGateTrueNorTrue() {
        boolean[] inputs = {true, true};
        boolean[] output = norGate.execute(inputs);
        assertFalse(output[0], "NOR(true, true) should be false");
    }

    // ============ XOR Gate Tests ============
    @Test
    public void testXORGateFalseXorFalse() {
        boolean[] inputs = {false, false};
        boolean[] output = xorGate.execute(inputs);
        assertFalse(output[0], "XOR(false, false) should be false");
    }

    @Test
    public void testXORGateFalseXorTrue() {
        boolean[] inputs = {false, true};
        boolean[] output = xorGate.execute(inputs);
        assertTrue(output[0], "XOR(false, true) should be true");
    }

    @Test
    public void testXORGateTrueXorFalse() {
        boolean[] inputs = {true, false};
        boolean[] output = xorGate.execute(inputs);
        assertTrue(output[0], "XOR(true, false) should be true");
    }

    @Test
    public void testXORGateTrueXorTrue() {
        boolean[] inputs = {true, true};
        boolean[] output = xorGate.execute(inputs);
        assertFalse(output[0], "XOR(true, true) should be false");
    }

    // ============ XNOR Gate Tests ============
    @Test
    public void testXNORGateFalseXnorFalse() {
        boolean[] inputs = {false, false};
        boolean[] output = xnorGate.execute(inputs);
        assertTrue(output[0], "XNOR(false, false) should be true");
    }

    @Test
    public void testXNORGateFalseXnorTrue() {
        boolean[] inputs = {false, true};
        boolean[] output = xnorGate.execute(inputs);
        assertFalse(output[0], "XNOR(false, true) should be false");
    }

    @Test
    public void testXNORGateTrueXnorTrue() {
        boolean[] inputs = {true, true};
        boolean[] output = xnorGate.execute(inputs);
        assertTrue(output[0], "XNOR(true, true) should be true");
    }

    // ============ Common Gate Tests ============
    @Test
    public void testGateType() {
        assertEquals(GateComponent.GateType.AND, andGate.getType());
        assertEquals(GateComponent.GateType.OR, orGate.getType());
        assertEquals(GateComponent.GateType.NOT, notGate.getType());
        assertEquals(GateComponent.GateType.NAND, nandGate.getType());
        assertEquals(GateComponent.GateType.NOR, norGate.getType());
        assertEquals(GateComponent.GateType.XOR, xorGate.getType());
        assertEquals(GateComponent.GateType.XNOR, xnorGate.getType());
    }

    @Test
    public void testGateInputCountsExceptNOT() {
        assertEquals(2, andGate.getInputCount(), "AND gate should have 2 inputs");
        assertEquals(2, orGate.getInputCount(), "OR gate should have 2 inputs");
        assertEquals(2, nandGate.getInputCount(), "NAND gate should have 2 inputs");
        assertEquals(2, norGate.getInputCount(), "NOR gate should have 2 inputs");
        assertEquals(2, xorGate.getInputCount(), "XOR gate should have 2 inputs");
        assertEquals(2, xnorGate.getInputCount(), "XNOR gate should have 2 inputs");
    }

    @Test
    public void testGateOutputCount() {
        assertEquals(1, andGate.getOutputCount());
        assertEquals(1, orGate.getOutputCount());
        assertEquals(1, notGate.getOutputCount());
        assertEquals(1, nandGate.getOutputCount());
        assertEquals(1, norGate.getOutputCount());
        assertEquals(1, xorGate.getOutputCount());
        assertEquals(1, xnorGate.getOutputCount());
    }

    @Test
    public void testGatePosition() {
        GateComponent gate = new GateComponent(GateComponent.GateType.AND, 50.0, 100.0);
        assertEquals(50.0, gate.getPositionX());
        assertEquals(100.0, gate.getPositionY());
    }

    @Test
    public void testGateIdGeneration() {
        GateComponent gate1 = new GateComponent(GateComponent.GateType.AND, 0, 0);
        GateComponent gate2 = new GateComponent(GateComponent.GateType.AND, 0, 0);
        assertNotNull(gate1.getId());
        assertNotNull(gate2.getId());
        assertNotEquals(gate1.getId(), gate2.getId(), "Different gates should have different IDs");
    }

    @Test
    public void testGateAddPorts() {
        GateComponent gate = new GateComponent(GateComponent.GateType.AND, 0, 0);
        gate.addInputPort("in1", 10.0, 20.0);
        gate.addInputPort("in2", 10.0, 30.0);
        gate.addOutputPort("out1", 50.0, 25.0);

        assertEquals(2, gate.getInputPorts().size(), "Should have 2 input ports");
        assertEquals(1, gate.getOutputPorts().size(), "Should have 1 output port");
    }

    @Test
    public void testGatePortCoordinates() {
        GateComponent gate = new GateComponent(GateComponent.GateType.OR, 0, 0);
        gate.addInputPort("in1", 15.0, 25.0);
        gate.addOutputPort("out1", 60.0, 30.0);

        GateComponent.Port inputPort = gate.getInputPorts().get(0);
        GateComponent.Port outputPort = gate.getOutputPorts().get(0);

        assertEquals(15.0, inputPort.getX());
        assertEquals(25.0, inputPort.getY());
        assertEquals(60.0, outputPort.getX());
        assertEquals(30.0, outputPort.getY());
    }

    @Test
    public void testGateNameAssignment() {
        andGate.setName("ANDLogic");
        assertEquals("ANDLogic", andGate.getName());
    }

    @Test
    public void testGateWithMinimalInputs() {
        // Test with missing input should handle gracefully
        boolean[] singleInput = {true};
        boolean[] output = andGate.execute(singleInput);
        assertNotNull(output, "Gate should handle input array gracefully");
        assertEquals(1, output.length);
    }

    @Test
    public void testGateWithEmptyInputs() {
        // Test with empty inputs
        boolean[] emptyInputs = {};
        boolean[] output = andGate.execute(emptyInputs);
        assertNotNull(output);
        assertEquals(1, output.length);
    }
}



