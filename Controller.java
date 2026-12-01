// The imported libraries below have been commented out
// This is a change from the original code
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
// import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;

// The code below is for the controller in the MVC model
class GameController {

    BoardModel model;
    View view;

    public GameController(BoardModel model, View view) {
        this.model = model;
        this.view = view;
    }

    public void startTimer() {
        model.setTimer(new Timer());
        model.getTimer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                model.setSecondsElapsed(model.getSecondsElapsed() + 1);
                if (model.getSecondsElapsed() >= model.getGameDuration()) {
                    view.loseGameOver(model.getPlayerScore());
                    model.endGame();
                }
            }
        }, 1000, 1000);
    }

    public void play() {
        startTimer();
        
        // this section of code has been modified and moved to controller
        while (model.getMatchesFound() < model.getTiles().size() / 2) {

            view.displayBoard(model.getPlayerScore(), model.getTiles());

            if (control()) {
                continue;
            } else {
                return;
            }

        }

        view.winGameOver(model.getPlayerScore(), model.getTiles(), model.getSecondsElapsed());
        model.endGame();
    }

    public void restart() {
        view.restartMessage();
        model.endGame();
        model.restartGame();
        startTimer();
    }

    public void quit() {
        view.quitMessage();
        model.endGame();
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
            view.matchFoundWithPoints(10);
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

            view.noMatchWithPenalty(penalty);

            // Shows both flipped cards for a second so it doesnt
            // reset immediately, so you can see both letters.
            view.displayBoard(model.getPlayerScore(), model.getTiles());
            try {
                Thread.sleep(1500); // Pause 1.5 seconds so you can see the 2nd card
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            model.resetFlippedTiles();
            model.setFlipsRemaining(2); // Reset the flips remaining for the next turn
            model.setFirstTilePreviouslySeen(false);
        } else {
            view.noMatchWithPenalty(0);
        }
    }

    public boolean control() {
        String input = view.getInput();

        if (input.equalsIgnoreCase("q")) {
            quit();
            return false;
        } else if (input.equalsIgnoreCase("r")) {
            restart();
            return true;
        }

        int tileIndex;
        if (view.validTileCheck(input, model.getTiles())) {
            tileIndex = Integer.parseInt(input);
            Tile tile = model.getTiles().get(tileIndex);
            flipTile(tile);
        }
        return true;
    }
}
