package spaceshooter;

import java.awt.Color;
import java.awt.Graphics;

// Bullet IS-A GameObject
public class Bullet extends GameObject {

    public Bullet(int x, int y) {
        super(x, y, 6, 16, 10);   // width 6, height 16, speed 10
    }

    // Move straight up
    public void update() {
        setY(getY() - getSpeed());
    }

    // Bright yellow rectangle
    public void draw(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillRect(getX(), getY(), getWidth(), getHeight());
    }

    // True when the bullet has left the top of the screen
    public boolean isOffScreen() {
        return getY() + getHeight() < 0;
    }
}
