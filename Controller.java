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
    private javax.swing.Timer guiTimer;
    private javax.swing.Timer mismatchTimer;
    private boolean guiGameOvr;
    private boolean txtGameOvr;

    public GameController(BoardModel model, View view) {
        this.model = model;
        this.view = view;
        guiGameOvr = false;
        txtGameOvr = false;
    }

    public void startTimer() {
        txtGameOvr = false;
        model.setTimer(new Timer());
        model.getTimer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                model.setSecondsElapsed(model.getSecondsElapsed() + 1);
                if (model.getSecondsElapsed() >= model.getGameDuration()) {
                    txtGameOvr = true;
                    model.endGame();
                    view.loseGameOver(model.getPlayerScore());
                }
            }
        }, 1000, 1000);
    }

    // start gui ver
    private void startGUI() {
        guiGameOvr = false;
        model.setSecondsElapsed(0);

        view.displayBoard(model.getPlayerScore(), model.getTiles());
        updateGuiTime();

        guiTimer = new javax.swing.Timer(1000, e -> {
            model.setSecondsElapsed(model.getSecondsElapsed() + 1);
            updateGuiTime();

            if (model.getSecondsElapsed() >= model.getGameDuration()) {
                guiTimer.stop();
                guiGameOvr = true;
                view.loseGameOver(model.getPlayerScore());
            }
        });

        guiTimer.start();
        
    }

    private void updateGuiTime() {
        if (view instanceof GUIView) {
            ((GUIView) view).updateTime(model.getSecondsElapsed());
        }
    }

    public void play() {
        if (view.getClass() == GUIView.class) {
            startGUI();
            return;
        }

        startTimer();
        
        // this section of code has been modified and moved to controller
        while (!txtGameOvr && model.getMatchesFound() < model.getTiles().size() / 2) {

            view.displayBoard(model.getPlayerScore(), model.getTiles());

            if (!control()) {
                return;
            } 
        }

        if (txtGameOvr) {
            return;
        }

        view.winGameOver(model.getPlayerScore(), model.getTiles(), model.getSecondsElapsed());
        model.endGame();
    }

    // should be called when button is clicked in gui ver
    public void handleGuiClick(int tileIndex) {
        if (guiGameOvr || model.getSecondsElapsed() >= model.getGameDuration()) {
            return;
        }
        if (mismatchTimer != null && mismatchTimer.isRunning()) {
            return;

        }

        if (tileIndex < 0 || tileIndex >= model.getTiles().size()) {
            return;
        }

        Tile tile = model.getTiles().get(tileIndex);

        if (tile.isFlipped() || tile.isMatched()) {
            return;
        }

        flipTile(tile);

        view.displayBoard(model.getPlayerScore(), model.getTiles());

        if (mismatchTimer != null && mismatchTimer.isRunning()) {
            ((GUIView) view).setBoard(false);
        }
        if (model.getMatchesFound() == model.getTiles().size() / 2) {
            finishGuiWin();
        }
    }

    private void finishGuiWin() {
        guiGameOvr = true;
        if (guiTimer != null) {
            guiTimer.stop();
        }

        view.winGameOver(model.getPlayerScore(), model.getTiles(), model.getSecondsElapsed());
    }

    public void restart() {
        // view.restartMessage();
        // model.endGame();
        // model.restartGame();
        // startTimer();
        stopGuiTimers();
        model.endGame();
        model.restartGame();

        guiGameOvr = false;
        view.restartMessage();

        if (view instanceof GUIView) {
            startGUI();
        } else {
            startTimer();
        }
    }


    public void quit() {
        // view.quitMessage();
        // model.endGame();
        stopGuiTimers();
        model.endGame();
        view.quitMessage();
    }

    private void stopGuiTimers() {
        if (guiTimer != null) {
            guiTimer.stop();
            guiTimer = null;
        }

        if (mismatchTimer != null) {
            mismatchTimer.stop();
            mismatchTimer = null;
        }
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
            model.setFirstTilePreviouslySeen(false);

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

            if (view instanceof GUIView) {
                mismatchTimer = new javax.swing.Timer(1500, e -> {
                    model.resetFlippedTiles();
                    model.setFlipsRemaining(2);
                    model.setFirstTilePreviouslySeen(false);

                    mismatchTimer.stop();
                    mismatchTimer = null;

                    view.displayBoard(model.getPlayerScore(), model.getTiles());
                });

                mismatchTimer.setRepeats(false);
                mismatchTimer.start();
                ((GUIView)view).setBoard(false);
            } else {
                 try {
                    Thread.sleep(1500); // Pause 1.5 seconds so you can see the 2nd card
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                  }

                  model.resetFlippedTiles();
                  model.setFlipsRemaining(2);
                  model.setFirstTilePreviouslySeen(false);
            }
        } 
    }

    public boolean control() {
        if (txtGameOvr) {
            return false;
        }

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

