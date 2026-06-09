import java.awt.*;

/**
 * Represents a single orange that falls from the top of the screen.
 */
public class Orange {

    public static final int SIZE = 10; // width and height in pixels

    private int x, y;
    private int speed;
    private Image image;

    public Orange(int x, Image image) {
        this.x = x;
        this.y = -SIZE; // start just above the visible screen
        this.speed = 2 + (int) (Math.random() * 4); // random speed 2-5 px/frame
        this.image = image;
    }

    /** Move the orange down by its speed. Called once per frame. */
    public void update() {
        y += speed;
    }

    /** Draw the orange at its current position. */
    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, SIZE, SIZE, null);
        } else {
            // Fallback: draw a filled circle
            g.setColor(Color.ORANGE);
            g.fillOval(x, y, SIZE, SIZE);
            g.setColor(Color.DARK_GRAY);
            g.drawOval(x, y, SIZE, SIZE);
        }
    }

    /** Returns true when the orange has scrolled completely off the bottom. */
    public boolean isOffScreen(int screenHeight) {
        return y > screenHeight;
    }

    // --- Getters ---

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /** Bottom edge of the orange (used for landing/collision checks). */
    public int getBottom() {
        return y + SIZE;
    }

    /** Horizontal center of the orange. */
    public int getCenterX() {
        return x + SIZE / 2;
    }
}
