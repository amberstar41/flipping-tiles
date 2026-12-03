import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;

// This program is for the model aspect of MVC.
// Code has been modified to separate the model section
// of code from the rest of the MVC model. (View and Controller)

// The model of this program contains the BoardModel class, along
// with the Tile class as a ArrayList parameter inside BoardModel.
class Tile {
    private char symbol;
    private boolean flipped;
    private boolean matched;
    private boolean seen;
    // matched and seen parameters have been added to
    // help make calculating matches and points easier

    public Tile(char symbol) {
        this.symbol = symbol;
        this.flipped = false;
        this.matched = false;
        this.seen = false;
    }

    // Getter for symbol
    public char getSymbol() {
        return symbol;
    }

    // Getter for flipped
    public boolean isFlipped() {
        return flipped;
    }

    // Setter for flipped
    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
    }

    // Getter for matched
    public boolean isMatched() {
        return matched;
    }

    // Setter for matched
    public void setMatched(boolean matched) {
        this.matched = matched;
    }

    // Getter for seen
    public boolean isSeen() {
        return seen;
    }

    // Setter for seen
    public void setSeen(boolean seen) {
        this.seen = seen;
    }
}

class BoardModel {
    private List<Tile> tiles;
    private int matchesFound;
    private int flipsRemaining;
    private int playerScore;
    private Timer timer;
    private int secondsElapsed;
    private int gameDuration;
    private boolean firstTilePreviouslySeen;
    private int pairs;
    // firstTilePreviouslySeen and pairs parameters added
    // firstTilePreviouslySeen exists to remember if a repeat
    // select penalty needs to be added
    // pairs exists so the model can let the user select
    // how many pairs of tiles they want to have

    public BoardModel() {
        tiles = new ArrayList<>();
        matchesFound = 0;
        flipsRemaining = 2; // Set the number of allowed flips per turn
        playerScore = 0;
        secondsElapsed = 0;
        gameDuration = 30; // Set the game duration in seconds
        firstTilePreviouslySeen = false;
        pairs = 6; // Set as the default value, changed in Main.java
    }

    // Not all parameters have getters or setters because not all
    // are referenced outside of the BoardModel class

    // Getter for matchesFound
    public int getMatchesFound() {
        return matchesFound;
    }

    // Setter for matchesFound
    public void setMatchesFound(int matches) {
        this.matchesFound = matches;
    }

    // Getter for flipsRemaining
    public int getFlipsRemaining() {
        return flipsRemaining;
    }

    // Setter for flipsRemaining
    public void setFlipsRemaining(int flips) {
        this.flipsRemaining = flips;
    }

    // Getter for playerScore
    public int getPlayerScore() {
        return playerScore;
    }

    // Getter for secondsElapsed
    public int getSecondsElapsed() {
        return secondsElapsed;
    }

    // Setter for secondsElapsed
    public void setSecondsElapsed(int seconds) {
        this.secondsElapsed = seconds;
    }

    // Getter for timer
    public Timer getTimer() {
        return timer;
    }

    // Setter for timer
    public void setTimer(Timer newTimer) {
        this.timer = newTimer;
    }

    // Getter for firstTilePreviouslySeen
    public boolean isFirstTilePreviouslySeen() {
        return firstTilePreviouslySeen;
    }

    // Setter for firstTilePreviouslySeen
    public void setFirstTilePreviouslySeen(boolean seen) {
        this.firstTilePreviouslySeen = seen;
    }

    // Setter for score
    // Made to increment instead of directly set since all
    // outside interactions reference the original score value
    public void addToScore(int points) {
        this.playerScore += points;
    }

    // Getter for gameDuration
    public int getGameDuration() {
        return gameDuration;
    }

    // Getter for tiles
    public List<Tile> getTiles() {
        return tiles;
    }

    // Setter for pairs
    public void setPairs(int pairs) {
        this.pairs = pairs;
    }

    // Parameter of pairs removed since it is now a class parameter
    public void initializeTiles() {
        for (char symbol = 'A'; symbol < 'A' + pairs; symbol++) {
            tiles.add(new Tile(symbol));
            tiles.add(new Tile(symbol));
        }
        Collections.shuffle(tiles);
    }

    // Play method originally here moved to GameController class

    // Method changed to public because of its use in controller
    public boolean checkForMatch(Tile tile) {
        int count = 0;
        for (Tile t : tiles) {
            // added !t.isMatched() here to if statement
            if (t.isFlipped() && !t.isMatched() && t.getSymbol() == tile.getSymbol()) {
                count++;
            }
        }
        return count == 2;
    }

    // DisplayBoard method originally here moved to View interface

    public void resetFlippedTiles() {
        for (Tile tile : tiles) {
            // statement changed from isFlipped to !isMatched
            if (!tile.isMatched()) {
                tile.setFlipped(false);
            }
        }
    }

    public void restartGame() {
        tiles.clear();
        matchesFound = 0;
        flipsRemaining = 2;
        playerScore = 0;
        secondsElapsed = 0;
        firstTilePreviouslySeen = false;
        initializeTiles();
    }

    // Added if statement because of additional usages of the timer
    public void endGame() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}

