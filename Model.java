import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
// import java.util.Scanner;
import java.util.Timer;
// import java.util.TimerTask;

// This program is for the model aspect of MVC
// Code has been modified to separate the model section
// of code from the rest of the MVC model (Controller, View)
class Tile {
    private char symbol;
    private boolean flipped;
    private boolean matched;
    private boolean seen;

    public Tile(char symbol) {
        this.symbol = symbol;
        this.flipped = false;
        this.matched = false;
        this.seen = false;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean isFlipped() {
        return flipped;
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean matched) {
        this.matched = matched;
    }

    // Track seen status of each card
    public boolean isSeen() {
        return seen;
    }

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

    public BoardModel() {
        tiles = new ArrayList<>();
        matchesFound = 0;
        flipsRemaining = 2; // Set the number of allowed flips per turn
        playerScore = 0;
        secondsElapsed = 0;
        gameDuration = 60; // Set the game duration in seconds INCREASED FOR TESTING
        firstTilePreviouslySeen = false;
        pairs = 6; // Set as the default value
    }

    // Get matches found
    public int getMatchesFound() {
        return matchesFound;
    }

    // Set matches found
    public void setMatchesFound(int matches) {
        this.matchesFound = matches;
    }

    // Get flips remaining
    public int getFlipsRemaining() {
        return flipsRemaining;
    }

    // Set flips remaining
    public void setFlipsRemaining(int flips) {
        this.flipsRemaining = flips;
    }

    // Get player score
    public int getPlayerScore() {
        return playerScore;
    }

    // Get seconds elapsed
    public int getSecondsElapsed() {
        return secondsElapsed;
    }

    // Set seconds elapsed
    public void setSecondsElapsed(int seconds) {
        this.secondsElapsed = seconds;
    }

    // Get timer
    public Timer getTimer() {
        return timer;
    }

    // Set timer
    public void setTimer(Timer newTimer) {
        this.timer = newTimer;
    }

    // Get FTPS
    public boolean isFirstTilePreviouslySeen() {
        return firstTilePreviouslySeen;
    }

    // Set FTPS
    public void setFirstTilePreviouslySeen(boolean b) {
        this.firstTilePreviouslySeen = b;
    }

    // Add to score
    public void addToScore(int points) {
        this.playerScore += points;
    }

    // Get game dur
    public int getGameDuration() {
        return gameDuration;
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public void setPairs(int pairs) {
        this.pairs = pairs;
    }

    public void initializeTiles() {
        for (char symbol = 'A'; symbol < 'A' + pairs; symbol++) {
            tiles.add(new Tile(symbol));
            tiles.add(new Tile(symbol));
        }
        Collections.shuffle(tiles);
    }

    public boolean checkForMatch(Tile tile) {
        int count = 0;
        for (Tile t : tiles) {
            if (t.isFlipped() && !t.isMatched() && t.getSymbol() == tile.getSymbol()) {
                count++;
            }
        }
        return count == 2;
    }

    public void resetFlippedTiles() {
        for (Tile tile : tiles) {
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

    public void endGame() {
        // timer.cancel();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}

