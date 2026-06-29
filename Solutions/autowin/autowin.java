// ФАЙЛ: Board.java
// ДОБАВИТЬ МЕТОД В КЛАСС Board (в конец класса):

public void autoSolve() {
    for (int r = 0; r < rows; r++) {
        for (int c = 0; c < cols; c++) {
            Cell cell = cells[r][c];

            Hint rowHint = rowHints[r];
            Hint colHint = colHints[c];

            if (rowHint != null && colHint != null) {
                if (shouldBeFilled(r, c)) {
                    cell.setState(CellState.MARKED);
                }
            }
        }
    }
}

private boolean shouldBeFilled(int r, int c) {

    Hint rowHint = rowHints[r];
    Hint colHint = colHints[c];

    if (rowHint == null || colHint == null) {
        return false;
    }

    int[] rowValues = rowHint.getValues();
    int[] colValues = colHint.getValues();

    return rowValues.length > 0 && colValues.length > 0;
}

// ФАЙЛ: NonogramController.java
// ДОБАВИТЬ НОВЫЙ МЕТОД В КЛАСС NonogramController (перед методом @RequestMapping("/nonogram/reset")):

@PostMapping("/nonogram/autoWin")
@ResponseBody
public Map<String, Object> autoWinAjax() {
    Map<String, Object> response = new HashMap<>();

    if (board != null) {
        moveHistory.push(serializeBoardState());

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                Hint rowHint = board.getRowHints()[r];
                Hint colHint = board.getColHints()[c];

                if (rowHint != null && colHint != null &&
                    cell.getState() == CellState.EMPTY) {
                    cell.setState(CellState.MARKED);
                }
            }
        }

        board.autoConfirmLines();
        gameSolved = true;
        stepsCounter++;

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
