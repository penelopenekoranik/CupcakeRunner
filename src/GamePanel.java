import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;

public class GamePanel extends JPanel {

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw sky blue background
        g.setColor(new Color(135, 206, 235)); // Sky blue
        g.fillRect(0, 0, getWidth(), getHeight());

        // Draw ground line/rectangle at the bottom (grass green)
        g.setColor(new Color(34, 139, 34)); // Forest green
        g.fillRect(0, getHeight() - 60, getWidth(), 60);

        // Draw separator line between sky and ground
        g.setColor(Color.BLACK);
        g.drawLine(0, getHeight() - 60, getWidth(), getHeight() - 60);

        // Draw cupcake (bottom-left)
        drawCupcake(g, 100, getHeight() - 100);

        // Draw strawberry (bottom-right)
        drawStrawberry(g, 700, getHeight() - 100);
    }

    // Helper method to draw a cupcake using Graphics primitives
    private void drawCupcake(Graphics g, int x, int y) {
        // Cupcake wrapper (brown rectangle)
        g.setColor(new Color(139, 69, 19)); // Saddle brown
        g.fillRect(x - 25, y, 50, 40);

        // Wrapper vertical detail lines
        g.setColor(new Color(101, 50, 15)); // Darker brown
        g.drawLine(x - 15, y, x - 15, y + 40);
        g.drawLine(x + 5, y, x + 5, y + 40);

        // Frosting (pink/red semi-circle on top - using arc/oval)
        g.setColor(new Color(255, 105, 180)); // Hot pink
        g.fillOval(x - 30, y - 35, 60, 45);

        // Frosting swirl detail (darker pink arc)
        g.setColor(new Color(220, 20, 60)); // Crimson
        g.drawArc(x - 28, y - 30, 56, 40, 0, 180);
    }

    // Helper method to draw a strawberry using Graphics primitives
    private void drawStrawberry(Graphics g, int x, int y) {
        // Strawberry body (red oval)
        g.setColor(new Color(220, 20, 60)); // Crimson red
        g.fillOval(x - 20, y, 40, 45);

        // Strawberry leaf (small green triangle/arc at top)
        g.setColor(new Color(34, 139, 34)); // Forest green
        int[] leafXPoints = {x - 8, x + 8, x};
        int[] leafYPoints = {y - 5, y - 5, y - 15};
        g.fillPolygon(leafXPoints, leafYPoints, 3);

        // Small leaf detail on left
        int[] leftLeafX = {x - 15, x - 10, x - 12};
        int[] leftLeafY = {y - 8, y - 5, y - 12};
        g.fillPolygon(leftLeafX, leftLeafY, 3);

        // Small leaf detail on right
        int[] rightLeafX = {x + 15, x + 10, x + 12};
        int[] rightLeafY = {y - 8, y - 5, y - 12};
        g.fillPolygon(rightLeafX, rightLeafY, 3);

        // Strawberry seeds (small yellow circles)
        g.setColor(new Color(255, 215, 0)); // Gold
        g.fillOval(x - 12, y + 8, 4, 4);
        g.fillOval(x - 2, y + 8, 4, 4);
        g.fillOval(x + 8, y + 8, 4, 4);
        g.fillOval(x - 12, y + 20, 4, 4);
        g.fillOval(x - 2, y + 20, 4, 4);
        g.fillOval(x + 8, y + 20, 4, 4);
        g.fillOval(x - 7, y + 14, 4, 4);
        g.fillOval(x + 3, y + 14, 4, 4);
    }
}
