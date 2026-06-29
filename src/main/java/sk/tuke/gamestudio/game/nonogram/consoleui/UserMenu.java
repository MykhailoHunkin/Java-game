package sk.tuke.gamestudio.game.nonogram.consoleui;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sk.tuke.gamestudio.game.nonogram.core.*;
import sk.tuke.gamestudio.game.nonogram.templates.LevelManager;
import sk.tuke.gamestudio.entity.Score;
import sk.tuke.gamestudio.entity.Rating;
import sk.tuke.gamestudio.entity.Comment;
import sk.tuke.gamestudio.service.*;

import java.util.Date;
import java.util.List;
import java.util.Scanner;

@Component
public class UserMenu {
    @Autowired
    private ScoreService scoreService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private CommentService commentService;

    private final Scanner scanner;
    private String playerName;
    private LevelManager.Level currentLevel;
    private Game currentGame;
    private volatile boolean gameRunning = true;

    public UserMenu() {
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("========================================");
        System.out.println("     Welcome to Nonogram Game!");
        System.out.println("========================================\n");

        // Ask for player name
        System.out.print("Enter your name: ");
        playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Anonymous";
        }

        // Admin reset functionality
        if ("ADMIN".equals(playerName)) {
            adminResetMenu();
        }

        // Main menu loop
        boolean continueGame = true;
        while (continueGame) {
            continueGame = mainMenu();
        }

