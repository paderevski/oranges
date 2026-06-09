import javax.swing.*;

/**
 * Entry point.  Creates the window and starts the game.
 */
public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Orange Catcher");
        GamePanel panel = new GamePanel();

        frame.add(panel);
        frame.pack();                                          // size the window to fit the panel
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);                    // centre on screen
        frame.setResizable(false);
        frame.setVisible(true);
    }
}
