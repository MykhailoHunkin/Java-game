// ФАЙЛ: NonogramController.java
// ДОБАВИТЬ В КЛАСС NonogramController (после строки с private boolean timerExpired = false;):

    private int stepsCounter = 0;

// ДОБАВИТЬ В МЕТОД resetGame() (после строки timerExpired = false;):
    stepsCounter = 0;

// ДОБАВИТЬ В МЕТОД toggleCellAjax() (после строки board.toggleCell(row, column);):
    stepsCounter++;

// ДОБАВИТЬ В МЕТОД nonogram() (в блоке if (board != null && row != null && column != null)):
    model.addAttribute("stepsCounter", stepsCounter);

// ДА, И В КОНЦЕ МЕТОДА nonogram() где добавляется board в model:
    if (board != null) {
        model.addAttribute("stepsCounter", stepsCounter);
    }

// GETTER (добавить в конец класса):
    public int getStepsCounter() {
        return stepsCounter;
    }
