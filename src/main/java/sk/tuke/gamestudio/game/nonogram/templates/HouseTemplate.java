package sk.tuke.gamestudio.game.nonogram.templates;

import sk.tuke.gamestudio.game.nonogram.core.Board;
import sk.tuke.gamestudio.game.nonogram.core.Hint;
import sk.tuke.gamestudio.game.nonogram.core.Timer;

public class HouseTemplate {
    private static final int BOARD_SIZE = 25;
    private static final long TIMER_DURATION = 600;

    public static int getBoardSize() {
        return BOARD_SIZE;
    }

    public static long getLevelDuration() {
        return TIMER_DURATION;
    }

    public static void setupHouse(Board board) {
        // Настройка строк сверху вниз (0-24)
        board.setRowHint(0, new Hint(new int[]{1}, new int[]{1}));
        board.setRowHint(1, new Hint(new int[]{5}, new int[]{1}));
        board.setRowHint(2, new Hint(new int[]{3, 3, 3}, new int[]{1, 1, 1}));
        board.setRowHint(3, new Hint(new int[]{3, 3, 1, 1}, new int[]{1, 1, 1, 1}));
        board.setRowHint(4, new Hint(new int[]{3, 1, 3, 1, 1}, new int[]{1, 1, 1, 1, 1}));
        board.setRowHint(5, new Hint(new int[]{3, 3, 4, 1}, new int[]{1, 1, 1, 1}));
        board.setRowHint(6, new Hint(new int[]{2, 5, 2, 1}, new int[]{1, 1, 1, 1}));
        board.setRowHint(7, new Hint(new int[]{3, 7, 3}, new int[]{1, 1, 1}));
        board.setRowHint(8, new Hint(new int[]{3, 4, 4, 3}, new int[]{1, 1, 1, 1}));
        board.setRowHint(9, new Hint(new int[]{3, 4, 4, 3}, new int[]{1, 1, 1, 1}));
        board.setRowHint(10, new Hint(new int[]{3, 5, 5, 3}, new int[]{1, 1, 1, 1}));
        board.setRowHint(11, new Hint(new int[]{2, 17, 2}, new int[]{1, 1, 1}));
        board.setRowHint(12, new Hint(new int[]{19}, new int[]{1}));
        board.setRowHint(13, new Hint(new int[]{23}, new int[]{1}));
        board.setRowHint(14, new Hint(new int[]{4, 3, 3}, new int[]{1, 1, 1}));
        board.setRowHint(15, new Hint(new int[]{4, 3, 3}, new int[]{1, 1, 1}));
        board.setRowHint(16, new Hint(new int[]{4, 3, 3}, new int[]{1, 1, 1}));
        board.setRowHint(17, new Hint(new int[]{4, 3, 3}, new int[]{1, 1, 1}));
        board.setRowHint(18, new Hint(new int[]{4, 10}, new int[]{1, 1}));
        board.setRowHint(19, new Hint(new int[]{4, 2, 2}, new int[]{1, 1, 1}));
        board.setRowHint(20, new Hint(new int[]{4, 10}, new int[]{1, 1}));
        board.setRowHint(21, new Hint(new int[]{4, 10}, new int[]{1, 1}));
        board.setRowHint(22, new Hint(new int[]{4, 10}, new int[]{1, 1}));
        board.setRowHint(23, new Hint(new int[]{4, 10}, new int[]{1, 1}));
        board.setRowHint(24, new Hint(new int[]{25}, new int[]{1}));

        // Настройка столбцов слева направо (0-24)
        board.setColHint(0, new Hint(new int[]{2, 1}, new int[]{1, 1}));
        board.setColHint(1, new Hint(new int[]{3, 1, 1}, new int[]{1, 1, 1}));
        board.setColHint(2, new Hint(new int[]{3, 1, 1}, new int[]{1, 1, 1}));
        board.setColHint(3, new Hint(new int[]{3, 13}, new int[]{1, 1}));
        board.setColHint(4, new Hint(new int[]{2, 14}, new int[]{1, 1}));
        board.setColHint(5, new Hint(new int[]{2, 15}, new int[]{1, 1}));
        board.setColHint(6, new Hint(new int[]{2, 15}, new int[]{1, 1}));
        board.setColHint(7, new Hint(new int[]{2, 5, 1}, new int[]{1, 1, 1}));
        board.setColHint(8, new Hint(new int[]{3, 6, 1}, new int[]{1, 1, 1}));
        board.setColHint(9, new Hint(new int[]{3, 7, 1}, new int[]{1, 1, 1}));
        //перепроверять картинку
        board.setColHint(10, new Hint(new int[]{3, 4, 3, 1}, new int[]{1, 1, 1, 1}));
        board.setColHint(11, new Hint(new int[]{2, 4, 3, 1}, new int[]{1, 1, 1, 1}));
        board.setColHint(12, new Hint(new int[]{2, 4, 14}, new int[]{1, 1, 1}));
        board.setColHint(13, new Hint(new int[]{2, 4, 14}, new int[]{1, 1, 1}));
        board.setColHint(14, new Hint(new int[]{3, 4, 8, 5}, new int[]{1, 1, 1, 1}));
        board.setColHint(15, new Hint(new int[]{3, 7, 1, 5}, new int[]{1, 1, 1, 1}));
        board.setColHint(16, new Hint(new int[]{3, 6, 1, 5}, new int[]{1, 1, 1, 1}));

        board.setColHint(17, new Hint(new int[]{2, 5 ,1 ,5}, new int[]{1, 1, 1, 1}));
        board.setColHint(18, new Hint(new int[]{2, 4, 1, 5}, new int[]{1, 1, 1, 1}));
        board.setColHint(19, new Hint(new int[]{6, 9, 5}, new int[]{1, 1, 1}));
        board.setColHint(20, new Hint(new int[]{1, 2, 14}, new int[]{1, 1, 1}));
        board.setColHint(21, new Hint(new int[]{8, 13}, new int[]{1, 1}));
        board.setColHint(22, new Hint(new int[]{3, 1, 1}, new int[]{1, 1, 1}));
        board.setColHint(23, new Hint(new int[]{3, 1, 1}, new int[]{1, 1, 1}));
        board.setColHint(24, new Hint(new int[]{2, 1}, new int[]{1, 1}));
    }
}
