package sk.tuke.gamestudio.game.Nonogram;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.game.nonogram.core.*;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        // Setup 3x3 board for testing
        board = new Board(3, 3);

        // Set simple hints: each row and col has one block of size 1
        board.setRowHint(0, new Hint(new int[]{1}, new int[]{1}));
        board.setRowHint(1, new Hint(new int[]{3}, new int[]{1}));
        board.setRowHint(2, new Hint(new int[]{1}, new int[]{1}));

        board.setColHint(0, new Hint(new int[]{1}, new int[]{1}));
        board.setColHint(1, new Hint(new int[]{3}, new int[]{1}));
        board.setColHint(2, new Hint(new int[]{1}, new int[]{1}));
    }

    @Test
    void testToggleCellEmptyToMarked() {
        Cell cell = board.getCell(0, 0);
        assertEquals(CellState.EMPTY, cell.getState());

        board.toggleCell(0, 0);
        assertEquals(CellState.MARKED, cell.getState());
    }

    @Test
    void testToggleCellMarkedToEmpty() {
        board.toggleCell(0, 0);
        Cell cell = board.getCell(0, 0);
        assertEquals(CellState.MARKED, cell.getState());

        board.toggleCell(0, 0);
        assertEquals(CellState.EMPTY, cell.getState());
    }

    @Test
    void testToggleCellCorrectToEmpty() {
        Cell cell = board.getCell(0, 0);
        cell.setState(CellState.CORRECT);
        assertEquals(CellState.CORRECT, cell.getState());

        board.toggleCell(0, 0);
        assertEquals(CellState.EMPTY, cell.getState());
    }

    @Test
    void testAutoConfirmSimpleRow() {
        board.toggleCell(1, 0);
        board.toggleCell(1, 1);
        board.toggleCell(1, 2);

        board.autoConfirmLines();

        assertEquals(CellState.CORRECT, board.getCell(1, 0).getState());
        assertEquals(CellState.MARKED, board.getCell(1, 1).getState());
        assertEquals(CellState.CORRECT, board.getCell(1, 2).getState());
    }

    @Test
    void testAutoConfirmPartialRow() {
        // Mark only 2 cells in row 1 (should be [3] but we only have [2])
        board.toggleCell(1, 0);
        board.toggleCell(1, 1);

        board.autoConfirmLines();

        // Should remain MARKED because hint not satisfied
        assertEquals(CellState.MARKED, board.getCell(1, 0).getState());
        assertEquals(CellState.MARKED, board.getCell(1, 1).getState());
        assertEquals(CellState.EMPTY, board.getCell(1, 2).getState());
    }

    @Test
    void testAutoConfirmCorrectToMarkedOnUnsatisfy() {
        // First satisfy row 1
        board.toggleCell(1, 0);
        board.toggleCell(1, 1);
        board.toggleCell(1, 2);
        board.autoConfirmLines();

        assertEquals(CellState.CORRECT, board.getCell(1, 0).getState());

        // Then unmark one cell
        board.toggleCell(1, 0);
        board.autoConfirmLines();

        // Should revert to MARKED
        assertEquals(CellState.MARKED, board.getCell(1, 1).getState());
        assertEquals(CellState.MARKED, board.getCell(1, 2).getState());
    }

    @Test
    void testGetRows() {
        assertEquals(3, board.getRows());
    }

    @Test
    void testGetCols() {
        assertEquals(3, board.getCols());
    }

    @Test
    void testInitialBoardEmpty() {
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                assertEquals(CellState.EMPTY, board.getCell(r, c).getState());
            }
        }
    }

    @Test
    void testHintSettings() {
        Hint rowHint = new Hint(new int[]{2, 1}, new int[]{1, 1});
        board.setRowHint(0, rowHint);

        assertEquals(rowHint, board.getRowHints()[0]);
    }

    @Test
    void testIsSolvedWhenNotComplete() {
        board.toggleCell(0, 0);
        board.autoConfirmLines();

        assertFalse(board.isSolved());
    }

    @Test
    void testIsSolvedWhenComplete() {
        // Mark correct pattern: cross
        board.toggleCell(0, 1);
        board.toggleCell(2, 1);
        board.toggleCell(1, 0);
        board.toggleCell(1, 2);
        board.toggleCell(1, 1);

        board.autoConfirmLines();

        assertTrue(board.isSolved());
    }

    @Test
    void testMultipleCellsToggle() {
        board.toggleCell(0, 0);
        board.toggleCell(0, 1);
        board.toggleCell(0, 2);

        assertEquals(CellState.MARKED, board.getCell(0, 0).getState());
        assertEquals(CellState.MARKED, board.getCell(0, 1).getState());
        assertEquals(CellState.MARKED, board.getCell(0, 2).getState());
    }

    @Test
    void testRowAndColInteraction() {
        // Mark row 1 completely
        board.toggleCell(1, 0);
        board.toggleCell(1, 1);
        board.toggleCell(1, 2);

        board.autoConfirmLines();

        // Row 1 should be satisfied
        assertEquals(CellState.CORRECT, board.getCell(1, 0).getState());

        // Column 0 should now have one CORRECT (col hint is [1])
        // So it should also be satisfied
        assertEquals(CellState.CORRECT, board.getCell(1, 0).getState());
    }

    @Test
    void testEmptyRowHint() {
        Board emptyBoard = new Board(2, 2);
        // Don't set any hints

        emptyBoard.toggleCell(0, 0);
        emptyBoard.autoConfirmLines();

        // Without hints, nothing should change
        assertEquals(CellState.MARKED, emptyBoard.getCell(0, 0).getState());
    }
}