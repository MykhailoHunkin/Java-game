// ФАЙЛ: Board.java
// ДОБАВИТЬ МЕТОД В КЛАСС Board (в конец класса):

public int[] getRandomEmptyCell() {
    // Собираем все пустые ячейки
    java.util.List<int[]> emptyCells = new java.util.ArrayList<>();

    for (int r = 0; r < rows; r++) {
        for (int c = 0; c < cols; c++) {
            if (cells[r][c].getState() == CellState.EMPTY) {
                emptyCells.add(new int[]{r, c});
            }
        }
    }

    // Если нет пустых ячеек, возвращаем null
    if (emptyCells.isEmpty()) {
        return null;
    }

    // Выбираем рандомную пустую ячейку
    java.util.Random random = new java.util.Random();
    return emptyCells.get(random.nextInt(emptyCells.size()));
}

// ФАЙЛ: NonogramController.java
// ДОБАВИТЬ НОВЫЙ МЕТОД В КЛАСС NonogramController (перед методом @RequestMapping("/nonogram/reset")):

@PostMapping("/nonogram/randomStep")
@ResponseBody
public Map<String, Object> randomStepAjax() {
    Map<String, Object> response = new HashMap<>();

    if (board != null) {
        int[] cell = board.getRandomEmptyCell();

        if (cell != null) {
            int row = cell[0];
            int col = cell[1];

            // Выполняем ход
            board.toggleCell(row, col);
            board.autoConfirmLines();
            gameSolved = board.isSolved();
            stepsCounter++;  // Если используешь счётчик шагов

            // Получаем состояние всех ячеек
            List<Map<String, String>> boardState = new java.util.ArrayList<>();
            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    Map<String, String> cellData = new HashMap<>();
                    String cellState = board.getCell(r, c).getState().name().toLowerCase();

                    cellData.put("row", String.valueOf(r));
                    cellData.put("col", String.valueOf(c));
                    cellData.put("state", cellState);
                    cellData.put("content", "");

                    boardState.add(cellData);
                }
            }

            response.put("success", true);
            response.put("boardState", boardState);
            response.put("solved", gameSolved);
        } else {
            response.put("success", false);
            response.put("error", "No empty cells available");
        }
    } else {
        response.put("success", false);
        response.put("error", "Game not started");
    }

    return response;
}
