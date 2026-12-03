// Original imports moved from Main
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
// Added imports to help with gui view
import javax.swing.*;
import java.awt.*;

// This is the View part of the MVC model.
// The original program has been modified so that
// the code for View is separate from the other aspects
// of the MVC model. (Model and Controller)

// This part of the program is also being used to.
// makep the Jframe code our team used for the GUI.

// To make the view implementation easier, an interface got created
// so the different views could have seperate implementations
// under the name method name.
// All repeated methods that both inplementations shared are
// present in the interface.
public interface View {
    void displayBoard(int score, List<Tile> tiles);

    void winGameOver(int score, List<Tile> tiles, int time);
    void loseGameOver(int score);

    void quitMessage();
    void restartMessage();

    void matchFoundWithPoints(int points);
    void noMatchWithPenalty(int penalty);

    boolean validTileCheck(Object input, List<Tile> tiles);

    String getInput(); // this might get removed [@TODO]
}

// This is the text view implementation of the view interface.
// Most of the methods came directly from the original Main method.
class TextView implements View {

    // Scanner object got moved to a paramter so it didn't need
    // to be recreated every time input was read or exist outside view
    private Scanner scanner = new Scanner(System.in);

    // This method got directly copied from the original
    public void displayBoard(int score, List<Tile> tiles) {
        System.out.println("\n------- Memory Game -------");
        System.out.println("Score: " + score);
        System.out.print("   ");

        // For statement changed to have text look better
        // to have correct column numbers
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

    // All text methods had their text directly copied from original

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
        // Added panalty mechanic for repeated tiles
        if (penalty > 0) {
            System.out.println("No match! Missed seen card(s): -" + penalty + " points.");
        } else {
            System.out.println("No match. Try again.");
        }
    }

    // Method to validate if an input is selecting a valid tile,
    // along with returning specific output if it isn't.
    // All errors in tile checks were merged into a single method.
    public boolean validTileCheck(Object input, List<Tile> tiles) {

        // Check if the input is a number
        int tileIndex;
        try {
           tileIndex = Integer.parseInt(input.toString());
        } catch (NumberFormatException | NullPointerException e) {
            System.out.println("Invalid input. Please enter a tile number.");
            return false;
        }

        // Check if the input is in the board size
        if (tileIndex < 0 || tileIndex >= tiles.size()) {
            System.out.println("Invalid tile number. Please enter a valid tile number.");
            return false;
        }
        
        // Check if the input is not already flipped
        Tile tile = tiles.get(tileIndex);
        if (tile.isFlipped()) {
            System.out.println("Tile already flipped. Try again.");
            return false;
        }
        return true;
    }

    // Calls the scanner to be used in the controller
    public String getInput() {
        return scanner.nextLine();
    }
}

// This is the gui view implementation of the view interface.
// None of this is from the original version, all methods made by the team.
class GUIView implements View {
    private JFrame frame;
    private JPanel boardJPanel;
    private JLabel scoreLabel;
    private JLabel timeLabel;
    private JLabel messageLabel;
    private List<JButton> buttons = new ArrayList<>();
    private GameController controller;

    // Connect view back to controller
    public void setController (GameController controller) {
        this.controller = controller;
    }

