/**
    This class starts the card game's GUI. It creates the GameGUI and sets up the 800 x 600 window using Swing.

    @author Sean Michael S. Caguiwa
    @version November 23, 2026
*/

import javax.swing.*;

/**
 * Creates the GUI and makes it visible on the Event Dispatch Thread.
*/
public class GameApp {
    
    /**
     * Starts the application.
    */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { // Swing GUIs should be built on Swing's own thread, so invokeLater runs this code there.
            GameGUI gui = new GameGUI();
            gui.setupGUI(800, 600);
        });
    }
}