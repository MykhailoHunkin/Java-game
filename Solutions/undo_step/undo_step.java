// ФАЙЛ: NonogramController.java
// ДОБАВИТЬ ПОЛЕ В КЛАСС NonogramController (после private int stepsCounter = 0;):

    private java.util.Stack<String> moveHistory = new java.util.Stack<>();

// ДОБАВИТЬ МЕТОД В КЛАСС NonogramController (для сохранения состояния доски):

private String serializeBoardState() {
    StringBuilder sb = new StringBuilder();
    for (int r = 0; r < board.getRows(); r++) {
        for (int c = 0; c < board.getCols(); c++) {
            sb.append(board.getCell(r, c).getState().name()).append(",");
        }
    }
    return sb.toString();
}

private void deserializeBoardState(String state) {
    String[] cellStates = state.split(",");
    int index = 0;
    for (int r = 0; r < board.getRows(); r++) {
        for (int c = 0; c < board.getCols(); c++) {
            if (index < cellStates.length && !cellStates[index].isEmpty()) {
                board.getCell(r, c).setState(CellState.valueOf(cellStates[index]));
            }
            index++;
        }
    }
}

// ДОБАВИТЬ В МЕТОД resetGame() (после stepsCounter = 0;):
    moveHistory.clear();

// ДОБАВИТЬ В МЕТОД toggleCellAjax() (ПЕРЕД строкой board.toggleCell(row, column);):
    moveHistory.push(serializeBoardState());

// ДОБАВИТЬ НОВЫЙ МЕТОД В КЛАСС NonogramController (перед методом @RequestMapping("/nonogram/reset")):

@PostMapping("/nonogram/undoStep")
@ResponseBody
public Map<String, Object> undoStepAjax() {
    Map<String, Object> response = new HashMap<>();

    if (board != null && !moveHistory.isEmpty()) {
        String previousState = moveHistory.pop();
        deserializeBoardState(previousState);
        board.autoConfirmLines();
        gameSolved = board.isSolved();
        if (stepsCounter > 0) {
            stepsCounter--;
        }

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
        response.put("error", "No moves to undo");
    }

    return response;
}