    // Create the gui frame at the start of the game
    private void setUpFrame(List<Tile> tiles) {
        frame = new JFrame("Memory Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Original tests used grid layout, switched to border layout
        // with grid layouts inside them to help with added components
        // other than the tile buttons.
        frame.setLayout(new BorderLayout(10, 10));

        // Score and timer displayed at top with default values
        JPanel topJPanel = new JPanel(new GridLayout(1, 2));
        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        timeLabel = new JLabel("Time: 0 seconds", SwingConstants.CENTER);
        topJPanel.add(scoreLabel);
        topJPanel.add(timeLabel);
        frame.add(topJPanel, BorderLayout.NORTH);

        // Creating card buttons section
        int col = 4;
        int rows = (tiles.size() + col - 1) / col;

        boardJPanel = new JPanel(new GridLayout(rows, col, 10, 10));

        // Repeat for every needed tile
        for (int i = 0; i < tiles.size(); i++) {
            final int tileIndex = i;

            JButton button = new JButton("?");

            // Call controller method to read input when clicked
            button.addActionListener(e -> {
                if (controller != null) {
                    controller.handleGuiClick(tileIndex);
                }
            });

            buttons.add(button);
            boardJPanel.add(button);
        }
        // Add grid of tiles to the frame's middle
        frame.add(boardJPanel, BorderLayout.CENTER);

        // Message and controls at bottom
        JPanel bottomJPanel = new JPanel(new GridLayout(2, 1));
        messageLabel = new JLabel("Choose a card to begin!", SwingConstants.CENTER); // initial text
        JPanel controls = new JPanel();

        // Make restart and quit buttons
        JButton restartButton = new JButton("Restart");
        JButton quitButton = new JButton("Quit");
        restartButton.addActionListener(e -> controller.restart());
        quitButton.addActionListener(e -> controller.quit());
        controls.add(restartButton);
        controls.add(quitButton);

        // Add message label and control panel
        bottomJPanel.add(messageLabel);
        bottomJPanel.add(controls);
        frame.add(bottomJPanel, BorderLayout.SOUTH);

        // Final initialization of the frame
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
    }

    // Updates the board when card is flipped
     public void displayBoard(int score, List<Tile> tiles) {
        // if the frame doesn't exist, then create a frame
        if (frame == null) {
            setUpFrame(tiles);
        }
        scoreLabel.setText("Score: " + score);

        for (int i = 0; i < tiles.size(); i++) {
            Tile tile = tiles.get(i);
            JButton button = buttons.get(i);

            if (tile.isFlipped() || tile.isMatched()) {
                // read the symbol of each tile
                button.setText(String.valueOf(tile.getSymbol()));
            } else {
                // do not show symbol if not flipped
                button.setText("?");
            }
            button.setEnabled(!tile.isFlipped() && !tile.isMatched());
        }
        frame.setVisible(true);
    }

    // Setter for the timer label
    public void updateTime(int seconds) {
        if (timeLabel != null) {
            timeLabel.setText("Time: " + seconds + " seconds");
        }
    }

    // Setter for the text message at the bottom of the screen
    public void setMsg(String message) {
        if (messageLabel != null) {
            messageLabel.setText(message);
        }
    }

    // Method to easily enable or disable all buttons on the board
    public void setBoard(boolean enable) {
        for (JButton button : buttons) {
            button.setEnabled(enable);
        }
    }

    // Pop up command when the player wins the game
    public void winGameOver(int score, List<Tile> tiles, int time) {
        displayBoard(score, tiles);

        JOptionPane.showMessageDialog(frame, "Congrats! You found all the matches! \n"
            + "Final score: " + score + "\nTime: " + time + " seconds", "You Win!",
            JOptionPane.INFORMATION_MESSAGE);

    }

    // Pop up command when the player loses the game
    public void loseGameOver(int score) {
        JOptionPane.showMessageDialog(frame, "Time's up! \nFinal score: " + score,
        "Game Over!", JOptionPane.INFORMATION_MESSAGE);
        // Disable all tiles since the game is stopped
        setBoard(false);
    }

    // Remove the frame when quit is called
    public void quitMessage() {
        if (frame != null) {
            frame.dispose();
        }
    }

    // Set text when restart is called
    public void restartMessage() {
        setMsg("Game restarted. Find the matching pairs!");
    }

    // Display method for when the user finds a match
    public void matchFoundWithPoints(int points) {
        setMsg("Match found! +" + points + " points!");
    }

    // Display method for when the user does not find a match
    public void noMatchWithPenalty(int penalty) {
        if (penalty > 0) {
            setMsg("No match! -" + penalty + " points!");
        } else {
            setMsg("No match, Please try again.");
        }
    }

    // Method to check if a tile is a valid choice
    // Most of logic is similar to text view without the text output
    public boolean validTileCheck(Object input, List<Tile> tiles) {
        try {
            int index = Integer.parseInt(input.toString());

            return index >= 0 && index < tiles.size() && !tiles.get(index).isFlipped()
            && !tiles.get(index).isMatched();
        } catch (NumberFormatException | NullPointerException e) {
            // Theoretically should never get here because input it recieves from
            // an index already the same size the tile ArrayList
            return false;
        }
    }

    // Placeholder method required by interface
    public String getInput() {
        return "";
    }
}
