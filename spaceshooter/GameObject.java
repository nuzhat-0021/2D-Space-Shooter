package spaceshooter;

import java.awt.Graphics;
import java.awt.Rectangle;

// ABSTRACT parent class for everything drawn on screen.
// Implements the Collidable interface.
public abstract class GameObject implements Collidable {

    // ENCAPSULATION: fields are private, so other classes must use getters/setters
    private int x;
    private int y;
    private int width;
    private int height;
    private int speed;

    // Constructor: sets starting values
    public GameObject(int x, int y, int width, int height, int speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    // ----- Getters -----
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getSpeed() { return speed; }

    // ----- Setters -----
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    public void setWidth(int width) {
        if (width > 0) {          // basic check: width must be positive
            this.width = width;
        }
    }

    public void setHeight(int height) {
        if (height > 0) {         // basic check: height must be positive
            this.height = height;
        }
    }

    public void setSpeed(int speed) {
        if (speed >= 0) {         // basic check: speed cannot be negative
            this.speed = speed;
        }
    }

    // Hitbox used for collision detection
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    // ABSTRACT methods: every child class MUST write its own version
    public abstract void update();
    public abstract void draw(Graphics g);
}
