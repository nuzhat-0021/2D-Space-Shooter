package spaceshooter;

import java.awt.Color;
import java.awt.Graphics;

// Red scout: fast, 1 HP, 10 points
public class ScoutEnemy extends Enemy {

    public ScoutEnemy(int x, int y, int speed) {
        super(x, y, 36, 36, speed, 1, 10);
    }

    // POLYMORPHISM: same method name as other enemies, different drawing
    public void draw(Graphics g) {
        g.setColor(Color.RED);
        int x = getX();
        int y = getY();
        int[] xs = { x, x + getWidth(), x + getWidth() / 2 };
        int[] ys = { y, y, y + getHeight() };
        g.fillPolygon(xs, ys, 3);   // triangle pointing down
    }
}
