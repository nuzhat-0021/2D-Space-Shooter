package spaceshooter;

// Abstract enemy: shared code for ScoutEnemy and ArmoredEnemy.
// Enemy IS-A GameObject. draw() is still abstract, so each enemy draws itself differently.
public abstract class Enemy extends GameObject {

    private int hp;       // hit points left
    private int points;   // score awarded when destroyed

    public Enemy(int x, int y, int width, int height, int speed, int hp, int points) {
        super(x, y, width, height, speed);
        this.hp = hp;
        this.points = points;
    }

    public int getHp() { return hp; }
    public int getPoints() { return points; }

    // Called when a bullet hits this enemy
    public void takeHit() {
        hp--;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    // All enemies move down every frame
    public void update() {
        setY(getY() + getSpeed());
    }
}
