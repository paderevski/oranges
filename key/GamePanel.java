import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Main game panel. Handles the game loop, drawing, and input.
 *
 * Game states
 * MENU – start screen, waiting for the player to click Start
 * PLAYING – oranges are falling, player is catching
 * WIN – player caught 42 oranges
 */
public class GamePanel extends JPanel implements ActionListener,
        MouseMotionListener,
        MouseListener {

    // ── Constants ────────────────────────────────────────────────────────────

    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    public static final int WIN_COUNT = 42; // oranges needed to win

    // ── State ─────────────────────────────────────────────────────────────────

    private enum GameState {
        MENU, PLAYING, WIN
    }

    private GameState state;

    // ── Game objects ──────────────────────────────────────────────────────────

    private Player player;
    private ArrayList<Orange> fallingOranges;
    private int caughtCount; // number of oranges successfully caught

    // ── Spawning ──────────────────────────────────────────────────────────────

    private int spawnTimer; // counts frames since last spawn
    private int nextSpawnTime; // frames until next spawn (randomised each time)

    // ── Input ─────────────────────────────────────────────────────────────────

    private int mouseX;

    // ── Images ────────────────────────────────────────────────────────────────

    private Image backgroundImg;
    private Image startImg;
    private Image orangeImg;
    private Image basketImg;

    // Start-button click area (used when no start.png is available too)
    private Rectangle startButton;

    // ── Game loop timer ───────────────────────────────────────────────────────

    private Timer timer;

    // ─────────────────────────────────────────────────────────────────────────
    // Constructor
    // ─────────────────────────────────────────────────────────────────────────

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);

        loadImages();

        // Centre the start button on screen
        int btnW = 200, btnH = 80;
        startButton = new Rectangle((WIDTH - btnW) / 2, (HEIGHT - btnH) / 2, btnW, btnH);

        initGame();

        addMouseMotionListener(this);
        addMouseListener(this);

        timer = new Timer(16, this); // ~60 FPS
        timer.start();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Image loading
    // ─────────────────────────────────────────────────────────────────────────

    private void loadImages() {
        backgroundImg = loadImage("background.png");
        startImg = loadImage("start.png");
        orangeImg = loadImage("orange.png");
        basketImg = loadImage("basket.png");
    }

    /** Loads an image from the "images/" folder next to the compiled classes. */
    private Image loadImage(String filename) {
        try {
            return ImageIO.read(new File("images/" + filename));
        } catch (IOException e) {
            System.out.println("Note: images/" + filename + " not found – using fallback shape.");
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Game initialization / reset
    // ─────────────────────────────────────────────────────────────────────────

    private void initGame() {
        fallingOranges = new ArrayList<>();
        caughtCount = 0;
        mouseX = WIDTH / 2;
        spawnTimer = 0;
        nextSpawnTime = 90; // first orange after 1.5 s

        // Basket sits near the bottom of the screen
        int basketY = HEIGHT - 80;
        player = new Player(WIDTH / 2 - Player.WIDTH / 2, basketY, basketImg);

        state = GameState.MENU;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Game loop (called ~60 times per second by the Timer)
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == GameState.PLAYING) {
            update();
        }
        repaint();
    }

    private void update() {
        // 1. Move the basket to follow the mouse
        player.update(mouseX, WIDTH);

        // 2. Spawn a new orange on a random interval
        spawnTimer++;
        if (spawnTimer >= nextSpawnTime) {
            spawnTimer = 0;
            nextSpawnTime = 60 + (int) (Math.random() * 60); // 1-2 s between spawns
            int spawnX = (int) (Math.random() * (WIDTH - Orange.SIZE));
            fallingOranges.add(new Orange(spawnX, orangeImg));
        }

        // 3. Move each orange and check whether it should be caught or removed
        Iterator<Orange> it = fallingOranges.iterator();
        while (it.hasNext()) {
            Orange orange = it.next();
            orange.update();

            // The y-coordinate where the NEXT orange should land:
            // basket top minus the height of all oranges already stacked.
            int stackTop = player.getY() - caughtCount * Orange.SIZE;

            boolean reachedStack = orange.getBottom() >= stackTop;
            boolean alignedWithBasket = player.containsX(orange.getCenterX());

            if (reachedStack && alignedWithBasket) {
                // Orange lands in the basket (or on top of the stack)
                caughtCount++;
                it.remove();

                if (caughtCount >= WIN_COUNT) {
                    state = GameState.WIN;
                }

            } else if (orange.isOffScreen(HEIGHT)) {
                // Orange missed – remove it silently (no penalty)
                it.remove();
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Drawing
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Background
        if (backgroundImg != null) {
            g.drawImage(backgroundImg, 0, 0, WIDTH, HEIGHT, null);
        } else {
            g.setColor(new Color(135, 206, 235)); // sky blue fallback
            g.fillRect(0, 0, WIDTH, HEIGHT);
        }

        switch (state) {
            case MENU:
                drawMenu(g);
                break;
            case PLAYING:
                drawGame(g);
                break;
            case WIN:
                drawGame(g);
                drawWinScreen(g);
                break;
        }
    }

    /** Draws the start screen with the clickable Start button. */
    private void drawMenu(Graphics g) {
        if (startImg != null) {
            g.drawImage(startImg,
                    startButton.x, startButton.y,
                    startButton.width, startButton.height, null);
        } else {
            // Fallback green button
            g.setColor(new Color(50, 180, 50));
            g.fillRoundRect(startButton.x, startButton.y,
                    startButton.width, startButton.height, 20, 20);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 32));
            FontMetrics fm = g.getFontMetrics();
            String text = "START";
            g.drawString(text,
                    startButton.x + (startButton.width - fm.stringWidth(text)) / 2,
                    startButton.y + (startButton.height + fm.getAscent()) / 2 - 4);
        }
    }

    /**
     * Draws the in-game scene: falling oranges, the stack, the basket, and the
     * score.
     */
    private void drawGame(Graphics g) {
        // Draw oranges that are still falling
        for (Orange orange : fallingOranges) {
            orange.draw(g);
        }

        // Draw the caught-orange stack (centered over the basket, growing upward)
        int stackX = player.getX() + (Player.WIDTH - Orange.SIZE) / 2;
        for (int i = 0; i < caughtCount; i++) {
            int stackY = player.getY() - (i + 1) * Orange.SIZE;
            if (orangeImg != null) {
                g.drawImage(orangeImg, stackX, stackY, Orange.SIZE, Orange.SIZE, null);
            } else {
                g.setColor(Color.ORANGE);
                g.fillOval(stackX, stackY, Orange.SIZE, Orange.SIZE);
                g.setColor(Color.DARK_GRAY);
                g.drawOval(stackX, stackY, Orange.SIZE, Orange.SIZE);
            }
        }

        // Draw the basket on top of everything
        player.draw(g);

        // Draw the score in the top-left corner
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 22));
        g.drawString("Caught: " + caughtCount + " / " + WIN_COUNT, 15, 35);
    }

    /** Draws the win overlay with a "play again" prompt. */
    private void drawWinScreen(Graphics g) {
        // Semi-transparent dark overlay
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // "YOU WIN!" headline
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String win = "YOU WIN!";
        g.drawString(win, (WIDTH - fm.stringWidth(win)) / 2, HEIGHT / 2 - 20);

        // Subtitle
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 28));
        fm = g.getFontMetrics();
        String sub = "You caught all 42 oranges!";
        g.drawString(sub, (WIDTH - fm.stringWidth(sub)) / 2, HEIGHT / 2 + 40);

        // Play-again hint
        g.setFont(new Font("Arial", Font.PLAIN, 22));
        fm = g.getFontMetrics();
        String again = "Click to play again";
        g.drawString(again, (WIDTH - fm.stringWidth(again)) / 2, HEIGHT / 2 + 90);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Mouse input
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (state == GameState.MENU && startButton.contains(e.getPoint())) {
            state = GameState.PLAYING;
        } else if (state == GameState.WIN) {
            initGame();
            state = GameState.PLAYING;
        }
    }

    // Required but unused MouseListener methods
    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }
}
