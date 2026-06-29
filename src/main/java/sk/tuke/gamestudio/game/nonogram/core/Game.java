package sk.tuke.gamestudio.game.nonogram.core;
// repo move test
public class Game {
    private Board board;
    private Timer timer;
    private GameState state = GameState.PLAYING;

    public Game(Board board, Timer timer) {
        this.board = board;
        this.timer = timer;
    }

    public void start() {
        state = GameState.PLAYING;
    }

    public void pause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }

    public void reset() {
        state = GameState.PLAYING;
        // reset board cells to EMPTY
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                board.getCell(r, c).setState(CellState.EMPTY);
            }
        }
        if (timer != null) {
            timer.reset();
        }
    }

    public void stop() {
        state = GameState.FAILED;
    }

    public Board getBoard() { return board; }
    public Timer getTimer() { return timer; }
    public GameState getState() { return state; }

    public void processMove(int r, int c) {
        if (state != GameState.PLAYING) return;
        
        board.toggleCell(r, c);
        board.autoConfirmLines();
        updateState();
    }

    public boolean checkWin() {
        return board.isSolved();
    }

    private void updateState() {
        if (timer != null && timer.isExpired()) {
            state = GameState.FAILED;
            return;
        }
        if (checkWin()) {
            state = GameState.SOLVED;
        }
    }
}
