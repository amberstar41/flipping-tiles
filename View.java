import java.util.ArrayList;
// import java.util.Collections;
import java.util.List;
import java.util.Scanner;
// import java.util.Timer;
// import java.util.TimerTask;

import javax.swing.*;
import java.awt.*;

// This is the View part of the MVC model
// The original program has been modified so that
// the code for View is separate from the other aspects
// of the MVC model (Controller, Model)
// This part of the program is also being used to
// setup the base for the Jframe code our team plans to
// use for the GUI
public interface View {
    void displayBoard(int score, List<Tile> tiles);

    void winGameOver(int score, List<Tile> tiles, int time);
    void loseGameOver(int score);

    void quitMessage();
    void restartMessage();

    void matchFoundWithPoints(int points);
    void noMatchWithPenalty(int penalty);

    boolean validTileCheck(Object input, List<Tile> tiles);

    String getInput();

}

// this is the view secion of the architecture
// this section of code has been modified
class TextView implements View {

    private Scanner scanner = new Scanner(System.in);

    public void displayBoard(int score, List<Tile> tiles) {
        System.out.println("\n------- Memory Game -------");
        // Display the score and the board
        System.out.println("Score: " + score);
        System.out.print("   ");
        for (int i = 0; i < tiles.size() / 2; i++) {
            System.out.print(i + "\t");
        }
        System.out.println();
        for (int i = 0; i < tiles.size(); i++) {
            if (i % (tiles.size() / 2) == 0) {
                System.out.println();
                System.out.print(i / (tiles.size() / 2) + "  ");
            }
            Tile tile = tiles.get(i);
            if (tile.isFlipped()) {
                System.out.print(tile.getSymbol() + "\t");
            } else {
                System.out.print("[" + i + "]\t");
            }
        }
        System.out.println("\n---------------------------");
        System.out.println("Enter the tile number to flip, 'q' to quit, or 'r' to restart: ");
    }

    public void winGameOver(int score, List<Tile> tiles, int time) {
        displayBoard(score, tiles);
        System.out.println("Congratulations! You found all the matches.");
        System.out.println("Your final score: " + score);
        System.out.println("Time elapsed: " + time + " seconds");
    }

    public void loseGameOver(int score) {
        System.out.println("Time's up! Game over.");
        System.out.println("Your final score: " + score);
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

    public boolean validTileCheck(Object input, List<Tile> tiles) {
        int tileIndex;
        try {
           tileIndex = Integer.parseInt(input.toString());
        } catch (NumberFormatException | NullPointerException e) {
            System.out.println("Invalid input. Please enter a tile number.");
            return false;
        }

        if (tileIndex < 0 || tileIndex >= tiles.size()) {
            System.out.println("Invalid tile number. Please enter a valid tile number.");
            return false;
        }
        Tile tile = tiles.get(tileIndex);
        if (tile.isFlipped()) {
            System.out.println("Tile already flipped. Try again.");
            return false;
        }
        return true;
    }

    public String getInput() {
        return scanner.nextLine();
    }
}

class GUIView implements View {

    boolean initilized = false;
    private JFrame frame = new JFrame("Memory Game");
    private List<JButton> panels = new ArrayList<>();

    public void displayBoard(int score, List<Tile> tiles) {
        if (!initilized) {
            setUpFrame(tiles);
        }
        for (int i = 0; i < tiles.size(); i++) {
            Tile tile = tiles.get(i);
            if (tile.isFlipped()) {
                char symbol = tile.getSymbol();
                panels.get(i).setText(String.valueOf(symbol));
            } else {
                panels.get(i).setText(String.valueOf("[" + i + "]"));
            }
        }
        frame.setVisible(true);
    }

    public void winGameOver(int score, List<Tile> tiles, int time) {
        System.out.println("Testing GUIView.winGameOver()");
    }

    public void loseGameOver(int score) {
        System.out.println("Testing GUIView.loseGameOver()");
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

    public boolean validTileCheck(Object input, List<Tile> tiles) {
        System.out.println("Testing GUIView.validTileCheck()");
        int tileIndex = Integer.parseInt(input.toString());
        if (tiles.get(tileIndex).isFlipped()) {
            System.out.println("Returning Output: false");
            return false;
        } else {
            System.out.println("Returning Output: true");
            return true;
        }
    }

    public String getInput() {
        // should wait here until it recieves an action
        System.out.println("Testing GUIView.getInput()");
        System.out.println("Returning Output: 0");
        return "0"; // dummy value, might break things
    }

    private void setUpFrame(List<Tile> tiles) {
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(2, 4, 10, 10));

        for (int i = 0; i < tiles.size(); i++) {
            JButton button = new JButton("[" + i + "]");

            button.addActionListener(e -> {
                System.out.println("Button clicked!");
                // set tile flipped here
            });

            frame.add(button);
            panels.add(button);
        }
        initilized = true;
    }
}
