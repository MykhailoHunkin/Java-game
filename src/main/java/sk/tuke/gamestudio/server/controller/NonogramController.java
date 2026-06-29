package sk.tuke.gamestudio.server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.WebApplicationContext;
import sk.tuke.gamestudio.game.nonogram.core.Board;
import sk.tuke.gamestudio.game.nonogram.core.Timer;
import sk.tuke.gamestudio.game.nonogram.templates.LevelManager;
import sk.tuke.gamestudio.entity.Score;
import sk.tuke.gamestudio.entity.Comment;
import sk.tuke.gamestudio.entity.Rating;
import sk.tuke.gamestudio.service.*;

import java.util.Date;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Controller
@Scope(WebApplicationContext.SCOPE_SESSION)
public class NonogramController {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private CommentService commentService;

    private Board board;
    private LevelManager.Level currentLevel;
    private String playerName;
    private boolean gameSolved = false;
    private Timer timer;
    private boolean timerExpired = false;

    @RequestMapping("/nonogram")
    public String nonogram(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Integer row,
            @RequestParam(required = false) Integer column,
            @RequestParam(required = false) String playerNameParam,
            Model model) {

        // Инициализация имени игрока
        if (playerNameParam != null && !playerNameParam.isEmpty()) {
            this.playerName = playerNameParam;
        }

        // Выбор уровня
        if ("selectLevel".equals(action) && level != null) {
            try {
                currentLevel = LevelManager.Level.valueOf(level.toUpperCase());
                board = LevelManager.createBoard(currentLevel);
                timer = LevelManager.createTimer(currentLevel);
                gameSolved = false;
                timerExpired = false;
                model.addAttribute("gameStarted", true);
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", "Invalid level");
                return "nonogram";
            }
        }

        // Ход в игре
        if (board != null && row != null && column != null) {
            board.toggleCell(row, column);
            board.getErrors();
            board.autoConfirmLines();
            gameSolved = board.isSolved();

            // Сохранение score если решена
            if (gameSolved) {
                try {
                    int secondsRemaining = timer != null ? (int) timer.getSecondsRemaining() : 0;
                    Score score = new Score(
                            LevelManager.getLevelName(currentLevel),
                            playerName != null ? playerName : "Anonymous",
                            secondsRemaining,
                            new Date()
                    );
                    scoreService.addScore(score);
                } catch (ScoreException e) {
                    model.addAttribute("scoreError", e.getMessage());
                }
            }
        }

        // Загрузка данных уровня и комментариев
        if (currentLevel != null) {
            model.addAttribute("currentLevel", currentLevel);
            model.addAttribute("board", board);
            model.addAttribute("rows", board.getRows());
            model.addAttribute("cols", board.getCols());
            model.addAttribute("rowHints", board.getRowHints());
            model.addAttribute("colHints", board.getColHints());
            model.addAttribute("solved", gameSolved);
            model.addAttribute("playerName", playerName);
            model.addAttribute("timer", timer);
            model.addAttribute("timerExpired", timerExpired);

            // Загрузка комментариев
            try {
                List<Comment> comments = commentService.getComments(LevelManager.getLevelName(currentLevel));
                model.addAttribute("comments", comments);
            } catch (CommentException e) {
                model.addAttribute("commentsError", e.getMessage());
            }

            // Загрузка рейтинга
            try {
                int avgRating = ratingService.getAverageRating(LevelManager.getLevelName(currentLevel));
                model.addAttribute("avgRating", avgRating);
            } catch (RatingException e) {
                model.addAttribute("ratingError", e.getMessage());
            }
        } else {
            // Показываем список уровней
            model.addAttribute("levels", LevelManager.Level.values());
            model.addAttribute("playerName", playerName);
        }

        // ЛИДЕРБОРД
        try {
            List<Score> smallScores =
                    scoreService.getTopScores("nonogram_small");

            List<Score> houseScores =
                    scoreService.getTopScores("nonogram_house");

            model.addAttribute("smallScores", smallScores);
            model.addAttribute("houseScores", houseScores);
        } catch (ScoreException e) {
            model.addAttribute("scoreError", e.getMessage());
        }

        return "nonogram";
    }

