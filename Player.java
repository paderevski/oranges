import java.awt.*;

/**
 * Represents the player's basket.
 * The basket is locked to a fixed y position and follows the mouse in x.
 */
public class Player {

    public static final int WIDTH = 110; // basket width in pixels
    public static final int HEIGHT = 55; // basket height in pixels

    //// !!!! create int fields x,y and Image image

    //// !!!! create a constructor that sets x,y and Image

    /**
     * Center the basket on the mouse x position.
     * Clamps so the basket never leaves the screen.
     */
    public void update(int mouseX, int screenWidth) {
        x = mouseX - WIDTH / 2;
        if (x < 0)
            x = 0;
        if (x + WIDTH > screenWidth)
            x = screenWidth - WIDTH;
    }

    /** !!!! Draw the basket at its current position. */
    /* see Orange for an example */
    public void draw(Graphics g) {
        /// draw orange here!
    }

    /** Returns true if the given x coordinate falls inside the basket's width. */
    public boolean containsX(int px) {
        /// !!!! check is the x value 'px' is in the basket
    }

    // --- Getters ---

    // !!!! write getters for x and y getX, getY
}
