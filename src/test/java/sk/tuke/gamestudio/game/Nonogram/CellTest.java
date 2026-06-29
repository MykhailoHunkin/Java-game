package sk.tuke.gamestudio.game.Nonogram;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.game.nonogram.core.Cell;
import sk.tuke.gamestudio.game.nonogram.core.CellState;

import static org.junit.jupiter.api.Assertions.*;

class CellTest {
    private Cell cell;

    @BeforeEach
    void setUp() {
        cell = new Cell(5, 10);
    }

    @Test
    void testCellInitialization() {
        assertEquals(5, cell.getRow());
        assertEquals(10, cell.getCol());
        assertEquals(CellState.EMPTY, cell.getState());
        assertEquals(0, cell.getColor());
    }

    @Test
    void testCellCoordinates() {
        Cell cell2 = new Cell(0, 0);
        assertEquals(0, cell2.getRow());
        assertEquals(0, cell2.getCol());

        Cell cell3 = new Cell(24, 24);
        assertEquals(24, cell3.getRow());
        assertEquals(24, cell3.getCol());
    }

    @Test
    void testSetAndGetState() {
        assertEquals(CellState.EMPTY, cell.getState());

        cell.setState(CellState.MARKED);
        assertEquals(CellState.MARKED, cell.getState());

        cell.setState(CellState.CORRECT);
        assertEquals(CellState.CORRECT, cell.getState());

        cell.setState(CellState.EMPTY);
        assertEquals(CellState.EMPTY, cell.getState());
    }

    @Test
    void testSetAndGetColor() {
        assertEquals(0, cell.getColor());

        cell.setColor(1);
        assertEquals(1, cell.getColor());

        cell.setColor(5);
        assertEquals(5, cell.getColor());

        cell.setColor(0);
        assertEquals(0, cell.getColor());
    }

    @Test
    void testMultipleStateChanges() {
        cell.setState(CellState.MARKED);
        assertEquals(CellState.MARKED, cell.getState());

        cell.setState(CellState.EMPTY);
        assertEquals(CellState.EMPTY, cell.getState());

        cell.setState(CellState.CORRECT);
        assertEquals(CellState.CORRECT, cell.getState());

        cell.setState(CellState.MARKED);
        assertEquals(CellState.MARKED, cell.getState());
    }

    @Test
    void testColorIndependentOfState() {
        cell.setColor(3);
        cell.setState(CellState.MARKED);
        assertEquals(3, cell.getColor());
        assertEquals(CellState.MARKED, cell.getState());

        cell.setState(CellState.CORRECT);
        assertEquals(3, cell.getColor());
        assertEquals(CellState.CORRECT, cell.getState());
    }

    @Test
    void testStateAndColorCombinations() {
        cell.setColor(2);
        cell.setState(CellState.EMPTY);
        assertEquals(CellState.EMPTY, cell.getState());
        assertEquals(2, cell.getColor());

        cell.setState(CellState.MARKED);
        assertEquals(CellState.MARKED, cell.getState());
        assertEquals(2, cell.getColor());

        cell.setColor(5);
        assertEquals(5, cell.getColor());
        assertEquals(CellState.MARKED, cell.getState());
    }

    @Test
    void testNegativeCoordinates() {
        Cell negCell = new Cell(-1, -5);
        assertEquals(-1, negCell.getRow());
        assertEquals(-5, negCell.getCol());
    }

    @Test
    void testLargeColorValues() {
        cell.setColor(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, cell.getColor());

        cell.setColor(1000);
        assertEquals(1000, cell.getColor());
    }
}
