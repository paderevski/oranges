import java.awt.*;

/**
 * Represents the player's basket.
 * The basket is locked to a fixed y position and follows the mouse in x.
 */
public class Player {

    public static final int WIDTH  = 110; // basket width in pixels
    public static final int HEIGHT =  55; // basket height in pixels

    private int x, y;
    private Image image;

    public Player(int startX, int startY, Image image) {
        this.x = startX;
        this.y = startY;
        this.image = image;
    }

    /**
     * Center the basket on the mouse x position.
     * Clamps so the basket never leaves the screen.
     */
    public void update(int mouseX, int screenWidth) {
        x = mouseX - WIDTH / 2;
        if (x < 0)                    x = 0;
        if (x + WIDTH > screenWidth)  x = screenWidth - WIDTH;
    }

    /** Draw the basket at its current position. */
    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, WIDTH, HEIGHT, null);
        } else {
            // Fallback: a simple brown basket shape
            g.setColor(new Color(139, 90, 43));
            g.fillRect(x, y + 10, WIDTH, HEIGHT - 10);
            g.setColor(new Color(101, 67, 33));
            g.drawRect(x, y + 10, WIDTH, HEIGHT - 10);
            g.drawLine(x, y + 10, x + WIDTH / 2, y);
            g.drawLine(x + WIDTH, y + 10, x + WIDTH / 2, y);
        }
    }

    /** Returns true if the given x coordinate falls inside the basket's width. */
    public boolean containsX(int px) {
        return px >= x && px <= x + WIDTH;
    }

    // --- Getters ---

    public int getX() { return x; }
    public int getY() { return y; }
}