        System.out.println("\nThanks for playing! Goodbye!");
        scanner.close();
    }

    private boolean mainMenu() {
        System.out.println("\n========================================");
        System.out.println("     Main Menu");
        System.out.println("========================================");
        System.out.println("1. Play Game");
        System.out.println("2. View Top Scores");
        System.out.println("3. Exit");
        System.out.print("Choose option (1-3): ");

        String choice = scanner.nextLine().trim();

        return switch (choice) {
            case "1" -> selectLevelAndPlay();
            case "2" -> viewTopScores();
            case "3" -> false;
            default -> {
                System.out.println("Invalid choice!");
                yield true;
            }
        };
    }

    private boolean selectLevelAndPlay() {
        System.out.println("\n========================================");
        System.out.println("     Select Level");
        System.out.println("========================================");

        LevelManager.Level[] levels = LevelManager.Level.values();
        for (int i = 0; i < levels.length; i++) {
            System.out.println((i + 1) + ". " + levels[i].getDisplayName());
        }
        System.out.print("Choose level (1-" + levels.length + "): ");

        String choice = scanner.nextLine().trim();
        try {
            int levelIndex = Integer.parseInt(choice) - 1;
            if (levelIndex >= 0 && levelIndex < levels.length) {
                currentLevel = levels[levelIndex];
                return levelMenu();
            } else {
                System.out.println("Invalid level!");
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input!");
            return true;
        }
    }

    private boolean levelMenu() {
        boolean continueAtLevel = true;

        while (continueAtLevel) {
            System.out.println("\n========================================");
            System.out.println("     " + currentLevel.getDisplayName());
            System.out.println("========================================");
            System.out.println("1. Play");
            System.out.println("2. View Comments");
            System.out.println("3. View Rating");
            System.out.println("4. Leave Comment");
            System.out.println("5. Rate Level");
            System.out.println("6. Back to Main Menu");
            System.out.print("Choose option (1-6): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    playGame();
                    continueAtLevel = true; // Stay at level menu after game
                    break;
                case "2":
                    viewComments();
                    break;
                case "3":
                    viewRating();
                    break;
                case "4":
                    addComment(LevelManager.getLevelName(currentLevel));
                    break;
                case "5":
                    addRating(LevelManager.getLevelName(currentLevel));
                    break;
                case "6":
                    continueAtLevel = false;
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        }

        return true; // Return to main menu
    }

    private void playGame() {
        // Initialize game
        currentGame = new Game(
            LevelManager.createBoard(currentLevel),
            LevelManager.createTimer(currentLevel)
        );
        currentGame.start();
        gameRunning = true;

        // Start timer thread
        Thread timerThread = new Thread(this::timerLoop);
        timerThread.setDaemon(true);
        timerThread.start();

        // Initial render
        render();

        // Main input loop
        while (gameRunning && currentGame.getState() != GameState.SOLVED && currentGame.getState() != GameState.FAILED) {
            handleInput();
            render();
        }

        // Game ended
        render();
        handleGameEnd();
    }

    private void handleGameEnd() {
        if (currentGame.getState() == GameState.SOLVED) {
            System.out.println("\n========================================");
            System.out.println("  Congratulations, you won!");
            System.out.println("========================================");

            // Record score
            long timeSpent = currentGame.getTimer().getSecondsRemaining();
            Score score = new Score(
                LevelManager.getLevelName(currentLevel),
                playerName,
                (int) timeSpent,
                new Date()
            );

            System.out.println(score);
            try {
                scoreService.addScore(score);
                System.out.println("Your score has been saved! Time: " + timeSpent + "s");
            } catch (ScoreException e) {
                System.out.println("Error saving score: " + e.getMessage());
            }

            // Ask for comment and rating
            askForCommentAndRating();

        } else if (currentGame.getState() == GameState.FAILED) {
            System.out.println("\n========================================");
            System.out.println("  Game Over! Time is up!");
            System.out.println("========================================");
        }

        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private void askForCommentAndRating() {
        String gameName = LevelManager.getLevelName(currentLevel);

        // Check if player has already commented
        try {
            List<Comment> comments = commentService.getComments(gameName);
            boolean hasCommented = comments.stream()
                .anyMatch(c -> c.getPlayer().equals(playerName));

            if (!hasCommented) {
                System.out.print("\nWould you like to leave a comment? (y/n): ");
                if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                    addComment(gameName);
                }
            }
        } catch (CommentException e) {
            System.out.println("Error checking comments: " + e.getMessage());
        }

        // Check if player has already rated
        try {
            int existingRating = ratingService.getRating(gameName, playerName);

            if (existingRating == 0) {
                System.out.print("\nWould you like to rate this level? (y/n): ");
                if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                    addRating(gameName);
                }
            }
        } catch (RatingException e) {
            System.out.println("Error checking rating: " + e.getMessage());
        }
    }

    private void addComment(String gameName) {
        System.out.print("Enter your comment: ");
        String commentText = scanner.nextLine().trim();
        if (!commentText.isEmpty()) {
            try {
                Comment comment = new Comment(gameName, playerName, commentText);
                commentService.addComment(comment);
                System.out.println("Comment added!");
            } catch (CommentException e) {
                System.out.println("Error adding comment: " + e.getMessage());
            }
        }
    }

    private void addRating(String gameName) {
        System.out.print("Rate this level (1-5): ");
        try {
            int rating = Integer.parseInt(scanner.nextLine().trim());
            if (rating >= 1 && rating <= 5) {
                Rating ratingObj = new Rating(gameName, playerName, rating);
                ratingService.setRating(ratingObj);
                System.out.println("Rating saved!");
            } else {
                System.out.println("Invalid rating! Please enter a number between 1 and 5.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input!");
        } catch (RatingException e) {
            System.out.println("Error saving rating: " + e.getMessage());
        }
    }

    private void viewComments() {
        try {
            List<Comment> comments = commentService.getComments(LevelManager.getLevelName(currentLevel));
            if (comments.isEmpty()) {
                System.out.println("\nNo comments yet for this level.");
            } else {
                System.out.println("\n========================================");
                System.out.println("     Comments for " + currentLevel.getDisplayName());
                System.out.println("========================================");
                for (Comment c : comments) {
                    System.out.println("\n" + c.getPlayer() + " (" + c.getCommentedAt() + "):");
                    System.out.println(c.getComment());
                }
            }
        } catch (CommentException e) {
            System.out.println("Error loading comments: " + e.getMessage());
        }
    }

    private void viewRating() {
        try {
            int avgRating = ratingService.getAverageRating(LevelManager.getLevelName(currentLevel));
            if (avgRating == 0) {
                System.out.println("\nThis level has not been rated yet.");
            } else {
                System.out.println("\nAverage rating for " + currentLevel.getDisplayName() + ": " + avgRating + "/5");
            }
        } catch (RatingException e) {
            System.out.println("Error loading rating: " + e.getMessage());
        }
    }

    private boolean viewTopScores() {
        System.out.println("\n========================================");
        System.out.println("     Top Scores");
        System.out.println("========================================");

        LevelManager.Level[] levels = LevelManager.Level.values();
        for (LevelManager.Level level : levels) {
            System.out.println("\n" + level.getDisplayName() + ":");
            try {
                List<Score> scores = scoreService.getTopScores(LevelManager.getLevelName(level));
                if (scores.isEmpty()) {
                    System.out.println("  No scores yet.");
                } else {
                    int rank = 1;
                    for (Score score : scores) {
                        System.out.println("  " + rank + ". " + score.getPlayer() + " - " + score.getSeconds() + "s");
                        rank++;
                    }
                }
            } catch (ScoreException e) {
                System.out.println("  Error loading scores: " + e.getMessage());
            }
        }

        return true; // Continue in main menu
    }

    // ==================== Game Rendering & Input ====================

    private void timerLoop() {
        while (gameRunning && currentGame.getState() != GameState.SOLVED && currentGame.getState() != GameState.FAILED) {
            try {
                Thread.sleep(1000); // Tick every second
                if (currentGame.getState() == GameState.PLAYING && currentGame.getTimer() != null) {
                    currentGame.getTimer().tick();
                    if (currentGame.getTimer().isExpired()) {
                        currentGame.stop();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void render() {
        showBoard();
        if (currentGame.getTimer() != null) {
            System.out.println("Time left: " + currentGame.getTimer().getFormattedTime());
        }
        String stateMsg = "State: " + currentGame.getState();
        if (currentGame.getState() == GameState.PAUSED) {
            stateMsg += " (PAUSED)";
        }
        System.out.println(stateMsg);
    }

    public void showBoard() {
        Board b = currentGame.getBoard();
        Hint[] rowHints = b.getRowHints();
        Hint[] colHints = b.getColHints();

        // Find max column height needed for column hints
        int maxColHintHeight = 1;
        for (Hint h : colHints) {
            if (h != null) {
                maxColHintHeight = Math.max(maxColHintHeight, h.getValues().length);
            }
        }
        int colCellWidth = 2;

        // Find max row hint width
        int maxRowHintWidth = 1;
        for (Hint h : rowHints) {
            if (h != null) {
                String hint = hintToString(h);
                maxRowHintWidth = Math.max(maxRowHintWidth, hint.length());
            }
        }

        // Top border
        generateBorder(maxRowHintWidth, colCellWidth, b.getCols());

        // Print column hints
        for (int hintRow = 0; hintRow < maxColHintHeight; hintRow++) {
            StringBuilder header = new StringBuilder("|");
            for (int i = 0; i < maxRowHintWidth; i++) header.append(" ");
            header.append("|");
            for (int c = 0; c < b.getCols(); c++) {
                String hintStr = hintToString(colHints[c]);
                String[] hintParts = hintStr.split(" ");
                String displayPart = hintParts.length > hintRow ? hintParts[hintRow] : "";
                header.append(String.format("%-" + colCellWidth + "s", displayPart));
                header.append("|");
            }
            System.out.println(header);
        }

        // Middle border
        generateBorder(maxRowHintWidth, colCellWidth, b.getCols());

        // Print rows
        for (int r = 0; r < b.getRows(); r++) {
            StringBuilder sb = new StringBuilder("|");
            String rowHintStr = hintToString(rowHints[r]);
            sb.append(String.format("%-" + maxRowHintWidth + "s", rowHintStr));
            sb.append("|");
            for (int c = 0; c < b.getCols(); c++) {
                Cell cell = b.getCell(r, c);
                char cellChar;
                switch (cell.getState()) {
                    case EMPTY: cellChar = '.'; break;
                    case MARKED: cellChar = 'X'; break;
                    case CORRECT: cellChar = 'O'; break;
                    default: cellChar = '.';
                }
                sb.append(String.format("%-" + colCellWidth + "s", cellChar));
                sb.append("|");
            }
            System.out.println(sb);
        }

        // Bottom border
        generateBorder(maxRowHintWidth, colCellWidth, b.getCols());
    }

    private String hintToString(Hint hint) {
        if (hint == null) return "";
        int[] vals = hint.getValues();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vals.length; i++) {
            if (i > 0) sb.append(" ");
            sb.append(vals[i]);
        }
        return sb.toString();
    }

    public void handleInput() {
        System.out.print("Enter row col, 'p' for pause, 'r' for restart, or 'quit': ");
        String input = scanner.nextLine().trim();

        if ("quit".equalsIgnoreCase(input)) {
            currentGame.stop();
            gameRunning = false;
        } else if ("p".equalsIgnoreCase(input)) {
            currentGame.pause();
            if (currentGame.getState() == GameState.PAUSED) {
                System.out.println("Game paused. Press 'p' again to resume.");
            } else {
                System.out.println("Game resumed.");
            }
        } else if ("r".equalsIgnoreCase(input)) {
            System.out.print("Are you sure you want to restart? (y/n): ");
            String confirm = scanner.nextLine().trim();
            if ("y".equalsIgnoreCase(confirm)) {
                currentGame.reset();
                System.out.println("Game restarted!");
            } else {
                System.out.println("Restart cancelled.");
            }
        } else {
            String[] parts = input.split("\\s+");
            if (parts.length == 2) {
                try {
                    int r = Integer.parseInt(parts[0]);
                    int c = Integer.parseInt(parts[1]);
                    if (r >= 0 && r < currentGame.getBoard().getRows() && c >= 0 && c < currentGame.getBoard().getCols()) {
                        currentGame.processMove(r, c);
                    } else {
                        System.out.println("Invalid coordinates.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input.");
                }
            } else {
                System.out.println("Invalid input. Use: row col, 'p', 'r', or 'quit'");
            }
        }
    }

    private void generateBorder(int W, int H, int cols) {
        StringBuilder Border = new StringBuilder("+");
        for (int i = 0; i < W; i++) Border.append("—");
        Border.append("+");
        for (int c = 0; c < cols; c++) {
            for (int i = 0; i < H; i++) Border.append("—");
            Border.append("+");
        }
        System.out.println(Border);
    }

    private void adminResetMenu() {
        System.out.println("\n========================================");
        System.out.println("     Admin Reset Menu");
        System.out.println("========================================");
        System.out.println("This menu allows you to reset the game data.");
        System.out.println("Use with caution!\n");

        boolean inAdminMenu = true;
        while (inAdminMenu) {
            System.out.println("1. Reset All Scores");
            System.out.println("2. Reset All Comments");
            System.out.println("3. Reset All Ratings");
            System.out.println("4. Test Database Connection");
            System.out.println("5. Back to Main Menu");
            System.out.print("Choose option (1-4): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    resetAllScores();
                    break;
                case "2":
                    resetAllComments();
                    break;
                case "3":
                    resetAllRatings();
                    break;
                case "4":
                    testDatabaseConnection();
                    break;
                case "5":
                    inAdminMenu = false;
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void resetAllScores() {
        System.out.print("Are you sure you want to reset all scores? This action cannot be undone. (y/n): ");
        String confirm = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(confirm)) {
            try {
                scoreService.resetScores();
                System.out.println("All scores have been reset.");
            } catch (ScoreException e) {
                System.out.println("Error resetting scores: " + e.getMessage());
            }
        } else {
            System.out.println("Reset scores action cancelled.");
        }
    }

    private void resetAllComments() {
        System.out.print("Are you sure you want to reset all comments? This action cannot be undone. (y/n): ");
        String confirm = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(confirm)) {
            try {
                commentService.resetComments();
                System.out.println("All comments have been reset.");
            } catch (CommentException e) {
                System.out.println("Error resetting comments: " + e.getMessage());
            }
        } else {
            System.out.println("Reset comments action cancelled.");
        }
    }

    private void resetAllRatings() {
        System.out.print("Are you sure you want to reset all ratings? This action cannot be undone. (y/n): ");
        String confirm = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(confirm)) {
            try {
                ratingService.resetRatings();
                System.out.println("All ratings have been reset.");
            } catch (RatingException e) {
                System.out.println("Error resetting ratings: " + e.getMessage());
            }
        } else {
            System.out.println("Reset ratings action cancelled.");
        }
    }

    private void testDatabaseConnection() {
        System.out.println("\n========================================");
        System.out.println("     Test Database Connection");
        System.out.println("========================================");

        System.out.print("Enter database host (default: localhost): ");
        String host = scanner.nextLine().trim();
        if (host.isEmpty()) host = "localhost";

        System.out.print("Enter database port (default: 5432): ");
        String portStr = scanner.nextLine().trim();
        int port = 5432;
        if (!portStr.isEmpty()) {
            try {
                port = Integer.parseInt(portStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port, using default: 5432");
            }
        }

        System.out.print("Enter database name (default: postgres): ");
        String database = scanner.nextLine().trim();
        if (database.isEmpty()) database = "postgres";

        System.out.print("Enter username (default: postgres): ");
        String username = scanner.nextLine().trim();
        if (username.isEmpty()) username = "postgres";

        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        System.out.println("\nTesting connection...");
        System.out.println("Host: " + host);
        System.out.println("Port: " + port);
        System.out.println("Database: " + database);
        System.out.println("Username: " + username);
        System.out.println("Password: " + (password.isEmpty() ? "[empty]" : "[hidden]"));

        // Build JDBC URL
        String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/" + database;

        try {
            // Load PostgreSQL driver
            Class.forName("org.postgresql.Driver");

            // Try to establish connection
            java.sql.Connection connection = java.sql.DriverManager.getConnection(jdbcUrl, username, password);

            if (connection != null) {
                System.out.println("\nSUCCESS: Database connection established!");

                // Get database info
                java.sql.DatabaseMetaData metaData = connection.getMetaData();
                System.out.println("Database Product: " + metaData.getDatabaseProductName());
                System.out.println("Database Version: " + metaData.getDatabaseProductVersion());
                System.out.println("Driver Name: " + metaData.getDriverName());
                System.out.println("Driver Version: " + metaData.getDriverVersion());

                // Test a simple query
                java.sql.Statement statement = connection.createStatement();
                java.sql.ResultSet resultSet = statement.executeQuery("SELECT 1 as test");

                if (resultSet.next()) {
                    int result = resultSet.getInt("test");
                    System.out.println("Test Query Result: " + result);
                }

                resultSet.close();
                statement.close();
                connection.close();

                System.out.println("\nConnection test completed successfully!");
            } else {
                System.out.println("\nFAILED: Could not establish database connection.");
            }

        } catch (ClassNotFoundException e) {
            System.out.println("\nFAILED: PostgreSQL JDBC driver not found.");
            System.out.println("Error: " + e.getMessage());
            System.out.println("Make sure PostgreSQL JDBC driver is in classpath.");
        } catch (java.sql.SQLException e) {
            System.out.println("\nFAILED: Database connection error.");
            System.out.println("Error: " + e.getMessage());

            // Provide helpful error messages
            if (e.getMessage().contains("Connection refused")) {
                System.out.println("Possible causes:");
                System.out.println("- PostgreSQL server is not running");
                System.out.println("- Wrong host or port");
                System.out.println("- Firewall blocking connection");
            } else if (e.getMessage().contains("password authentication failed")) {
                System.out.println("Possible causes:");
                System.out.println("- Wrong username or password");
                System.out.println("- User does not have access to database");
            } else if (e.getMessage().contains("does not exist")) {
                System.out.println("Possible causes:");
                System.out.println("- Database '" + database + "' does not exist");
                System.out.println("- Wrong database name");
            }
        } catch (Exception e) {
            System.out.println("\nFAILED: Unexpected error.");
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
