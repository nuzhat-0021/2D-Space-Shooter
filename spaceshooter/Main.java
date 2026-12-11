package spaceshooter;

import javax.swing.JFrame;

// Entry point: creates the window and adds the game panel
public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Space Shooter");
        GamePanel panel = new GamePanel();

        frame.add(panel);
        frame.pack();                              // size window to the panel (600 x 750)
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);         // center on screen
        frame.setVisible(true);
        panel.requestFocusInWindow();              // so key presses reach the panel
    }
}
