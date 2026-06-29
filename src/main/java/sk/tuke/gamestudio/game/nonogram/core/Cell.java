package sk.tuke.gamestudio.game.nonogram.core;

public class Cell {
    private final int row;
    private final int col;
    private int color;
    private CellState state;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.color = 0;
        this.state = CellState.EMPTY;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }
    public CellState getState() { return state; }
    public void setState(CellState state) { this.state = state; }
}
