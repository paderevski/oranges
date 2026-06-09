import java.awt.*;

/**
 * Represents a single orange that falls from the top of the screen.
 */
public class Orange {

    public static final int SIZE = 10; // width and height in pixels

    // !!!! create fields for position (x,y) and speed -- integers
    // create an Image field "image" to store the image

    // !!!!! CONSTRUCTOR
    // takes an X position and an Image
    // sets x,y coordinates on screen, and a random speed (pixels per frame)
    // initializes the image field
    public Orange(int x, Image image) {

    }

    /** Move the orange down by its speed. Called once per frame. */
    public void update() {
        y += speed;
    }

    /** Draw the orange at its current position. */
    public void draw(Graphics g) {
        g.drawImage(image, x, y, SIZE, SIZE, null);
    }

    /** Returns true when the orange has scrolled completely off the bottom. */
    public boolean isOffScreen(int screenHeight) {
        /// !!!!! check if the orange is off the bottom of the screen return true if it is
    }

    // --- Getters ---

    // !!!! WRITE getX and getY

    /** Bottom edge of the orange (used for landing/collision checks). */
    public int getBottom() {
        return y + SIZE;
    }

    /** Horizontal center of the orange. */
    public int getCenterX() {
        return x + SIZE / 2;
    }
}
