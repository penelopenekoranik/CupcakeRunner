import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        // Create a JFrame window
        JFrame frame = new JFrame("Text Adventure Game - Static Frame");

        // Set the window size to 800x400
        frame.setSize(800, 400);

        // Close the program when the window is closed
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create a GamePanel and add it to the frame
        GamePanel gamePanel = new GamePanel();
        frame.add(gamePanel);

        // Make the window visible
        frame.setVisible(true);
    }
}
