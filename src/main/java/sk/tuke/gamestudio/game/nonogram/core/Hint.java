package sk.tuke.gamestudio.game.nonogram.core;

public class Hint {
    private final int[] values;
    private final int[] colors;

    public Hint(int[] values, int[] colors) {
        this.values = values;
        this.colors = colors;
    }

    public int[] getValues() { return values; }
    public int[] getColors() { return colors; }
    
    public boolean isSatisfied(Cell[] line) {
        java.util.List<Integer> blocks = new java.util.ArrayList<>();
        int currentLength = 0;
        for (Cell cell : line) {
            if (cell == null) continue; // Skip null cells
            if (cell.getState() == CellState.CORRECT || cell.getState() == CellState.MARKED) {
                currentLength++;
            } else {
                if (currentLength > 0) {
                    blocks.add(currentLength);
                    currentLength = 0;
                }
            }
        }
        if (currentLength > 0) {
            blocks.add(currentLength);
        }
        if (blocks.size() != values.length) return false;
        for (int i = 0; i < values.length; i++) {
            if (blocks.get(i) != values[i]) return false;
        }
        return true;
    }
}
