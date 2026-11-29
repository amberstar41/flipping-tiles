// this part of the code has been modified
// added more imports

// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;

// line to compile:
// javac Main.java Model.java View.java



// TO DO LIST!!!

// Part 1: MVC Seperation
// Move remaining non getters/setters from model to controller
// Move anything with output from controller to view

// Part 2: GUI Integration
// Allow model to hold different types of views (done)
// ??? Idk after that but implement the JFrame stuff



// this is the controller for the code
// this section of code has been modified
class GameController {

    BoardModel model;
    View view;

    public GameController(BoardModel model, View view) {
        this.model = model;
        this.view = view;
    }

    public void play() {
        Scanner scanner = new Scanner(System.in);
        Timer timer = new Timer();
        model.setTimer(timer);
        model.getTimer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                model.setSecondsElapsed(model.getSecondsElapsed() + 1);
                if (model.getSecondsElapsed() >= model.getGameDuration()) {
                    view.loseGameOver(model);
                    model.endGame();
                }
            }
        }, 1000, 1000);

        // this section of code has been modified and moved to controller
        while (model.getMatchesFound() < model.getTiles().size() / 2) {

            view.displayBoard(model);

            if (control(scanner)) {
                continue;
            } else {
                return;
            }

        }

        scanner.close();
        view.winGameOver(model);
        model.endGame();
    }

    public void quit() {
        System.out.println("Quitting the game. Goodbye!");
        model.endGame();
        model.getTimer().cancel();
    }

    public void restart() {
        System.out.println("Restarting the game...");
        model.getTimer().cancel();
        model.restartGame();
        Timer timer = new Timer();
        model.setTimer(timer);
        model.getTimer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                model.setSecondsElapsed(model.getSecondsElapsed() + 1);
                if (model.getSecondsElapsed() >= model.getGameDuration()) {
                    System.out.println("Time's up! Game over.");
                    model.endGame();
                }
            }
        }, 1000, 1000);
    }

    public void flipTile(Tile tile) {
        if (tile.isMatched()) {
            return;
        }

        // Check if this tile was ALREADY seen before this flip
        boolean wasAlreadySeen = tile.isSeen();
        if (model.getFlipsRemaining() == 2) {
            model.setFirstTilePreviouslySeen(wasAlreadySeen);
        }

        tile.setFlipped(true);
        // seen status
        tile.setSeen(true);
        model.setFlipsRemaining(model.getFlipsRemaining() - 1);
        if (model.checkForMatch(tile)) {
            System.out.println("Match found! +10 points!");
            model.setMatchesFound(model.getMatchesFound() + 1);
            model.addToScore(10); // points earned only if card match

            for (Tile t : model.getTiles()) {
                if (t.isFlipped() &&
                        t.getSymbol() == tile.getSymbol()) {
                    t.setMatched(true);
                }
            }
            model.setFlipsRemaining(2);

        } else if (model.getFlipsRemaining() == 0) {
            // Deduct points ONLY if seen cards are not correctly matched
            int penalty = 0;
            if (model.isFirstTilePreviouslySeen()) {
                penalty += 2;
            }
            if (wasAlreadySeen) {
                penalty += 2;
            }
            model.addToScore(-penalty);

            if (penalty > 0) {
                System.out.println("No match! Missed seen card(s): -" + penalty + " points.");
            } else {
                System.out.println("No match. Out of flips. Next turn.");
            }

            // Shows both flipped cards for a second so it doesnt
            // reset immediately, so you can see both letters.
            view.displayBoard(model);
            try {
                Thread.sleep(1500); // Pause 1.5 seconds so you can see the 2nd card
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            model.resetFlippedTiles();
            model.setFlipsRemaining(2); // Reset the flips remaining for the next turn
            model.setFirstTilePreviouslySeen(false);
        } else {
            System.out.println("No match. Try again.");
        }
    }

    public boolean control(Scanner scanner) {
        String input = scanner.nextLine();
        if (input.equalsIgnoreCase("q")) {
            quit();
            return false;
        } else if (input.equalsIgnoreCase("r")) {
            restart();
            return true;
        }
        int tileIndex;
        try {
            tileIndex = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a tile number.");
            return true;
        }
        if (tileIndex < 0 || tileIndex >= model.getTiles().size()) {
            System.out.println("Invalid tile number. Please enter a valid tile number.");
            return true;
        }
        Tile tile = model.getTiles().get(tileIndex);
        if (tile.isFlipped()) {
            System.out.println("Tile already flipped. Try again.");
        } else {
            flipTile(tile);
        }
        return true;
    }
}



public class Main {
    public static void main(String[] args) {
        
        BoardModel game = new BoardModel();
        TextView view1 = new TextView();
        GUIView view2 = new GUIView();

        GameController controller = new GameController(game, view1);
        // GameController controller = new GameController(game, view2);

        game.initializeTiles(6); // Change the number of pairs as per your preference
        controller.play();
    }
}
