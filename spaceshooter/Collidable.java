package spaceshooter;

import java.awt.Rectangle;

// INTERFACE: any object that can collide must be able to give its hitbox.
public interface Collidable {
    Rectangle getBounds();
}
