package spaceshooter;

import java.awt.Color;
import java.awt.Graphics;

// Purple armored enemy: slower, 2 HP, 25 points
public class ArmoredEnemy extends Enemy {

    public ArmoredEnemy(int x, int y, int speed) {
        super(x, y, 44, 40, speed, 2, 25);
    }

    // POLYMORPHISM: color changes when damaged
    public void draw(Graphics g) {
        if (getHp() == 2) {
            g.setColor(new Color(128, 0, 160));     // dark purple (full health)
        } else {
            g.setColor(new Color(210, 120, 240));   // light purple (damaged)
        }
        g.fillRect(getX(), getY(), getWidth(), getHeight());

        // two little "eyes"
        g.setColor(Color.BLACK);
        g.fillOval(getX() + 8, getY() + 12, 8, 8);
        g.fillOval(getX() + getWidth() - 16, getY() + 12, 8, 8);
    }
}
