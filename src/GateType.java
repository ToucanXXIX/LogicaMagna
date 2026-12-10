public enum GateType {
    AND (3, 3, new int[][]{{0, 0},{0, 2}}, new int[][]{{2, 1}}),
    NAND(3, 3, new int[][]{{0, 0},{0, 2}}, new int[][]{{2, 1}}),
    OR  (3, 3, new int[][]{{0, 0},{0, 2}}, new int[][]{{2, 1}}),
    NOR (3, 3, new int[][]{{0, 0},{0, 2}}, new int[][]{{2, 1}}),
    XOR (3, 3, new int[][]{{0, 0},{0, 2}}, new int[][]{{2, 1}}),
    NOT (2, 1, new int[][]{{0, 0}}, new int[][]{{1, 0}});

    public final int width;
    public final int height;
    public final int[][] inPins;
    public final int[][] outPins;

    GateType(int width, int height, int[][] inPins, int[][] outPins) {
        this.width = width;
        this.height = height;
        this.inPins = inPins;
        this.outPins = outPins;
    }

    public boolean eval(boolean[] inputs) {
        return switch (this) {
            case AND -> inputs[0] && inputs[1];
            case NAND -> !(inputs[0] && inputs[1]);
            case OR -> inputs[0] || inputs[1];
            case NOR -> !(inputs[0] || inputs[1]);
            case XOR -> inputs[0] ^ inputs[1];
            case NOT -> !inputs[0];
        };
    }
}
