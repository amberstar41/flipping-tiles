public interface View {
    void displayBoard(BoardModel model);

    void loseGameOver(BoardModel model);
    void winGameOver(BoardModel model);

    void quitMessage();
    void restartMessage();

    void matchFoundWithPoints(int points);
    void noMatchWithPenalty(int penalty);

    void errorNotTile();
    void errorBadTile();
    void errorUsedTile();
}

// this is the view secion of the architecture
// this section of code has been modified
class TextView implements View {
    public void displayBoard(BoardModel model) {
        System.out.println("\n------- Memory Game -------");
        // Display the score and the board
        System.out.println("Score: " + model.getPlayerScore());
        System.out.print("   ");
        for (int i = 0; i < model.getTiles().size(); i++) {
            System.out.print(i + "\t");
        }
        System.out.println();
        for (int i = 0; i < model.getTiles().size(); i++) {
            if (i % 6 == 0) {
                System.out.println();
                System.out.print(i / 6 + "  ");
            }
            Tile tile = model.getTiles().get(i);
            if (tile.isFlipped()) {
                System.out.print(tile.getSymbol() + "\t");
            } else {
                System.out.print("[" + i + "]\t");
            }
        }
        System.out.println("\n---------------------------");
        System.out.println("Enter the tile number to flip, 'q' to quit, or 'r' to restart: ");
    }

    public void loseGameOver(BoardModel model) {
        System.out.println("Time's up! Game over.");
        System.out.println("Your final score: " + model.getPlayerScore());
    }

    public void winGameOver(BoardModel model) {
        displayBoard(model);
        System.out.println("Congratulations! You found all the matches.");
        System.out.println("Your final score: " + model.getPlayerScore());
        System.out.println("Time elapsed: " + model.getSecondsElapsed() + " seconds");
    }

    public void quitMessage() {
        System.out.println("Quitting the game. Goodbye!");
    }

    public void restartMessage() {
        System.out.println("Restarting the game...");
    }

    public void matchFoundWithPoints(int points) {
        System.out.println("Match found! +" + points + " points!");
    }

    public void noMatchWithPenalty(int penalty) {
        if (penalty > 0) {
            System.out.println("No match! Missed seen card(s): -" + penalty + " points.");
        } else {
            System.out.println("No match. Try again.");
        }
    }

    public void errorNotTile() {
        System.out.println("Invalid input. Please enter a tile number.");
    }

    public void errorBadTile() {
        System.out.println("Invalid tile number. Please enter a valid tile number.");
    }

    public void errorUsedTile() {
        System.out.println("Tile already flipped. Try again.");
    }
}

class GUIView implements View {
    public void displayBoard(BoardModel model) {
        System.out.println("Testing GUIView.displayboard()");
    }

    public void loseGameOver(BoardModel model) {
        System.out.println("Testing GUIView.loseGameOver()");
    }

    public void winGameOver(BoardModel model) {
        System.out.println("Testing GUIView.winGameOver()");
    }

    public void quitMessage() {
        System.out.println("Testing GUIView.quitMessage()");
    }

    public void restartMessage() {
        System.out.println("Testing GUIView.restartMessage()");
    }

    public void matchFoundWithPoints(int points) {
        System.out.println("Testing GUIView.matchFoundWithPoints()");
    }

    public void noMatchWithPenalty(int penalty) {
        System.out.println("Testing GUIView.noMatchWithPenalty()");
    }

    public void errorNotTile() {
        System.out.println("Testing GUIView.errorNotTile()");
    }

    public void errorBadTile() {
        System.out.println("Testing GUIView.errorBadTile()");
    }

    public void errorUsedTile() {
        System.out.println("Testing GUIView.errorUsedTile()");
    }

}
