package spaceshooter;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import javax.swing.JPanel;
import javax.swing.Timer;

// The game screen. ActionListener = timer ticks, KeyListener = keyboard.
public class GamePanel extends JPanel implements ActionListener, KeyListener {

    // ----- Game state constants -----
    private static final int START = 0;
    private static final int PLAYING = 1;
    private static final int GAME_OVER = 2;
    private int state = START;

    // ----- Game objects -----
    private Player player;
    private ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    private ArrayList<Enemy> enemies = new ArrayList<Enemy>();   // holds Scout AND Armored (polymorphism)

    // ----- Starfield (two arrays of coordinates) -----
    private int[] starX = new int[50];
    private int[] starY = new int[50];

    // ----- Game info -----
    private int score = 0;
    private int wave = 1;
    private int highScore = 0;
    private boolean shooting = false;   // true while SPACE is held
    private int shootCooldown = 0;      // frames to wait before next shot

    private Random random = new Random();
    private Timer timer;

    public GamePanel() {
        setPreferredSize(new Dimension(600, 750));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        // place stars at random positions
        for (int i = 0; i < starX.length; i++) {
            starX[i] = random.nextInt(600);
            starY[i] = random.nextInt(750);
        }

        loadHighScore();

        timer = new Timer(16, this);   // calls actionPerformed about every 16 ms
        timer.start();
    }

    // ================= FILE I/O =================

    // Read the high score from highscore.txt
    private void loadHighScore() {
        try {
            Scanner sc = new Scanner(new File("highscore.txt"));
            if (sc.hasNextInt()) {
                highScore = sc.nextInt();
            }
            sc.close();
        } catch (IOException e) {
            // File does not exist yet (first run): just start with 0
            highScore = 0;
        }
    }

    // Write the high score to highscore.txt
    private void saveHighScore() {
        try {
            FileWriter fw = new FileWriter("highscore.txt");
            fw.write("" + highScore);
            fw.close();
        } catch (IOException e) {
            System.out.println("Could not save high score: " + e.getMessage());
        }
    }

    // ================= GAME SETUP =================

    private void startGame() {
        player = new Player();
        bullets.clear();
        enemies.clear();
        score = 0;
        wave = 1;
        shooting = false;
        shootCooldown = 0;
        spawnWave();
        state = PLAYING;
    }

    // Create enemies above the screen; later waves are a bit faster
    private void spawnWave() {
        int count = 5 + wave;                 // more enemies each wave
        int scoutSpeed = 3 + (wave - 1) / 2;  // faster scouts
        int armoredSpeed = 1 + (wave - 1) / 3;
        if (armoredSpeed < 1) {
            armoredSpeed = 1;
        }

        for (int i = 0; i < count; i++) {
            int x = random.nextInt(540) + 10;
            int y = -40 - i * 70;             // stagger them above the screen
            if (random.nextInt(3) == 0) {
                enemies.add(new ArmoredEnemy(x, y, armoredSpeed));
            } else {
                enemies.add(new ScoutEnemy(x, y, scoutSpeed + 0));
            }
        }
    }

    // ================= GAME LOOP =================

    public void actionPerformed(ActionEvent e) {
        // stars scroll down in every state
        for (int i = 0; i < starY.length; i++) {
            starY[i] += 1;
            if (starY[i] > 750) {
                starY[i] = 0;
            }
        }

        if (state == PLAYING) {
            updateGame();
        }
        repaint();   // ask Swing to call paintComponent
    }

    // Uses the Collidable interface to check two objects
    private boolean isHit(Collidable a, Collidable b) {
        return a.getBounds().intersects(b.getBounds());
    }

    private void updateGame() {
        player.update();

        // --- shooting with a small delay between shots ---
        if (shootCooldown > 0) {
            shootCooldown--;
        }
        if (shooting && shootCooldown == 0) {
            int bx = player.getX() + player.getWidth() / 2 - 3;
            bullets.add(new Bullet(bx, player.getY()));
            shootCooldown = 12;
        }

        // --- move bullets, remove the ones that left the screen ---
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            b.update();
            if (b.isOffScreen()) {
                bullets.remove(i);
            }
        }

