// this part of the code has been modified
// Originally, we added more imports
// However, at the moment they're all commented out

// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
// import java.util.Scanner;
// import java.util.Timer;
// import java.util.TimerTask;
import javax.swing.SwingUtilities;
// line to compile:
// javac Main.java Model.java View.java Controller.java



// TO DO LIST!!!

// Part 1: MVC Seperation
// EVERYTHING HERE IS DONE (99.99% sure), WE'RE ON TO PART 2!

// Part 2: GUI Integration
// Allow model to hold different types of views (DONE!)
// Implement the JFrame + GUI alternate view


// This is the main method for the program, the code has been modified
// To separate the different classes/parts of MVC so that it
// represents the model accurately
public class Main {
    public static void main(String[] args) {
        // Initializing and creating objects below
        BoardModel board = new BoardModel();
        board.setPairs(4);
        board.initializeTiles();
        // TextView view1 = new TextView();
        // GUIView view2 = new GUIView();

        // GameController textController = new GameController(board, view1);
        // GameController guiController = new GameController(board, view2);

        // board.setPairs(4); // Change the number of pairs as per your preference
        // board.initializeTiles();
        // // textController.play();
        // guiController.play();

        //  passing text as an argument for console ver
        if (args.length > 0 && args[0].equalsIgnoreCase("text")) {
            TextView view1 = new TextView();
            GameController textController = new GameController(board, view1);
            textController.play();

        } else {
            SwingUtilities.invokeLater(() -> {
                GUIView view2 = new GUIView();
                GameController guiController = new GameController(board, view2);
                view2.setCtrl(guiController);
                guiController.startGUI();
            });
        }
    }
}