    @PostMapping("/nonogram/comment")
    public String addComment(
            @RequestParam String commentText,
            Model model) {
        if (currentLevel != null && commentText != null && !commentText.isEmpty()) {
            try {
                Comment comment = new Comment(
                        LevelManager.getLevelName(currentLevel),
                        playerName != null ? playerName : "Anonymous",
                        commentText
                );
                commentService.addComment(comment);
                model.addAttribute("commentSuccess", "Comment added!");
            } catch (CommentException e) {
                model.addAttribute("commentError", e.getMessage());
            }
        }
        return "redirect:/nonogram";
    }

    @PostMapping("/nonogram/rating")
    public String addRating(
            @RequestParam int rating,
            Model model) {
        if (currentLevel != null && rating >= 1 && rating <= 5) {
            try {
                Rating ratingObj = new Rating(
                        LevelManager.getLevelName(currentLevel),
                        playerName != null ? playerName : "Anonymous",
                        rating
                );
                ratingService.setRating(ratingObj);
                model.addAttribute("ratingSuccess", "Rating saved!");
            } catch (RatingException e) {
                model.addAttribute("ratingError", e.getMessage());
            }
        }
        return "redirect:/nonogram";
    }

    @PostMapping("/nonogram/toggle")
    @ResponseBody
    public Map<String, Object> toggleCellAjax(
            @RequestParam Integer row,
            @RequestParam Integer column) {
        
        Map<String, Object> response = new HashMap<>();
        
        if (board != null && row != null && column != null) {
            // Добавляем ход в историю
            board.addToHistory(row, column);
            
            // Выполняем ход
            board.toggleCell(row, column);
            board.autoConfirmLines();
            gameSolved = board.isSolved();
            
            // Получаем количество ошибок
            int errors = board.getErrors();
            
            // Сохранение score если решена
            if (gameSolved) {
                try {
                    int secondsRemaining = timer != null ? (int) timer.getSecondsRemaining() : 0;
                    Score score = new Score(
                            LevelManager.getLevelName(currentLevel),
                            playerName != null ? playerName : "Anonymous",
                            secondsRemaining,
                            new Date()
                    );
                    scoreService.addScore(score);
                    response.put("scoreSaved", true);
                } catch (ScoreException e) {
                    response.put("scoreError", e.getMessage());
                }
            }
            
            // Получаем состояние всех ячеек
            List<Map<String, String>> boardState = new java.util.ArrayList<>();
            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    Map<String, String> cellData = new HashMap<>();
                    String cellState = board.getCell(r, c).getState().name().toLowerCase();
                    //String cellContent = cellState.equals("marked") ? "■" : "";
                    String cellContent ="";

                    cellData.put("row", String.valueOf(r));
                    cellData.put("col", String.valueOf(c));
                    cellData.put("state", cellState);
                    cellData.put("content", cellContent);
                    
                    boardState.add(cellData);
                }
            }
            
