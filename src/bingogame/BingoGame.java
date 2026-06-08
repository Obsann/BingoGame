/*
 * BingoGame.java — Main entry point for the GUI Bingo game.
 * Sets look and feel and launches the GameWindow interface.
 */
package bingogame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Swing GUI Bingo game.
 * Sets the system look and feel and launches the main application frame.
 *
 * @author hp
 */
public class BingoGame {

    /**
     * Main method — launches the GUI.
     *
     * @param args command line arguments (unused)
     */
    public static void main(String[] args) {
        // Set System Look and Feel for nice windows integration
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to standard Look and Feel if system fails
        }

        // Launch the application window on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                GameWindow window = new GameWindow();
                window.show();
            }
        });
    }
}
