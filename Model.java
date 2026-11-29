import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
// import java.util.Scanner;
import java.util.Timer;
// import java.util.TimerTask;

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

// BY THE END OF THIS, ALL NON GETTERS AND SETTERS SHOULD BE IN CONTROLLER

class BoardModel {
    private List<Tile> tiles;
    private int matchesFound;
    private int flipsRemaining;
    private int playerScore;
    private Timer timer;
    private int secondsElapsed;
    private int gameDuration;
    private boolean firstTilePreviouslySeen;

    public BoardModel() {
        tiles = new ArrayList<>();
        matchesFound = 0;
        flipsRemaining = 2; // Set the number of allowed flips per turn
        playerScore = 0;
        secondsElapsed = 0;
        gameDuration = 120; // Set the game duration in seconds INCREASED FOR TESTING
        firstTilePreviouslySeen = false;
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

    // EVERYTHING BELOW NEEDS TO BE PUT IN CONTROLLER!

    public void initializeTiles(int pairs) {
        for (char symbol = 'A'; symbol < 'A' + pairs; symbol++) {
            tiles.add(new Tile(symbol));
            tiles.add(new Tile(symbol));
        }
        Collections.shuffle(tiles);
    }

    // HUGE block of code here moved to controller

    public boolean checkForMatch(Tile tile) {
        int count = 0;
        for (Tile t : tiles) {
            if (t.isFlipped() && !t.isMatched() && t.getSymbol() == tile.getSymbol()) {
                count++;
            }
        }
        return count == 2;
    }

    // private void displayBoard()
    // this got exactly 1-1 moved to viewer class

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
        initializeTiles(6); // Change the number of pairs as per your preference
    }

    public void endGame() {
        timer.cancel();
    }
}
