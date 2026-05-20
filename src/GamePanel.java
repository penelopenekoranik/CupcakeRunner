import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * GamePanel.java - Endless Runner Game Version 2
 *
 * This panel manages the game loop, renders the game world, and handles
 * obstacle spawning and movement. The cupcake stays fixed on the left side
 * while obstacles scroll toward it at a constant speed.
 *
 * Game loop runs at ~60fps using a javax.swing.Timer firing every 16ms.
 */
public class GamePanel extends JPanel {
    // Game timing
    private Timer gameTimer;
    private int frameCount = 0; // For leg animation

    // Obstacle management
    private ArrayList<int[]> obstacles; // Each int[] = [type, x, y]
    private Random random;
    private int lastSpawnX = 700; // Track rightmost obstacle for spawning

    // Constants
    private static final int GROUND_HEIGHT = 60;
    private static final int SKY_COLOR_VALUE = 200; // Light grey: (200, 200, 200)
    private static final int SCROLL_SPEED = 5; // Pixels per frame
    private static final int SPAWN_THRESHOLD = 400; // Spawn when rightmost passes midscreen
    private static final int CUPCAKE_X = 100;
    private static final int OBSTACLE_REMOVAL_THRESHOLD = -100;

    // Obstacle type constants
    private static final int TYPE_SINGLE_CHERRY = 0;
    private static final int TYPE_TRIPLE_CHERRY = 1;
    private static final int TYPE_CLOUD = 2;

    /**
     * Constructor - initializes the game panel and starts the game loop
     */
    public GamePanel() {
        setBackground(new Color(SKY_COLOR_VALUE, SKY_COLOR_VALUE, SKY_COLOR_VALUE));
        setFocusable(true);

        obstacles = new ArrayList<>();
        random = new Random();

        // Spawn the first obstacle at game start
        spawnObstacle();

        // Start game loop: fires every 16ms (~60fps)
        gameTimer = new Timer(16, e -> {
            update();
            repaint();
        });
        gameTimer.start();
    }

    /**
     * update() - Called each frame to update game state
     * - Moves all obstacles left by SCROLL_SPEED
     * - Removes obstacles that scroll off the left edge
     * - Spawns new obstacles when conditions are met
     * - Increments frame counter for animation
     */
    private void update() {
        // Move all obstacles left (scrolling effect)
        for (int[] obstacle : obstacles) {
            obstacle[1] -= SCROLL_SPEED; // obstacle[1] is x position
        }

        // Remove obstacles that are completely off-screen
        obstacles.removeIf(obstacle -> obstacle[1] < OBSTACLE_REMOVAL_THRESHOLD);

        // Update lastSpawnX to track the rightmost obstacle
        if (!obstacles.isEmpty()) {
            int maxX = -1;
            for (int[] obstacle : obstacles) {
                if (obstacle[1] > maxX) {
                    maxX = obstacle[1];
                }
            }
            lastSpawnX = maxX;
        }

        // Spawn new obstacle when rightmost passes SPAWN_THRESHOLD
        if (lastSpawnX < SPAWN_THRESHOLD) {
            spawnObstacle();
        }

        // Increment frame counter for leg animation
        frameCount++;
    }

    /**
     * spawnObstacle() - Creates a new random obstacle at the right edge
     * Randomly chooses between single cherry, triple cherry, or cloud
     */
    private void spawnObstacle() {
        int type = random.nextInt(3); // 0, 1, or 2
        int x = getWidth();
        int y;

        // Cloud appears in sky; cherries appear on ground
        if (type == TYPE_CLOUD) {
            y = 80; // Sky position
        } else {
            // Ground position: bottom of visible area minus ground height minus cherry radius
            y = getHeight() - GROUND_HEIGHT - 30;
        }

        int[] newObstacle = {type, x, y};
        obstacles.add(newObstacle);
        lastSpawnX = x;
    }

