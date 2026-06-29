package sk.tuke.gamestudio.game.nonogram.templates;

import sk.tuke.gamestudio.game.nonogram.core.Board;
import sk.tuke.gamestudio.game.nonogram.core.Hint;
import sk.tuke.gamestudio.game.nonogram.core.Timer;

public class SmallTemplate {
    private static final int BOARD_SIZE = 3;
    private static final long TIMER_DURATION = 100;

    public static int getBoardSize() {
        return BOARD_SIZE;
    }

    public static long getLevelDuration() {
        return TIMER_DURATION;
    }

    public static void setupSmall(Board board) {
        // 3x3 простой квадрат
        // Строки
        board.setRowHint(0, new Hint(new int[]{1}, new int[]{1}));
        board.setRowHint(1, new Hint(new int[]{3}, new int[]{1}));
        board.setRowHint(2, new Hint(new int[]{1}, new int[]{1}));

        // Столбцы
        board.setColHint(0, new Hint(new int[]{1}, new int[]{1}));
        board.setColHint(1, new Hint(new int[]{3}, new int[]{1}));
        board.setColHint(2, new Hint(new int[]{1}, new int[]{1}));
    }
}

