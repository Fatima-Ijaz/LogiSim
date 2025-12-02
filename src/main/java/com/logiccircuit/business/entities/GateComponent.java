package com.logiccircuit.business.entities;

/**
 * Generic gate component that represents common gate types (AND/OR/NOT/...)
 * and contains port information for positioning in the UI.
 *
 * Important fields:
 * - type: gate type enum
 * - inputPorts/outputPorts: lists of {@link Port} instances used for layout
 *
 * Usage: Instantiated by UI/toolbox code; {@link #execute(boolean[])} is
 * used by the simulation engine to compute gate outputs.
 */
public class GateComponent extends Component {
    public enum GateType { AND, OR, NOT, NAND, NOR, XOR, XNOR }

    private GateType type;
    private java.util.List<Port> inputPorts = new java.util.ArrayList<>();
    private java.util.List<Port> outputPorts = new java.util.ArrayList<>();

    public GateComponent(GateType type, double x, double y) {
        super(type.name(), type == GateType.NOT ? 1 : 2, 1);
        this.type = type;
        this.positionX = x;
        this.positionY = y;
    }

    public GateType getType() { return type; }

    public java.util.List<Port> getInputPorts() {
        return inputPorts;
    }

    public java.util.List<Port> getOutputPorts() {
        return outputPorts;
    }

    public void addInputPort(String id, double x, double y) {
        inputPorts.add(new Port(id, x, y));
    }

    public void addOutputPort(String id, double x, double y) {
        outputPorts.add(new Port(id, x, y));
    }

    public static class Port {
        private String id;
        private double x;
        private double y;

        public Port(String id, double x, double y) {
            this.id = id;
            this.x = x;
            this.y = y;
        }

        public String getId() {
            return id;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }
    }

    @Override
    public boolean[] execute(boolean[] inputs) {
        boolean a = inputs.length > 0 && inputs[0];
        boolean b = inputs.length > 1 && inputs[1];
        boolean out = false;
        switch (type) {
            case AND: out = a && b; break;
            case OR: out = a || b; break;
            case NOT: out = !a; break;
            case NAND: out = !(a && b); break;
            case NOR: out = !(a || b); break;
            case XOR: out = a ^ b; break;
            case XNOR: out = !(a ^ b); break;
        }
        return new boolean[]{out};
    }
}