        // --- move enemies (POLYMORPHISM: update() runs each type's version) ---
        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).update();
        }

        // --- bullet vs enemy collisions ---
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            for (int j = enemies.size() - 1; j >= 0; j--) {
                Enemy en = enemies.get(j);
                if (isHit(b, en)) {
                    en.takeHit();
                    if (en.isDead()) {
                        score += en.getPoints();
                        enemies.remove(j);
                    }
                    bullets.remove(i);
                    break;   // this bullet is used up
                }
            }
        }

        // --- enemy vs player, and enemies reaching the bottom ---
        for (int j = enemies.size() - 1; j >= 0; j--) {
            Enemy en = enemies.get(j);
            if (isHit(en, player)) {
                player.loseLife();
                enemies.remove(j);
            } else if (en.getY() > 750) {
                player.loseLife();
                enemies.remove(j);
            }
        }

        // --- game over check ---
        if (player.getLives() <= 0) {
            if (score > highScore) {
                highScore = score;
                saveHighScore();
            }
            state = GAME_OVER;
            return;
        }

        // --- next wave when all enemies are gone ---
        if (enemies.size() == 0) {
            wave++;
            spawnWave();
        }
    }

    // ================= DRAWING =================

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // clears the screen to black

        // stars
        g.setColor(Color.WHITE);
        for (int i = 0; i < starX.length; i++) {
            g.fillRect(starX[i], starY[i], 2, 2);
        }

        if (state == START) {
            drawStartScreen(g);
        } else if (state == PLAYING) {
            drawPlaying(g);
        } else {
            drawGameOver(g);
        }
    }

    private void drawCentered(Graphics g, String text, int y) {
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (600 - textWidth) / 2, y);
    }

    private void drawStartScreen(Graphics g) {
        g.setColor(Color.CYAN);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        drawCentered(g, "SPACE SHOOTER", 250);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        drawCentered(g, "LEFT / RIGHT arrows - Move", 360);
        drawCentered(g, "SPACE - Shoot", 395);
        drawCentered(g, "High Score: " + highScore, 450);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 26));
        drawCentered(g, "Press ENTER to Start", 540);
    }

    private void drawPlaying(Graphics g) {
        player.draw(g);

        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).draw(g);
        }
        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).draw(g);   // POLYMORPHISM: each enemy draws itself
        }

        // HUD bar at the top
        g.setColor(new Color(30, 30, 60));
        g.fillRect(0, 0, 600, 30);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("SCORE: " + score, 10, 21);
        g.drawString("WAVE: " + wave, 150, 21);
        g.drawString("LIVES: " + player.getLives(), 260, 21);
        g.drawString("HIGH SCORE: " + highScore, 400, 21);
    }

    private void drawGameOver(Graphics g) {
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 52));
        drawCentered(g, "GAME OVER", 280);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 26));
        drawCentered(g, "Final Score: " + score, 350);
        drawCentered(g, "High Score: " + highScore, 390);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        drawCentered(g, "Press R to Restart", 470);
    }

    // ================= KEYBOARD =================

    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (state == START && key == KeyEvent.VK_ENTER) {
            startGame();
        } else if (state == PLAYING) {
            if (key == KeyEvent.VK_LEFT) {
                player.setMovingLeft(true);
            }
            if (key == KeyEvent.VK_RIGHT) {
                player.setMovingRight(true);
            }
            if (key == KeyEvent.VK_SPACE) {
                shooting = true;
            }
        } else if (state == GAME_OVER && key == KeyEvent.VK_R) {
            startGame();
        }
    }

    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (state == PLAYING) {
            if (key == KeyEvent.VK_LEFT) {
                player.setMovingLeft(false);
            }
            if (key == KeyEvent.VK_RIGHT) {
                player.setMovingRight(false);
            }
            if (key == KeyEvent.VK_SPACE) {
                shooting = false;
            }
        }
    }

    public void keyTyped(KeyEvent e) {
        // not used, but required by the KeyListener interface
    }
}
