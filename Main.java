// All other important statements have been moved to the other java files
// Only SwingUtilities is used in the main functions
import java.util.Scanner;
import javax.swing.SwingUtilities;

// line to compile:
// javac Main.java Model.java View.java Controller.java



// This is the main method for the program, the code has been modified to separate
// separate the different classes/parts of MVC so that it represents the model accurately
// After this seperation of the layers, additional views could be added such as gui
public class Main {
    public static void main(String[] args) {
        
        // statement to check for correct cla amount
        if (args.length != 1) {
            System.out.println("Error! Please run with exactly 1 command line argument.");
            return;
        }

        if (!(args[0].equalsIgnoreCase("text") || args[0].equalsIgnoreCase("gui"))) {
            System.out.println("Error! Please enter either \"text\" or \"view\" as an argument.");
            return;
        }

        // Prompts the user how many pairs they want
        Scanner firstScanner = new Scanner(System.in);
        System.out.print("How many pairs of tiles would you like to play with? ");
        int wantedPairs = firstScanner.nextInt();

        // Initializing and creating objects below
        BoardModel board = new BoardModel();
        board.setPairs(wantedPairs);
        board.initializeTiles();

        // passing text as an argument for console version
        if (args[0].equalsIgnoreCase("text")) {
            TextView view = new TextView();
            GameController textController = new GameController(board, view);
            textController.play();

        // passing gui as an argument for interactive version
        } else if (args[0].equalsIgnoreCase("gui"))  {
            SwingUtilities.invokeLater(() -> {
                GUIView view = new GUIView();
                GameController guiController = new GameController(board, view);
                view.setController(guiController);
                guiController.play();
            });
        }
        firstScanner.close();
    }
}
