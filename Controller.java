// Original imports moved from Main
import java.util.Timer;
import java.util.TimerTask;

// The controller class is made to act as an abstraction layer between
// the model and different views. It sends information recieved from the
// view class, interprets it, then makes changes to the model, ultimately
// sending the new model back to the view. This continues to happen while
// the game is being played.
class GameController {

    // Controller holds model and view
    private BoardModel model;
    private View view;

    // The seperate timers are to help with displaying information.
    // The first timer acts as the main timer to see how long the game
    // runs for. The mismatchTimer runs to show the user the user an
    // incorrect match of tiles before resetting them.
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

    // This appeared in multiple different places in the code,
    // so it got condenced into a single method to be called
    // elsewhere in the controller class.
    public void startTimer() {
        txtGameOvr = false;
        // Block below directly copied from original, unmodified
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

    // Constantly update the timer
    private void updateGuiTime() {
        if (view instanceof GUIView) {
            ((GUIView) view).updateTime(model.getSecondsElapsed());
        }
    }

    // The first method that is called once the game starts.
    // Once this is called, the method breaks apart based on the view
    // type to determine what to do next. Then it starts running the
    // game loop until the user stops the game.
    public void play() {

        // Portion for the GUIView
        // Setup the controller to be ready to recieve input and
        // start the game loop using gui
        if (view instanceof GUIView) {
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

        // Portion for the TextView
        // Setup the controller to be ready to recieve input and
        // start the game loop using terminal input
        } else if (view instanceof TextView) {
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
            // model.endGame();
            model.getTimer().cancel();
            control();
        }
    }

    // This is the method called whenever any of the tile buttons
    // are clicked. The method recieves the index of the button,
    // which is used to get the index of the associated tile.
    public void handleGuiClick(int tileIndex) {
        
        // Catches states where the user should not be able to click tiles
        if (guiGameOvr || model.getSecondsElapsed() >= model.getGameDuration()) {
            return;
        }
        if (mismatchTimer != null && mismatchTimer.isRunning()) {
            return;
        }
        if (tileIndex < 0 || tileIndex >= model.getTiles().size()) {
            return;
        }

        // Use the tile index to recieves specific tile
        Tile tile = model.getTiles().get(tileIndex);

        // If the tile is invalid (already flipped), end early
        if (tile.isFlipped() || tile.isMatched()) {
            return;
        }

        flipTile(tile);

        // Update after change has been made to the model
        view.displayBoard(model.getPlayerScore(), model.getTiles());
        if (mismatchTimer != null && mismatchTimer.isRunning()) {
            ((GUIView) view).setBoard(false);
        }
        if (model.getMatchesFound() == model.getTiles().size() / 2) {
            finishGuiWin();
        }
    }

    // Additional method needed when the gui version exists
    // the game loop after a win state. This is needed because
    // of the additional flags and timers used by the gui.
    private void finishGuiWin() {
        guiGameOvr = true;
        if (guiTimer != null) {
            guiTimer.stop();
        }
        view.winGameOver(model.getPlayerScore(), model.getTiles(), model.getSecondsElapsed());
    }

    // Restart method that tells the model and view to run their restart methods
    public void restart() {
        stopGuiTimers();
        model.endGame();
        model.restartGame();

        guiGameOvr = false;
        view.restartMessage();

        play();
    }

    // Quit method that tells the model and view to run their restart methods
    public void quit() {
        stopGuiTimers();
        model.endGame();
        view.quitMessage();
    }

    // Method to stop the additional gui timers at the end of the game.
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

    // The original play method was large, handling many different things,
    // so this got taken out and made a seperate method.
    // Additionally, the functionality behind repeat tile score penalties
    // are calculated here.
    public void flipTile(Tile tile) {
        
        // Don't flip tile if its matched
        if (tile.isMatched()) {
            return;
        } 

        // Check if this tile was already seen before this flip
        boolean wasAlreadySeen = tile.isSeen();
        if (model.getFlipsRemaining() == 2) {
            model.setFirstTilePreviouslySeen(wasAlreadySeen);
        }

        // Set flipped status along with marking it as seen
        tile.setFlipped(true);
        tile.setSeen(true);

        model.setFlipsRemaining(model.getFlipsRemaining() - 1);

        if (model.checkForMatch(tile)) {
            view.matchFoundWithPoints(10);
            model.setMatchesFound(model.getMatchesFound() + 1);
            model.addToScore(10); // points earned only if card match

            for (Tile t : model.getTiles()) {
                if (t.isFlipped() && t.getSymbol() == tile.getSymbol()) {
                    t.setMatched(true);
                }
            }

            model.setFlipsRemaining(2);
            model.setFirstTilePreviouslySeen(false);

        // When you run out of flips, made both selections
        } else if (model.getFlipsRemaining() == 0) {
            // Deduct points only if seen cards are not correctly matched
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

            // Gui execution
            if (view instanceof GUIView) {
                GuiMisMatch();
            // Text execution
            } else {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                model.resetFlippedTiles();
                model.setFlipsRemaining(2);
                model.setFirstTilePreviouslySeen(false);
            }
        } 
    }

    // Breaking flip tiles into two methods since I made it
    // because of a really long original method
    private void GuiMisMatch() {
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
    }

    // The main control method that gets looped during the text view.
    // This method calls for and recieves user input, then tries to flip that tile.
    public boolean control() {
        if (txtGameOvr) {
            return false;
        }

        TextView textView = ((TextView) view);
        String input = textView.getInput();

        // If user input is a command and not a tile
        if (input.equalsIgnoreCase("q")) {
            quit();
            return false;
        } else if (input.equalsIgnoreCase("r")) {
            restart();
            return true;
        }

        // If it is a tile, flip that tile
        int tileIndex;
        if (view.validTileCheck(input, model.getTiles())) {
            tileIndex = Integer.parseInt(input);
            Tile tile = model.getTiles().get(tileIndex);
            flipTile(tile);
        }
        return true;
    }
}