    /**
     * paintComponent(Graphics g) - Main rendering method
     * Draws the game world in order: background, ground, obstacles, cupcake
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw ground (dark grey/black rectangle at bottom)
        g.setColor(new Color(50, 50, 50)); // Dark grey/black
        g.fillRect(0, getHeight() - GROUND_HEIGHT, getWidth(), GROUND_HEIGHT);

        // Draw ground dividing line (black line separating sky from ground)
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(2));
        g2d.drawLine(0, getHeight() - GROUND_HEIGHT, getWidth(), getHeight() - GROUND_HEIGHT);

        // Draw all obstacles
        for (int[] obstacle : obstacles) {
            int type = obstacle[0];
            int x = obstacle[1];
            int y = obstacle[2];

            switch (type) {
                case TYPE_SINGLE_CHERRY:
                    drawCherry(g2d, x, y);
                    break;
                case TYPE_TRIPLE_CHERRY:
                    drawTripleCherry(g2d, x, y);
                    break;
                case TYPE_CLOUD:
                    drawCloud(g2d, x, y);
                    break;
            }
        }

        // Draw cupcake (with leg animation)
        drawCupcake(g2d);
    }

    /**
     * drawCupcake(Graphics2D g) - Draws an animated cupcake at fixed x position
     *
     * Cupcake composition:
     * - Trapezoid wrapper (wider at top than bottom) in brown with ridge lines
     * - Tall swirled frosting dome on top (pink with darker pink swirl)
     * - Red cherry on the very top
     * - Two alternating leg rectangles for running animation
     */
    private void drawCupcake(Graphics2D g) {
        int x = CUPCAKE_X;
        int groundY = getHeight() - GROUND_HEIGHT;
        int wrapperBottomY = groundY - 50; // Wrapper sits on ground line

        // --- Wrapper (Trapezoid) ---
        // Wider at top, narrower at bottom, brown color with ridges
        int[] wrapperXPoints = {x - 20, x + 20, x + 15, x - 15}; // Top 40px wide, bottom 30px wide
        int[] wrapperYPoints = {wrapperBottomY - 40, wrapperBottomY - 40, wrapperBottomY, wrapperBottomY};
        g.setColor(new Color(180, 100, 50)); // Brown
        g.fillPolygon(wrapperXPoints, wrapperYPoints, 4);

        // Draw wrapper ridge lines (vertical lines for texture)
        g.setColor(new Color(120, 70, 40)); // Darker brown
        g.setStroke(new BasicStroke(1));
        for (int i = 0; i < 5; i++) {
            int lineX = x - 18 + (i * 8);
            g.drawLine(lineX, wrapperBottomY - 40, lineX, wrapperBottomY);
        }

        // --- Frosting (Swirled Dome) ---
        // Tall ellipse in pink with a swirl arc detail in darker pink
        g.setColor(new Color(255, 150, 200)); // Light pink frosting
        g.fillOval(x - 18, wrapperBottomY - 60, 36, 50); // Dome shape

        // Draw swirl arc detail on frosting (darker pink arc)
        g.setColor(new Color(220, 100, 150)); // Darker pink
        g.setStroke(new BasicStroke(2));
        g.drawArc(x - 15, wrapperBottomY - 55, 30, 30, 0, 180); // Arc detail

        // --- Cherry on top ---
        g.setColor(Color.RED);
        int cherryX = x;
        int cherryY = wrapperBottomY - 60;
        g.fillOval(cherryX - 8, cherryY - 8, 16, 16); // Red circle

        // Cherry stem (small green line)
        g.setColor(new Color(34, 139, 34)); // Dark green
        g.setStroke(new BasicStroke(2));
        g.drawLine(cherryX, cherryY, cherryX, cherryY - 8);

        // --- Running Legs (Animation) ---
        // Two alternating brown rectangles that move up/down based on frameCount
        int legWidth = 6;
        int legHeight = 15;
        int legLeftX = x - 10;
        int legRightX = x + 4;

        // Alternate legs based on frameCount: every 4 frames, switch which leg is up
        int legPhase = (frameCount / 4) % 2;

        g.setColor(new Color(180, 100, 50)); // Brown (same as wrapper)

        if (legPhase == 0) {
            // Left leg up, right leg down
            g.fillRect(legLeftX, wrapperBottomY - legHeight - 3, legWidth, legHeight);
            g.fillRect(legRightX, wrapperBottomY - legHeight + 3, legWidth, legHeight);
        } else {
            // Left leg down, right leg up
            g.fillRect(legLeftX, wrapperBottomY - legHeight + 3, legWidth, legHeight);
            g.fillRect(legRightX, wrapperBottomY - legHeight - 3, legWidth, legHeight);
        }
    }

    /**
     * drawCherry(Graphics2D g, int x, int y) - Draws a single cherry
     *
     * Consists of:
     * - One red circle (radius ~15)
     * - A short green stem line on top
     */
    private void drawCherry(Graphics2D g, int x, int y) {
        // Red cherry circle
        g.setColor(Color.RED);
        int radius = 15;
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);

        // Green stem
        g.setColor(new Color(34, 139, 34)); // Dark green
        g.setStroke(new BasicStroke(2));
        g.drawLine(x, y - radius, x, y - radius - 12); // Stem extends upward
    }

    /**
     * drawTripleCherry(Graphics2D g, int x, int y) - Draws three cherries grouped
     *
     * Three red circles with stems arranged in a cluster:
     * - Center cherry at (x, y)
     * - Left cherry offset left
     * - Right cherry offset right
     */
    private void drawTripleCherry(Graphics2D g, int x, int y) {
        int radius = 12;
        int offset = 20; // Horizontal spacing between cherries

        // Left cherry
        drawCherry(g, x - offset, y);

        // Center cherry
        drawCherry(g, x, y);

        // Right cherry
        drawCherry(g, x + offset, y);
    }

    /**
     * drawCloud(Graphics2D g, int x, int y) - Draws a grey/white cloud
     *
     * Cloud is composed of:
     * - One large oval in the center
     * - Two smaller overlapping ovals on the sides
     * Creating a puffy cloud effect
     */
    private void drawCloud(Graphics2D g, int x, int y) {
        // Cloud color: light grey/white
        g.setColor(new Color(220, 220, 220)); // Light grey

        // Large center oval
        g.fillOval(x - 25, y - 15, 50, 30);

        // Left smaller oval (overlapping)
        g.fillOval(x - 45, y - 5, 35, 25);

        // Right smaller oval (overlapping)
        g.fillOval(x + 20, y - 5, 35, 25);

        // Optional: darker grey outline for definition
        g.setColor(new Color(180, 180, 180)); // Medium grey
        g.setStroke(new BasicStroke(1));
        g.drawOval(x - 25, y - 15, 50, 30);
        g.drawOval(x - 45, y - 5, 35, 25);
        g.drawOval(x + 20, y - 5, 35, 25);
    }
}