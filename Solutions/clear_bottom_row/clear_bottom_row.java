// ФАЙЛ: Board.java
// ДОБАВИТЬ МЕТОД В КЛАСС Board (в конец класса перед последней закрывающей скобкой):

public void clearBottomRow() {
    // Получаем последнюю строку (нижний ряд)
    int lastRowIndex = rows - 1;

    // Обнуляем все ячейки в последней строке
    for (int c = 0; c < cols; c++) {
        cells[lastRowIndex][c].setState(CellState.EMPTY);
    }
}

// ФАЙЛ: NonogramController.java
// ДОБАВИТЬ НОВЫЙ МЕТОД В КЛАСС NonogramController (перед методом @RequestMapping("/nonogram/reset")):

@PostMapping("/nonogram/clearBottomRow")
@ResponseBody
public Map<String, Object> clearBottomRowAjax() {
    Map<String, Object> response = new HashMap<>();

    if (board != null) {
        board.clearBottomRow();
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
        response.put("error", "Game not started");
    }

    return response;
}