            response.put("success", true);
            response.put("boardState", boardState);
            response.put("solved", gameSolved);
            response.put("errors", errors);
        } else {
            response.put("success", false);
            response.put("error", "Invalid move");
        }
        
        return response;
    }

    @PostMapping("/nonogram/tick")
    @ResponseBody
    public Map<String, Object> updateTimer() {
        Map<String, Object> response = new HashMap<>();
        
        if (timer != null && !timerExpired && !gameSolved) {
            timer.tick();
            
            if (timer.isExpired()) {
                timerExpired = true;
                response.put("expired", true);
            }
            
            response.put("success", true);
            response.put("timeRemaining", timer.getFormattedTime());
            response.put("secondsRemaining", timer.getSecondsRemaining());
            response.put("timerExpired", timerExpired);
        } else {
            response.put("success", false);
        }
        
        return response;
    }

    @PostMapping("/nonogram/random")
    @ResponseBody
    public Map<String, Object> randomMove() {
        Map<String, Object> response = new HashMap<>();

        if (board != null && !gameSolved) {
            // Выбираем случайную клетку
            int randomRow = new java.util.Random().nextInt(board.getRows());
            int randomCol = new java.util.Random().nextInt(board.getCols());

            // Меняем её состояние
            board.toggleCell(randomRow, randomCol);
            board.autoConfirmLines();
            gameSolved = board.isSolved();
            int errors = board.getErrors();

            // Собираем обновленное состояние доски
            List<Map<String, String>> boardState = new java.util.ArrayList<>();
            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    Map<String, String> cellData = new HashMap<>();
                    cellData.put("row", String.valueOf(r));
                    cellData.put("col", String.valueOf(c));
                    cellData.put("state", board.getCell(r, c).getState().name().toLowerCase());
                    cellData.put("content", "");
                    boardState.add(cellData);
                }
            }

            response.put("success", true);
            response.put("boardState", boardState);
            response.put("solved", gameSolved);
            response.put("errors", errors);
        } else {
            response.put("success", false);
        }

        return response;
    }

    @PostMapping("/nonogram/undo")
    @ResponseBody
    public Map<String, Object> undoMove() {
        Map<String, Object> response = new HashMap<>();

        if (board != null && !gameSolved) {
            // Отменяем последний ход
            boolean undoSuccess = board.undo();
            
            if (undoSuccess) {
                gameSolved = board.isSolved();
                int errors = board.getErrors();

                // Собираем обновленное состояние доски
                List<Map<String, String>> boardState = new java.util.ArrayList<>();
                for (int r = 0; r < board.getRows(); r++) {
                    for (int c = 0; c < board.getCols(); c++) {
                        Map<String, String> cellData = new HashMap<>();
                        cellData.put("row", String.valueOf(r));
                        cellData.put("col", String.valueOf(c));
                        cellData.put("state", board.getCell(r, c).getState().name().toLowerCase());
                        cellData.put("content", "");
                        boardState.add(cellData);
                    }
                }

                response.put("success", true);
                response.put("boardState", boardState);
                response.put("solved", gameSolved);
                response.put("errors", errors);
            } else {
                response.put("success", false);
                response.put("error", "No moves to undo");
            }
        } else {
            response.put("success", false);
            response.put("error", "Cannot undo");
        }

        return response;
    }

    @PostMapping("/nonogram/skip")
    @ResponseBody
    public Map<String, Object> skipGame() {
        Map<String, Object> response = new HashMap<>();

        if (board != null && !gameSolved) {
            // Просто отмечаем игру как решенную
            gameSolved = true;
            int errors = board.getErrors();

            // Сохраняем score
            try {
                int secondsRemaining = timer != null ? (int) timer.getSecondsRemaining() : 0;
                Score score = new Score(
                        LevelManager.getLevelName(currentLevel),
                        playerName != null ? playerName : "Anonymous",
                        secondsRemaining,
                        new Date()
                );
                scoreService.addScore(score);
                response.put("scoreSaved", true);
            } catch (ScoreException e) {
                response.put("scoreError", e.getMessage());
            }

            // Собираем состояние доски (без изменений)
            List<Map<String, String>> boardState = new java.util.ArrayList<>();
            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    Map<String, String> cellData = new HashMap<>();
                    cellData.put("row", String.valueOf(r));
                    cellData.put("col", String.valueOf(c));
                    cellData.put("state", board.getCell(r, c).getState().name().toLowerCase());
                    cellData.put("content", "");
                    boardState.add(cellData);
                }
            }

            response.put("success", true);
            response.put("boardState", boardState);
            response.put("solved", true);
            response.put("errors", errors);
        } else {
            response.put("success", false);
        }

        return response;
    }

    @RequestMapping("/nonogram/reset")
    public String resetGame(Model model) {
        board = null;
        currentLevel = null;
        gameSolved = false;
        timer = null;
        timerExpired = false;
        model.addAttribute("levels", LevelManager.Level.values());
        return "redirect:/nonogram";
    }
}