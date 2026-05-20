import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel {
    private Timer gameTimer;
    private int frameCount = 0;
    private ArrayList<int[]> obstacles;
    private Random random;
    private int lastSpawnX = 700;
    private static final int GROUND_HEIGHT = 60;
    private static final int SKY_COLOR_VALUE = 200;
    private static final int SPAWN_THRESHOLD = 400;
    private static final int CUPCAKE_X = 100;
    private static final int OBSTACLE_REMOVAL_THRESHOLD = -100;
    private static final int TYPE_SINGLE_CHERRY = 0;
    private static final int TYPE_TRIPLE_CHERRY = 1;
    private static final int TYPE_CLOUD = 2;

    private double scrollSpeed = 5.0;
    private static final double MAX_SPEED = 12.0;
    private static final double SPEED_INCREMENT = 0.001;
    private int cupcakeY = 0;
    private int jumpVelocity = 0;

    public GamePanel() {
        setBackground(new Color(SKY_COLOR_VALUE, SKY_COLOR_VALUE, SKY_COLOR_VALUE));
        setFocusable(true);
        obstacles = new ArrayList<>();
        random = new Random();
        spawnObstacle();
        gameTimer = new Timer(16, e -> {
            update();
            repaint();
        });
        gameTimer.start();

        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                // Only jump if cupcake is on the ground (cupcakeY == 0)
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_SPACE && cupcakeY == 0) {
                    jumpVelocity = -18; // Negative = upward
                }
            }
        });
    }

    private void update() {
        for (int[] obstacle : obstacles) {
            obstacle[1] -= (int) scrollSpeed;
        }
        obstacles.removeIf(obstacle -> obstacle[1] < OBSTACLE_REMOVAL_THRESHOLD);
        if (!obstacles.isEmpty()) {
            int maxX = -1;
            for (int[] obstacle : obstacles) {
                if (obstacle[1] > maxX) {
                    maxX = obstacle[1];
                }
            }
            lastSpawnX = maxX;
        }
        if (lastSpawnX < SPAWN_THRESHOLD) {
            spawnObstacle();
        }
        frameCount++;

        // Gradually increase scroll speed up to MAX_SPEED
        scrollSpeed = Math.min(scrollSpeed + SPEED_INCREMENT, MAX_SPEED);

        // Jump physics: apply gravity and move cupcake
        jumpVelocity += 2; // Gravity pulls down each frame
        cupcakeY += jumpVelocity;

        // Clamp to ground: don't let cupcake go below ground
        if (cupcakeY > 0) {
            cupcakeY = 0;
            jumpVelocity = 0;
        }
    }

    private void spawnObstacle() {
        int type = random.nextInt(3);
        int x = getWidth();
        int y;
        if (type == TYPE_CLOUD) {
            y = 80;
        } else {
            y = getHeight() - GROUND_HEIGHT - 30;
        }
        int[] newObstacle = {type, x, y};
        obstacles.add(newObstacle);
        lastSpawnX = x;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(50, 50, 50));
        g.fillRect(0, getHeight() - GROUND_HEIGHT, getWidth(), GROUND_HEIGHT);
        g.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(0, getHeight() - GROUND_HEIGHT, getWidth(), getHeight() - GROUND_HEIGHT);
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
        drawCupcake(g2d);
    }

    private void drawCupcake(Graphics2D g) {
        int x = CUPCAKE_X;
        int groundY = getHeight() - GROUND_HEIGHT;
        int wrapperBottomY = groundY + cupcakeY;
        int[] wrapperXPoints = {x - 20, x + 20, x + 15, x - 15};
        int[] wrapperYPoints = {wrapperBottomY - 40, wrapperBottomY - 40, wrapperBottomY, wrapperBottomY};
        g.setColor(new Color(180, 100, 50));
        g.fillPolygon(wrapperXPoints, wrapperYPoints, 4);
        g.setColor(new Color(120, 70, 40));
        g.setStroke(new BasicStroke(1));
        for (int i = 0; i < 5; i++) {
            int lineX = x - 18 + (i * 8);
            g.drawLine(lineX, wrapperBottomY - 40, lineX, wrapperBottomY);
        }
        g.setColor(new Color(255, 150, 200));
        g.fillOval(x - 18, wrapperBottomY - 60, 36, 50);
        g.setColor(new Color(220, 100, 150));
        g.setStroke(new BasicStroke(2));
        g.drawArc(x - 15, wrapperBottomY - 55, 30, 30, 0, 180);
        g.setColor(Color.RED);
        int cherryX = x;
        int cherryY = wrapperBottomY - 60;
        g.fillOval(cherryX - 8, cherryY - 8, 16, 16);
        g.setColor(new Color(34, 139, 34));
        g.setStroke(new BasicStroke(2));
        g.drawLine(cherryX, cherryY, cherryX, cherryY - 8);
        int legWidth = 6;
        int legHeight = 15;
        int legLeftX = x - 10;
        int legRightX = x + 4;
        int legPhase = (frameCount / 4) % 2;
        g.setColor(new Color(180, 100, 50));
        if (legPhase == 0) {
            g.fillRect(legLeftX, wrapperBottomY - legHeight - 3, legWidth, legHeight);
            g.fillRect(legRightX, wrapperBottomY - legHeight + 3, legWidth, legHeight);
        } else {
            g.fillRect(legLeftX, wrapperBottomY - legHeight + 3, legWidth, legHeight);
            g.fillRect(legRightX, wrapperBottomY - legHeight - 3, legWidth, legHeight);
        }
    }

    private void drawCherry(Graphics2D g, int x, int y) {
        g.setColor(new Color(160, 20, 20));
        int radius = 15;
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g.setColor(new Color(34, 139, 34));
        g.setStroke(new BasicStroke(2));
        g.drawLine(x, y - radius, x, y - radius - 12);
    }

    private void drawTripleCherry(Graphics2D g, int x, int y) {
        int offset = 20;
        drawCherry(g, x - offset, y);
        drawCherry(g, x, y);
        drawCherry(g, x + offset, y);
    }

    private void drawCloud(Graphics2D g, int x, int y) {
        g.setColor(new Color(220, 220, 220));
        g.fillOval(x - 25, y - 15, 50, 30);
        g.fillOval(x - 45, y - 5, 35, 25);
        g.fillOval(x + 20, y - 5, 35, 25);
        g.setColor(new Color(180, 180, 180));
        g.setStroke(new BasicStroke(1));
        g.drawOval(x - 25, y - 15, 50, 30);
        g.drawOval(x - 45, y - 5, 35, 25);
        g.drawOval(x + 20, y - 5, 35, 25);
    }
}