package sk.tuke.gamestudio.game.nonogram.core;

import java.util.Stack;

public class Board {
    private final int rows;
    public final int errors;
    private final int cols;
    private final Cell[][] cells;
    private final Hint[] rowHints;
    private final Hint[] colHints;
    private final boolean[] rowSatisfied;
    private final Stack<int[]> history;
    private int moveCount;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.errors = 0;
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = new Cell(r, c);
            }
        }
        this.rowHints = new Hint[rows];
        this.colHints = new Hint[cols];
        this.rowSatisfied = new boolean[rows];
        this.history = new Stack<>();
        this.moveCount = 0;
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    
    public Cell getCell(int r, int c) { 
        return cells[r][c]; 
    }

    public boolean isSolved() {
        // Check rows
        for (int r = 0; r < rows; r++) {
            if (rowHints[r] == null || !rowHints[r].isSatisfied(cells[r])) {
                return false;
            }
        }
        // Check columns
        for (int c = 0; c < cols; c++) {
            Cell[] col = new Cell[rows];
            for (int r = 0; r < rows; r++) {
                col[r] = cells[r][c];
            }
            if (colHints[c] == null || !colHints[c].isSatisfied(col)) {
                return false;
            }
        }
        return true;
    }

    public void toggleCell(int r, int c) {
        Cell cell = cells[r][c];
        moveCount++;

        switch (cell.getState()) {
            case EMPTY:
                cell.setState(CellState.MARKED);
                break;
            case MARKED:
                cell.setState(CellState.EMPTY);
                break;
            case CORRECT:
                cell.setState(CellState.EMPTY);
                break;
        }
    }

    public Hint[] getRowHints() { return rowHints; }
    public Hint[] getColHints() { return colHints; }

    public int getErrors(){
        int count = 0;
        for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (cells[r][c].getState() == CellState.MARKED) {
                        count++;
                    }
                }
        }
        return count;
    }
    
    public void setRowHint(int index, Hint hint) { rowHints[index] = hint; }
    public void setColHint(int index, Hint hint) { colHints[index] = hint; }

    public void autoConfirmLines() {
        boolean[] rowsDone = new boolean[rows];
        boolean[] colsDone = new boolean[cols];

        // 1. Gather information
        for (int r = 0; r < rows; r++) {
            rowsDone[r] = rowHints[r] != null && rowHints[r].isSatisfied(cells[r]);
        }

        for (int c = 0; c < cols; c++) {
            Cell[] column = new Cell[rows];
            for (int r = 0; r < rows; r++) column[r] = cells[r][c];
            colsDone[c] = colHints[c] != null && colHints[c].isSatisfied(column);
        }

        // 2. Apply visual state
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = cells[r][c];

                // If BOTH row and coll are solved
                if (rowsDone[r] && colsDone[c]) {
                    if (cell.getState() == CellState.MARKED) {
                        cell.setState(CellState.CORRECT);
                        cell.setColor(1); // Твой цвет для решенных
                    }
                } else {
                    if (cell.getState() == CellState.CORRECT) {
                        cell.setState(CellState.MARKED);
                        cell.setColor(0); // Обычный цвет
                    }
                }
            }
        }
    }

    public void addToHistory(int row, int col) {
        history.push(new int[]{row, col});
    }

    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }
        int[] lastMove = history.pop();
        toggleCell(lastMove[0], lastMove[1]);
        autoConfirmLines();
        return true;
    }

    public int getMoveCount() {
        return moveCount;
    }
}
