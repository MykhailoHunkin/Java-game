package sk.tuke.gamestudio.game.Nonogram;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.game.nonogram.core.Cell;
import sk.tuke.gamestudio.game.nonogram.core.CellState;
import sk.tuke.gamestudio.game.nonogram.core.Hint;

import static org.junit.jupiter.api.Assertions.*;

class HintTest {
    private Cell[] line;

    @BeforeEach
    void setUp() {
        line = new Cell[5];
        for (int i = 0; i < 5; i++) {
            line[i] = new Cell(0, i);
        }
    }

    @Test
    void testHintCreation() {
        Hint hint = new Hint(new int[]{2, 1}, new int[]{1, 1});

        assertNotNull(hint.getValues());
        assertNotNull(hint.getColors());
        assertEquals(2, hint.getValues().length);
        assertEquals(2, hint.getColors().length);
    }

    @Test
    void testHintValuesAndColors() {
        Hint hint = new Hint(new int[]{3, 2}, new int[]{1, 2});

        assertArrayEquals(new int[]{3, 2}, hint.getValues());
        assertArrayEquals(new int[]{1, 2}, hint.getColors());
    }

    @Test
    void testIsSatisfiedSimpleBlock() {
        Hint hint = new Hint(new int[]{3}, new int[]{1});

        // Mark 3 cells consecutively
        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.MARKED);
        line[2].setState(CellState.MARKED);

        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedWithEmpty() {
        Hint hint = new Hint(new int[]{2, 1}, new int[]{1, 1});

        // Block of 2, gap, block of 1
        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.MARKED);
        line[2].setState(CellState.EMPTY);
        line[3].setState(CellState.MARKED);
        line[4].setState(CellState.EMPTY);

        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedWithCorrect() {
        Hint hint = new Hint(new int[]{2}, new int[]{1});

        // CORRECT state should count as filled
        line[0].setState(CellState.CORRECT);
        line[1].setState(CellState.CORRECT);

        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedMixedMarkedAndCorrect() {
        Hint hint = new Hint(new int[]{3}, new int[]{1});

        // Mix of MARKED and CORRECT should satisfy
        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.CORRECT);
        line[2].setState(CellState.MARKED);

        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsNotSatisfiedWrongLength() {
        Hint hint = new Hint(new int[]{3}, new int[]{1});

        // Only 2 cells marked, but hint expects 3
        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.MARKED);

        assertFalse(hint.isSatisfied(line));
    }

    @Test
    void testIsNotSatisfiedWrongBlockCount() {
        Hint hint = new Hint(new int[]{2, 1}, new int[]{1, 1});

        // Only one block instead of two
        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.MARKED);
        line[2].setState(CellState.MARKED);

        assertFalse(hint.isSatisfied(line));
    }

    @Test
    void testIsNotSatisfiedBlocksTooClose() {
        Hint hint = new Hint(new int[]{2, 1}, new int[]{1, 1});

        // Blocks not separated by empty space
        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.MARKED);
        line[2].setState(CellState.MARKED);
        line[3].setState(CellState.MARKED);

        assertFalse(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedWithNullCells() {
        Hint hint = new Hint(new int[]{2}, new int[]{1});

        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.MARKED);
        line[2] = null; // null cell should be skipped

        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedAllEmpty() {
        Hint hint = new Hint(new int[]{}, new int[]{});

        // All cells empty, hint expects empty
        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedComplexPattern() {
        Hint hint = new Hint(new int[]{1, 1, 1}, new int[]{1, 1, 1});

        // Three single blocks
        line[0].setState(CellState.MARKED);
        line[1].setState(CellState.EMPTY);
        line[2].setState(CellState.CORRECT);
        line[3].setState(CellState.EMPTY);
        line[4].setState(CellState.MARKED);

        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedSingleBlock() {
        Hint hint = new Hint(new int[]{1}, new int[]{1});

        line[2].setState(CellState.MARKED);

        assertTrue(hint.isSatisfied(line));
    }

    @Test
    void testIsSatisfiedFullLine() {
        Hint hint = new Hint(new int[]{5}, new int[]{1});

        // All cells filled
        for (Cell cell : line) {
            cell.setState(CellState.MARKED);
        }

        assertTrue(hint.isSatisfied(line));
    }
}
