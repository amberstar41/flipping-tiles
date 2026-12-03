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

// Redoing this section - V
class GUIView implements View {
    private JFrame frame;
    private JPanel boardJPanel;
    private JLabel scorLabel;
    private JLabel timeLabel;
    private JLabel messagLabel;
    private List<JButton> buttons;
    private GameController controller;
    public GUIView() {
        buttons = new ArrayList<>();
    }

    // connecting to controller
    public void setCtrl (GameController controller) {
        this.controller = controller;
    }

    // creating game window
    private void setUpFrame(List<Tile> tiles) {
        // frame.setSize(800, 600);
        frame = new JFrame("Memory Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));
        // frame.setLayout(new GridLayout(2, 4, 10, 10));

        // score and timer displayed at top
        JPanel topPanel = new JPanel(new GridLayout(1, 2));
        scorLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        timeLabel = new JLabel("Time: 0 seconds", SwingConstants.CENTER);

        topPanel.add(scorLabel);
        topPanel.add(timeLabel);
        frame.add(topPanel, BorderLayout.NORTH);

        // creating card buttons
        int col = 4;
        int rows = (tiles.size() + col - 1) / col;

        boardJPanel = new JPanel(new GridLayout(rows, col, 10, 10));

        for (int i = 0; i < tiles.size(); i++) {
            // JButton button = new JButton("[" + i + "]");
            final int tileIndex = i;

            JButton button = new JButton("?");

            button.addActionListener(e -> {
                if (controller != null) {
                    controller.handleGuiClick(tileIndex);
                }
                // System.out.println("Button clicked!");
                // set tile flipped here
            });

            // frame.add(button);
            // panels.add(button);
            buttons.add(button);
            boardJPanel.add(button);
        }
        frame.add(boardJPanel, BorderLayout.CENTER);
        // initilized = true;

        // message and controls at bottom
        JPanel bottoJPanel = new JPanel(new GridLayout(2, 1));
        messagLabel = new JLabel("Choose a card to begin!", SwingConstants.CENTER);
        JPanel controls = new JPanel();
        JButton restarButton = new JButton("Restart");
        JButton quitButton = new JButton("Quit");
        restarButton.addActionListener(e -> controller.restart());
        quitButton.addActionListener(e -> controller.quit());
        controls.add(restarButton);
        controls.add(quitButton);

        bottoJPanel.add(messagLabel);
        bottoJPanel.add(controls);

        frame.add(bottoJPanel, BorderLayout.SOUTH);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
    }

    // update board when card is flipped
     public void displayBoard(int score, List<Tile> tiles) {
        // if (!initilized) {
        //     setUpFrame(tiles);
        // }
        if (frame == null) {
            setUpFrame(tiles);
        }
        scorLabel.setText("Score: " + score);

        for (int i = 0; i < tiles.size(); i++) {
            Tile tile = tiles.get(i);
            JButton button = buttons.get(i);

            if (tile.isFlipped() || tile.isMatched()) {
                // char symbol = tile.getSymbol();
                // panels.get(i).setText(String.valueOf(symbol));
                button.setText(String.valueOf(tile.getSymbol()));
            } else {
                // panels.get(i).setText(String.valueOf("[" + i + "]"));
                button.setText("?");
            }
            button.setEnabled(!tile.isFlipped() && !tile.isMatched());
        }
        frame.setVisible(true);
    }

    public void updateTime(int seconds) {
        if (timeLabel != null) {
            timeLabel.setText("Time: " + seconds + " seconds");

        }
    }

    public void setMsg(String message) {
        if (messagLabel != null) {
            messagLabel.setText(message);
        }
    }

    public void setBoard(boolean enable) {
        for (JButton button : buttons) {
            button.setEnabled(enable);
        }
    }

    public void winGameOver(int score, List<Tile> tiles, int time) {
        displayBoard(score, tiles);

        JOptionPane.showMessageDialog(frame, "Congrats! You found all the matches! \n"
            + "Final score: " + score + "\nTime: " + time + " seconds", "You Win!",
            JOptionPane.INFORMATION_MESSAGE);

        // System.out.println("Testing GUIView.winGameOver()");
    }

    public void loseGameOver(int score) {
        JOptionPane.showMessageDialog(frame, "Time's up! \nFinal score: " + score,
        "Game Over!", JOptionPane.INFORMATION_MESSAGE);
        setBoard(false);
        // System.out.println("Testing GUIView.loseGameOver()");
    }

    public void quitMessage() {
        if (frame != null) {
            frame.dispose();
        }
        // System.out.println("Testing GUIView.quitMessage()");
    }

    public void restartMessage() {
        setMsg("Game restarted. Find the matching pairs!");
        // System.out.println("Testing GUIView.restartMessage()");
    }

    public void matchFoundWithPoints(int points) {
        setMsg("Match found! +" + points + " points!");
        // System.out.println("Testing GUIView.matchFoundWithPoints()");
    }

    public void noMatchWithPenalty(int penalty) {
        if (penalty > 0) {
            setMsg("No match! -" + penalty + " points!");
        } else {
            setMsg("No match, please try again");
        }
        // System.out.println("Testing GUIView.noMatchWithPenalty()");
    }

    //  using button clicks instead of console input
    public boolean validTileCheck(Object input, List<Tile> tiles) {
        // System.out.println("Testing GUIView.validTileCheck()");
        // int tileIndex = Integer.parseInt(input.toString());
        // if (tiles.get(tileIndex).isFlipped()) {
        //     System.out.println("Returning Output: false");
        //     return false;
        // } else {
        //     System.out.println("Returning Output: true");
        //     return true;
        // }
        try {
            int index = Integer.parseInt(input.toString());

            return index >= 0 && index < tiles.size() && !tiles.get(index).isFlipped()
            && !tiles.get(index).isMatched();
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
    }

    public String getInput() {
        // should wait here until it recieves an action
        // System.out.println("Testing GUIView.getInput()");
        // System.out.println("Returning Output: 0");
        // return "0"; // dummy value, might break things
        return "";
    }

}
