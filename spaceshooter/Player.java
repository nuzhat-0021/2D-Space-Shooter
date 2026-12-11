package spaceshooter;

import java.awt.Color;
import java.awt.Graphics;

// Player IS-A GameObject (INHERITANCE)
public class Player extends GameObject {

    private int lives;             // starts at 3
    private boolean movingLeft;    // true while LEFT arrow is held
    private boolean movingRight;   // true while RIGHT arrow is held

    public Player() {
        // x=275, y=660, width=50, height=40, speed=6
        super(275, 660, 50, 40, 6);
        lives = 3;
        movingLeft = false;
        movingRight = false;
    }

    public int getLives() { return lives; }
    public void loseLife() { lives--; }

    public void setMovingLeft(boolean movingLeft) { this.movingLeft = movingLeft; }
    public void setMovingRight(boolean movingRight) { this.movingRight = movingRight; }

    // Move left/right depending on the key flags
    public void update() {
        if (movingLeft) {
            setX(getX() - getSpeed());
        }
        if (movingRight) {
            setX(getX() + getSpeed());
        }
        // Keep the ship inside the screen (0 to 600 - width)
        if (getX() < 0) {
            setX(0);
        }
        if (getX() > 600 - getWidth()) {
            setX(600 - getWidth());
        }
    }

    // Draw a cyan ship using a polygon (arrays of x and y points)
    public void draw(Graphics g) {
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();

        g.setColor(Color.CYAN);
        int[] xs = { x + w / 2, x + w, x + w / 2 + 8, x + w / 2 - 8, x };
        int[] ys = { y, y + h, y + h - 10, y + h - 10, y + h };
        g.fillPolygon(xs, ys, 5);

        // small white cockpit
        g.setColor(Color.WHITE);
        g.fillOval(x + w / 2 - 5, y + 14, 10, 12);
    }
}
