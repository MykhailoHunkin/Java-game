package sk.tuke.gamestudio.game.nonogram.templates;

import sk.tuke.gamestudio.game.nonogram.core.Board;
import sk.tuke.gamestudio.game.nonogram.core.Timer;

public class LevelManager {
    public enum Level {
        SMALL("Small (3x3)", SmallTemplate.getBoardSize(), SmallTemplate.getLevelDuration()),
        HOUSE("House (25x25)", HouseTemplate.getBoardSize(), HouseTemplate.getLevelDuration());

        private final String displayName;
        private final int boardSize;
        private final long timerDuration;

        Level(String displayName, int boardSize, long timerDuration) {
            this.displayName = displayName;
            this.boardSize = boardSize;
            this.timerDuration = timerDuration;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getBoardSize() {
            return boardSize;
        }

        public long getTimerDuration() {
            return timerDuration;
        }
    }

    public static String getLevelName(Level level) {
        return switch (level) {
            case SMALL -> "nonogram_small";
            case HOUSE -> "nonogram_house";
        };
    }

    public static Board createBoard(Level level) {
        Board board = new Board(level.getBoardSize(), level.getBoardSize());
        switch (level) {
            case SMALL:
                SmallTemplate.setupSmall(board);
                break;
            case HOUSE:
                HouseTemplate.setupHouse(board);
                break;
        }
        return board;
    }

    public static Timer createTimer(Level level) {
        return new Timer(level.getTimerDuration());
    }
}

